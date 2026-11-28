-- Ejecutar solo en una base de pruebas con migraciones 001–007. Se revierte todo.
begin;
do $$
declare u uuid:=gen_random_uuid(); other uuid:=gen_random_uuid(); a uuid; rid uuid; hist uuid; response jsonb; t timestamptz:=now();
 draft jsonb:=jsonb_build_object('name','Rutina de prueba','description','Ordenar objetos ficticios','weekdays',jsonb_build_array(1,2,3,4,5,6,7),'start_time','08:00','duration_minutes',30);
 new_schedule jsonb:='{"weekdays":[1,2,3,4,5,6,7],"start_time":"14:00","duration_minutes":20}';
begin
 insert into auth.users(id) values(u),(other);
 insert into public.routine_analyses(user_id,draft,category,difficulty,verification_method,criteria,points) values(u,draft,'Hogar','easy','before_after','Objetos ficticios',5) returning id into a;
 response:=public.picrout_create_routine(u,a); rid:=(response->>'id')::uuid;
 if rid is null then raise exception 'No se creó rutina'; end if;
 delete from public.routine_occurrences where routine_id=rid and scheduled_start_at<=clock_timestamp();
 insert into public.routine_occurrences(routine_id,user_id,scheduled_start_at,scheduled_end_at,evidence_deadline_at,status,completed_at,points_awarded) values(rid,u,t-interval '3 days',t-interval '3 days'+interval '30 minutes',t-interval '3 days'+interval '45 minutes','completed',t-interval '3 days'+interval '30 minutes',5) returning id into hist;
 if (public.picrout_manage_routine(other,rid,new_schedule)->>'error') is distinct from 'not_found' then raise exception 'Autorización incorrecta'; end if;
 if (public.picrout_manage_routine(u,rid,new_schedule||'{"name":"otro"}'::jsonb)->>'error') is distinct from 'invalid' then raise exception 'Inmutabilidad incorrecta'; end if;
 response:=public.picrout_manage_routine(u,rid,new_schedule);
 if (response->>'id')::uuid is distinct from rid then raise exception 'Edición fallida'; end if;
 if (select count(*) from public.routine_schedules where routine_id=rid and start_time=time '14:00' and duration_minutes=20)<>7 then raise exception 'Horarios incorrectos'; end if;
 if not exists(select 1 from public.routine_occurrences where routine_id=rid and scheduled_start_at>clock_timestamp()) then raise exception 'Sin nuevas ocurrencias'; end if;
 if exists(select 1 from public.routine_occurrences where routine_id=rid and scheduled_start_at>clock_timestamp() and ((scheduled_start_at at time zone 'America/Bogota')::time<>time '14:00' or scheduled_end_at-scheduled_start_at<>interval '20 minutes')) then raise exception 'Ocurrencia anterior no cancelada'; end if;
 perform public.picrout_generate_occurrences(u);
 if exists(select 1 from public.routine_occurrences o join public.routines r on r.id=o.routine_id where r.id=rid and o.scheduled_start_at<r.schedule_changed_at and o.scheduled_start_at>=r.created_at and (o.scheduled_start_at at time zone 'America/Bogota')::time=time '14:00') then raise exception 'Ocurrencia retroactiva'; end if;
 if not exists(select 1 from public.routines where id=rid and name='Rutina de prueba' and points=5 and verification_method='before_after') then raise exception 'Metadatos modificados'; end if;
 response:=public.picrout_manage_routine(u,rid,null);
 if (response->>'id')::uuid is distinct from rid then raise exception 'Baja fallida'; end if;
 perform public.picrout_generate_occurrences(u);
 if exists(select 1 from public.routines where id=rid and active) or exists(select 1 from public.routine_occurrences where routine_id=rid and scheduled_start_at>clock_timestamp()) then raise exception 'Baja incompleta'; end if;
 if not exists(select 1 from public.routine_occurrences where id=hist and status='completed' and points_awarded=5) then raise exception 'Historial perdido'; end if;
 if has_function_privilege('authenticated','public.picrout_manage_routine(uuid,uuid,jsonb)','EXECUTE') then raise exception 'RPC accesible al cliente'; end if;
 raise notice 'Comprobaciones de gestión correctas';
end;$$;
rollback;
