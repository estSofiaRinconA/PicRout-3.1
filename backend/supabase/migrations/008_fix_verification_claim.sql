begin;
-- Reproduce el arreglo manual de 42702 sin cambiar permisos ni rondas.
create or replace function public.picrout_claim_verification(p_user uuid,p_id uuid,p_action text,p_hash text,p_operation uuid) returns jsonb language plpgsql set search_path=public,pg_temp as $$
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
   if exists(select 1 from verification_photos f where f.request_id=v.id and f.sha256=p_hash and f.uploaded) then return jsonb_build_object('error','duplicate'); end if;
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
notify pgrst, 'reload schema';
commit;
