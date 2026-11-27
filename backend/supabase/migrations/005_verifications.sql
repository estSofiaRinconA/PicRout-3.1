begin;
alter table public.routines add column analysis_id uuid unique references public.routine_analyses(id);
grant select,insert,update on public.routines,public.routine_schedules,public.routine_occurrences to service_role;
create function public.picrout_generate_occurrences(p_user uuid) returns integer language plpgsql set search_path=public,pg_temp as $$
declare inserted integer;
begin
 insert into routine_occurrences(routine_id,user_id,scheduled_start_at,scheduled_end_at,evidence_deadline_at)
 select s.routine_id,s.user_id,t.start_at,t.start_at+make_interval(mins=>s.duration_minutes),t.start_at+make_interval(mins=>s.duration_minutes+15)
 from routine_schedules s join routines r on r.id=s.routine_id and r.user_id=s.user_id
 cross join lateral generate_series(
   greatest((r.created_at at time zone 'America/Bogota')::date,
     coalesce((select (max(o.scheduled_start_at) at time zone 'America/Bogota')::date-7 from routine_occurrences o where o.routine_id=r.id), (r.created_at at time zone 'America/Bogota')::date)),
   (now() at time zone 'America/Bogota')::date+7, interval '1 day') d(local_day)
 cross join lateral (select (d.local_day::date+s.start_time) at time zone 'America/Bogota' as start_at) t
 where s.user_id=p_user and r.active and r.analysis_id is not null
 and extract(isodow from t.start_at at time zone 'America/Bogota')=s.weekday
 and t.start_at>=r.created_at
 on conflict(routine_id,scheduled_start_at) do nothing;
 get diagnostics inserted=row_count;
 update routine_occurrences set status='missed' where user_id=p_user and status in ('scheduled','in_progress','awaiting_evidence','rejected') and evidence_deadline_at<=now();
 return inserted;
end;$$;
create function public.picrout_create_routine(p_user uuid,p_analysis uuid) returns jsonb language plpgsql set search_path=public,pg_temp as $$
declare a routine_analyses%rowtype; rid uuid;
begin
 select * into a from routine_analyses where id=p_analysis and user_id=p_user for update;
 if not found then return jsonb_build_object('error','not_found'); end if;
 select id into rid from routines where analysis_id=a.id and user_id=p_user;
 if rid is not null then return jsonb_build_object('id',rid); end if;
 if a.created_at<now()-interval '30 minutes' then return jsonb_build_object('error','expired'); end if;
 insert into routines(user_id,name,description,category,difficulty,verification_method,verification_criteria,points,analysis_id)
 values(p_user,a.draft->>'name',a.draft->>'description',a.category,a.difficulty,a.verification_method,to_jsonb(a.criteria),a.points,a.id) returning id into rid;
 insert into routine_schedules(routine_id,user_id,weekday,start_time,duration_minutes)
 select rid,p_user,d.value::smallint,(a.draft->>'start_time')::time,(a.draft->>'duration_minutes')::integer from jsonb_array_elements_text(a.draft->'weekdays') d;
 perform picrout_generate_occurrences(p_user);
 return jsonb_build_object('id',rid);
end;$$;
revoke all on function public.picrout_generate_occurrences(uuid),public.picrout_create_routine(uuid,uuid) from public,anon,authenticated;
grant execute on function public.picrout_generate_occurrences(uuid),public.picrout_create_routine(uuid,uuid) to service_role;
-- Solicitudes y evidencias: acceso exclusivo del servidor.
create table public.verification_requests (
 id uuid primary key default gen_random_uuid(), occurrence_id uuid not null unique references public.routine_occurrences(id) on delete cascade,
 user_id uuid not null references auth.users(id) on delete cascade,
 method text not null check(method in ('single_photo','before_after','quiz')),
 status text not null default 'ready' check(status in ('ready','processing','rejected','completed','technical_error')),
 initial_path text, candidate_path text, action text check(action in ('initial','final','quiz_generate')),
 operation_id uuid, lease_until timestamptz, round integer not null default 0 check(round>=0),
 reason text, correction text, updated_at timestamptz not null default now()
);
create table public.verification_photos (
 id uuid primary key default gen_random_uuid(), request_id uuid not null references public.verification_requests(id) on delete cascade,
 user_id uuid not null references auth.users(id) on delete cascade,
 stage text not null check(stage in ('initial','final')), object_path text not null unique,
 sha256 text not null check(sha256 ~ '^[0-9a-f]{64}$'), uploaded boolean not null default false,
 received_at timestamptz not null default now()
);
create index verification_requests_user_idx on public.verification_requests(user_id);
create unique index verification_photos_uploaded_hash on public.verification_photos(request_id,sha256) where uploaded;
create index verification_photos_user_idx on public.verification_photos(user_id);
alter table public.verification_requests enable row level security;
alter table public.verification_photos enable row level security;
revoke all on public.verification_requests,public.verification_photos from public,anon,authenticated;
grant select,insert,update on public.verification_requests,public.verification_photos to service_role;
insert into storage.buckets(id,name,public,file_size_limit,allowed_mime_types)
 values('picrout-evidence','picrout-evidence',false,1048576,array['image/jpeg'])
 on conflict(id) do update set public=false,file_size_limit=1048576,allowed_mime_types=array['image/jpeg'];
create policy picrout_evidence_no_client on storage.objects as restrictive for all to anon,authenticated
 using(bucket_id<>'picrout-evidence') with check(bucket_id<>'picrout-evidence');

create function public.picrout_start_verification(p_user uuid,p_occurrence uuid) returns jsonb language plpgsql set search_path=public,pg_temp as $$
declare o routine_occurrences%rowtype; m text; vid uuid;
begin
 select * into o from routine_occurrences where id=p_occurrence and user_id=p_user;
 if not found then return jsonb_build_object('error','not_found'); end if;
 select id into vid from verification_requests where occurrence_id=o.id and user_id=p_user;
 if vid is not null then return jsonb_build_object('id',vid); end if;
 select verification_method into m from routines where id=o.routine_id and user_id=p_user and active and analysis_id is not null;
 if m is null then return jsonb_build_object('error','invalid'); end if;
 if o.status in ('missed','completed') or now()<o.scheduled_start_at or now()>=o.evidence_deadline_at then return jsonb_build_object('error','window'); end if;
 insert into verification_requests(occurrence_id,user_id,method) values(o.id,p_user,m) on conflict(occurrence_id) do nothing;
 select id into vid from verification_requests where occurrence_id=o.id and user_id=p_user;
 return jsonb_build_object('id',vid);
end;$$;

create function public.picrout_claim_verification(p_user uuid,p_id uuid,p_action text,p_hash text,p_operation uuid) returns jsonb language plpgsql set search_path=public,pg_temp as $$
declare v verification_requests%rowtype; o routine_occurrences%rowtype; r routines%rowtype; a text; path text; retry boolean; uploaded boolean;
begin
 select * into v from verification_requests where id=p_id and user_id=p_user for update;
 if not found then return jsonb_build_object('error','not_found'); end if;
 select * into o from routine_occurrences where id=v.occurrence_id and user_id=p_user;
 select * into r from routines where id=o.routine_id and user_id=p_user;
 if not found or not r.active then return jsonb_build_object('error','invalid'); end if;
 if v.status='completed' or o.status='completed' then return jsonb_build_object('error','completed'); end if;
 if v.status='processing' and v.lease_until>now() then return jsonb_build_object('error','busy'); end if;
 retry:=p_action='retry'; a:=case when retry then v.action else p_action end;
 if a is null or a not in ('initial','final','quiz_generate') then return jsonb_build_object('error','invalid'); end if;
 if a='initial' and (v.method<>'before_after' or v.initial_path is not null) then return jsonb_build_object('error','invalid'); end if;
 if a='final' and (v.method='quiz' or (v.method='before_after' and v.initial_path is null)) then return jsonb_build_object('error','invalid'); end if;
 if a='quiz_generate' and v.method<>'quiz' then return jsonb_build_object('error','invalid'); end if;
 if retry then
   if v.status not in ('technical_error','processing') then return jsonb_build_object('error','invalid'); end if;
   if a<>'quiz_generate' then
     select f.uploaded into uploaded from verification_photos f where f.request_id=v.id and f.object_path=v.candidate_path;
     if uploaded is distinct from true then return jsonb_build_object('error','not_uploaded'); end if;
     path:=v.candidate_path;
   end if;
 end if;
 -- Un nuevo envío exige el plazo; solo la evidencia ya recibida puede reanalizarse después.
 if not retry or a='quiz_generate' then
   if o.status='missed' or now()>=o.evidence_deadline_at or now()<o.scheduled_start_at then return jsonb_build_object('error','window'); end if;
   if a='initial' and now()>=o.scheduled_end_at then return jsonb_build_object('error','window'); end if;
   if a in ('final','quiz_generate') and now()<o.scheduled_end_at then return jsonb_build_object('error','window'); end if;
 end if;
 if not retry and a<>'quiz_generate' then
   if p_hash is null or p_hash !~ '^[0-9a-f]{64}$' then return jsonb_build_object('error','invalid'); end if;
   if (select count(*) from verification_photos where request_id=v.id)>=12 then return jsonb_build_object('error','limit'); end if;
   if exists(select 1 from verification_photos where request_id=v.id and sha256=p_hash and uploaded) then return jsonb_build_object('error','duplicate'); end if;
   path:=p_user::text||'/'||v.id::text||'/'||p_operation::text||'.jpg';
   insert into verification_photos(request_id,user_id,stage,object_path,sha256) values(v.id,p_user,a,path,p_hash);
 end if;
 if not retry and a='quiz_generate' and v.round>=5 then return jsonb_build_object('error','limit'); end if;
 if not retry and a='quiz_generate' and v.round>0 and v.status='ready' then return jsonb_build_object('error','already_ready'); end if;
 update verification_requests set status='processing',action=a,operation_id=p_operation,lease_until=now()+interval '3 minutes',candidate_path=path,
 round=case when a='quiz_generate' and not retry then round+1 else round end,reason=null,correction=null,updated_at=now() where id=v.id;
 update routine_occurrences set status='verifying' where id=o.id;
 return jsonb_build_object('action',a,'path',path,'initial_path',v.initial_path,'method',v.method,'name',r.name,'description',r.description,'criteria',r.verification_criteria);
end;$$;

create function public.picrout_mark_uploaded(p_user uuid,p_id uuid,p_operation uuid) returns boolean language plpgsql set search_path=public,pg_temp as $$
declare v verification_requests%rowtype;
begin
 select * into v from verification_requests where id=p_id and user_id=p_user and status='processing' and operation_id=p_operation for update;
 if not found then return false; end if;
 update verification_photos set uploaded=true where request_id=v.id and object_path=v.candidate_path;
 return found;
end;$$;

create function public.picrout_finish_verification(p_user uuid,p_id uuid,p_operation uuid,p_result text,p_reason text,p_correction text) returns boolean language plpgsql set search_path=public,pg_temp as $$
declare v verification_requests%rowtype; next_status text; occurrence_status text;
begin
 select * into v from verification_requests where id=p_id and user_id=p_user and status='processing' and operation_id=p_operation for update;
 if not found then return false; end if;
 if p_result not in ('accepted','rejected','technical_error') or p_result is null then return false; end if;
 if p_result='accepted' and v.action='quiz_generate' then return false; end if;
 if p_result='accepted' and not exists(select 1 from verification_photos where request_id=v.id and object_path=v.candidate_path and uploaded) then return false; end if;
 next_status:=case when p_result='technical_error' then 'technical_error' when p_result='rejected' then 'rejected' when v.action='initial' then 'ready' else 'completed' end;
 occurrence_status:=case when next_status='ready' then 'in_progress' else next_status end;
 update verification_requests set status=next_status, initial_path=case when v.action='initial' and p_result='accepted' then v.candidate_path else initial_path end,
 reason=left(p_reason,400),correction=left(p_correction,400),operation_id=null,lease_until=null,updated_at=now() where id=v.id;
 update routine_occurrences set status=occurrence_status,completed_at=case when next_status='completed' then now() else completed_at end where id=v.occurrence_id;
 return true;
end;$$;
revoke all on function public.picrout_start_verification(uuid,uuid),public.picrout_claim_verification(uuid,uuid,text,text,uuid),public.picrout_mark_uploaded(uuid,uuid,uuid),public.picrout_finish_verification(uuid,uuid,uuid,text,text,text) from public,anon,authenticated;
grant execute on function public.picrout_start_verification(uuid,uuid),public.picrout_claim_verification(uuid,uuid,text,text,uuid),public.picrout_mark_uploaded(uuid,uuid,uuid),public.picrout_finish_verification(uuid,uuid,uuid,text,text,text) to service_role;
commit;
