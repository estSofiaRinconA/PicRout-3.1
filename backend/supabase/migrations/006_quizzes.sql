begin;
create table public.quiz_questions (
 request_id uuid not null references public.verification_requests(id) on delete cascade,
 round integer not null check(round>0), position integer not null check(position between 1 and 5),
 question text not null check(char_length(question) between 1 and 300), options jsonb not null check(jsonb_typeof(options)='array' and jsonb_array_length(options)=4),
 correct_index integer not null check(correct_index between 0 and 3), primary key(request_id,round,position)
);
create table public.quiz_attempts (
 request_id uuid not null references public.verification_requests(id) on delete cascade,
 round integer not null, answers jsonb not null, score integer not null check(score between 0 and 5),
 accepted boolean not null, submitted_at timestamptz not null default now(), primary key(request_id,round)
);
alter table public.quiz_questions enable row level security;
alter table public.quiz_attempts enable row level security;
revoke all on public.quiz_questions,public.quiz_attempts from public,anon,authenticated;
grant select,insert on public.quiz_questions,public.quiz_attempts to service_role;
create function public.picrout_store_quiz(p_user uuid,p_id uuid,p_operation uuid,p_questions jsonb) returns boolean language plpgsql set search_path=public,pg_temp as $$
declare v verification_requests%rowtype;
begin
 select * into v from verification_requests where id=p_id and user_id=p_user and method='quiz' and action='quiz_generate' and status='processing' and operation_id=p_operation for update;
 if not found then return false; end if;
 if jsonb_typeof(p_questions) is distinct from 'array' or jsonb_array_length(p_questions)<>5 then return false; end if;
 insert into quiz_questions(request_id,round,position,question,options,correct_index)
 select v.id,v.round,q.ordinality::integer,q.value->>'question',q.value->'options',(q.value->>'correct_index')::integer from jsonb_array_elements(p_questions) with ordinality q;
 update verification_requests set status='ready',operation_id=null,lease_until=null,updated_at=now() where id=v.id;
 update routine_occurrences set status='awaiting_evidence' where id=v.occurrence_id;
 return true;
end;$$;
create function public.picrout_submit_quiz(p_user uuid,p_id uuid,p_round integer,p_answers jsonb) returns jsonb language plpgsql set search_path=public,pg_temp as $$
declare v verification_requests%rowtype; o routine_occurrences%rowtype; sc integer; total integer; passed boolean; prev quiz_attempts%rowtype;
begin
 select * into v from verification_requests where id=p_id and user_id=p_user for update;
 if not found then return jsonb_build_object('error','not_found'); end if;
 if v.method<>'quiz' or p_round<>v.round then return jsonb_build_object('error','invalid'); end if;
 select * into prev from quiz_attempts where request_id=v.id and round=p_round;
 if found then return jsonb_build_object('score',prev.score,'accepted',prev.accepted); end if;
 select * into o from routine_occurrences where id=v.occurrence_id and user_id=p_user;
 if v.status<>'ready' or now()<o.scheduled_end_at or now()>=o.evidence_deadline_at or o.status='missed' then return jsonb_build_object('error','window'); end if;
 if jsonb_typeof(p_answers) is distinct from 'array' or jsonb_array_length(p_answers)<>5 then return jsonb_build_object('error','invalid'); end if;
 if exists(select 1 from jsonb_array_elements(p_answers) a where jsonb_typeof(a.value)<>'number' or a.value::text !~ '^[0-3]$') then return jsonb_build_object('error','invalid'); end if;
 select count(*),count(*) filter(where q.correct_index=(p_answers->>(q.position-1))::integer) into total,sc from quiz_questions q where q.request_id=v.id and q.round=v.round;
 if total<>5 then return jsonb_build_object('error','invalid'); end if;
 -- Cinco preguntas; mínimo 4 correctas (80 %, redondeo hacia arriba de 70 %).
 passed:=sc>=4;
 insert into quiz_attempts(request_id,round,answers,score,accepted) values(v.id,v.round,p_answers,sc,passed);
 update verification_requests set status=case when passed then 'completed' else 'rejected' end,
 reason=format('Respuestas correctas: %s de 5.',sc),correction=case when passed then null else 'Repasa el tema e intenta un nuevo cuestionario dentro del plazo.' end,updated_at=now() where id=v.id;
 update routine_occurrences set status=case when passed then 'completed' else 'rejected' end,completed_at=case when passed then now() else completed_at end where id=o.id;
 return jsonb_build_object('score',sc,'accepted',passed);
end;$$;
revoke all on function public.picrout_store_quiz(uuid,uuid,uuid,jsonb),public.picrout_submit_quiz(uuid,uuid,integer,jsonb) from public,anon,authenticated;
grant execute on function public.picrout_store_quiz(uuid,uuid,uuid,jsonb),public.picrout_submit_quiz(uuid,uuid,integer,jsonb) to service_role;
commit;
