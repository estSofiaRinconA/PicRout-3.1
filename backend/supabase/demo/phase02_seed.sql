-- SOLO cuenta de prueba. Reemplazar UUID en ambas consultas. No usar cuentas reales.
-- Ejecutar una vez; cleanup separado. Datos de demostración, no IA.
begin;
with r as (insert into public.routines(user_id,name,description) values ('REEMPLAZAR_UUID'::uuid,'[DEMO F02] Leer','Fila de prueba sin análisis de IA') returning id,user_id),
s as (insert into public.routine_schedules(routine_id,user_id,weekday,start_time,duration_minutes) select id,user_id,extract(isodow from now() at time zone 'America/Bogota')::smallint,(now() at time zone 'America/Bogota')::time(0),30 from r)
insert into public.routine_occurrences(routine_id,user_id,scheduled_start_at,scheduled_end_at,evidence_deadline_at) select id,user_id,now()-interval '5 minutes',now()+interval '25 minutes',now()+interval '40 minutes' from r;
commit;
