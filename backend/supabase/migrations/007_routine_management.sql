begin;
alter table public.routines add column schedule_changed_at timestamptz;
grant delete on public.routine_schedules,public.routine_occurrences to service_role;
create or replace function public.picrout_generate_occurrences(p_user uuid) returns integer language plpgsql set search_path=public,pg_temp as $$
declare inserted integer;
begin
 perform pg_advisory_xact_lock(hashtextextended(p_user::text, 3107));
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
 and t.start_at>=greatest(r.created_at,coalesce(r.schedule_changed_at,r.created_at))
 on conflict(routine_id,scheduled_start_at) do nothing;
 get diagnostics inserted=row_count;
 update routine_occurrences set status='missed' where user_id=p_user and status in ('scheduled','in_progress','awaiting_evidence','rejected') and evidence_deadline_at<=now();
 return inserted;
end;$$;
create function public.picrout_manage_routine(p_user uuid,p_routine uuid,p_schedule jsonb) returns jsonb
language plpgsql set search_path=public,pg_temp as $$
declare r routines%rowtype; cutoff timestamptz; days integer[]; start_at time; duration integer;
begin
 perform pg_advisory_xact_lock(hashtextextended(p_user::text,3107));
 cutoff:=clock_timestamp();
 select * into r from routines where id=p_routine and user_id=p_user for update;
 if not found then return jsonb_build_object('error','not_found'); end if;
 if not r.active then
   if p_schedule is null then return jsonb_build_object('id',r.id); end if;
   return jsonb_build_object('error','not_found');
 end if;
 if p_schedule is not null then
   if jsonb_typeof(p_schedule) is distinct from 'object' or not (p_schedule ?& array['weekdays','start_time','duration_minutes']) or (p_schedule - array['weekdays','start_time','duration_minutes']) <> '{}'::jsonb then return jsonb_build_object('error','invalid'); end if;
   if jsonb_typeof(p_schedule->'weekdays') is distinct from 'array' or jsonb_typeof(p_schedule->'duration_minutes') is distinct from 'number' or jsonb_typeof(p_schedule->'start_time') is distinct from 'string' then return jsonb_build_object('error','invalid'); end if;
   if (p_schedule->>'start_time') !~ '^([01][0-9]|2[0-3]):[0-5][0-9]$' or (p_schedule->>'duration_minutes') !~ '^[0-9]{1,3}$' then return jsonb_build_object('error','invalid'); end if;
   if exists(select 1 from jsonb_array_elements(p_schedule->'weekdays') d where jsonb_typeof(d) <> 'number' or d::text !~ '^[1-7]$') then return jsonb_build_object('error','invalid'); end if;
   select array_agg(distinct d::integer) into days from jsonb_array_elements_text(p_schedule->'weekdays') d;
   duration:=(p_schedule->>'duration_minutes')::integer; start_at:=(p_schedule->>'start_time')::time;
   if coalesce(cardinality(days),0)=0 or cardinality(days)<>jsonb_array_length(p_schedule->'weekdays') or duration not between 1 and 720 then return jsonb_build_object('error','invalid'); end if;
   if not exists(select 1 from routine_schedules s where s.routine_id=r.id and (s.weekday<>all(days) or s.start_time<>start_at or s.duration_minutes<>duration)) and (select count(*) from routine_schedules where routine_id=r.id)=cardinality(days) then return jsonb_build_object('id',r.id); end if;
 else
   if exists(select 1 from routine_occurrences o where o.routine_id=r.id and o.status not in ('completed','missed') and ((o.scheduled_start_at<=cutoff and o.evidence_deadline_at>cutoff) or o.status in ('verifying','technical_error'))) then return jsonb_build_object('error','busy'); end if;
 end if;
 -- No se borran actividades iniciadas ni registros con evidencia.
 delete from routine_occurrences o where o.routine_id=r.id and o.user_id=p_user and o.scheduled_start_at>cutoff and o.status='scheduled' and not exists(select 1 from verification_requests v where v.occurrence_id=o.id);
 if p_schedule is null then
   update routines set active=false where id=r.id and user_id=p_user;
 else
   delete from routine_schedules where routine_id=r.id and user_id=p_user;
   insert into routine_schedules(routine_id,user_id,weekday,start_time,duration_minutes) select r.id,p_user,d,start_at,duration from unnest(days) d;
   update routines set schedule_changed_at=cutoff where id=r.id and user_id=p_user;
   perform picrout_generate_occurrences(p_user);
 end if;
 return jsonb_build_object('id',r.id);
end;$$;
revoke all on function public.picrout_manage_routine(uuid,uuid,jsonb) from public,anon,authenticated;
grant execute on function public.picrout_manage_routine(uuid,uuid,jsonb) to service_role;
create or replace function public.picrout_start_verification(p_user uuid,p_occurrence uuid) returns jsonb language plpgsql set search_path=public,pg_temp as $$
declare o routine_occurrences%rowtype; m text; vid uuid;
begin
 perform pg_advisory_xact_lock(hashtextextended(p_user::text,3107));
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

commit;
