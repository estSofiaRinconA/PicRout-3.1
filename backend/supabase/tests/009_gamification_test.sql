-- Ejecutar únicamente en una base de pruebas con migraciones 001–009.
begin;
do $$
declare u uuid:=gen_random_uuid(); other_user uuid:=gen_random_uuid(); a uuid; r uuid; o uuid; n integer; result jsonb;
begin
 insert into auth.users(id,email) values(u,u::text||'@example.invalid'),(other_user,other_user::text||'@example.invalid');
 insert into routine_analyses(user_id,draft,category,difficulty,verification_method,criteria,points) values(u,'{}','Estudio','advanced','quiz','Prueba ficticia',20) returning id into a;
 insert into routines(user_id,name,description,category,difficulty,verification_method,points,analysis_id) values(u,'Prueba ficticia','Prueba','Estudio','advanced','quiz',20,a) returning id into r;
 for n in 1..2 loop
  insert into routine_occurrences(routine_id,user_id,scheduled_start_at,scheduled_end_at,evidence_deadline_at) values(r,u,now()-make_interval(days=>n),now()-make_interval(days=>n)+interval '5 minutes',now()-make_interval(days=>n)+interval '20 minutes') returning id into o;
  insert into verification_requests(occurrence_id,user_id,method,status) values(o,u,'quiz','completed');
  update routine_occurrences set status='completed',completed_at=now() where id=o;
  update routine_occurrences set status='completed' where id=o;
 end loop;
 if (picrout_progress(u)->>'balance')::int<>40 then raise exception 'Abono o idempotencia incorrectos'; end if;
 if (picrout_progress(other_user)->>'balance')::int<>0 then raise exception 'Aislamiento incorrecto'; end if;
 result:=picrout_redeem(u,'star'); if result->>'error'<>'insufficient' then raise exception 'Saldo insuficiente no respetado'; end if;
 perform picrout_redeem(u,'leaf'); perform picrout_redeem(u,'leaf');
 if (picrout_progress(u)->>'balance')::int<>15 or (picrout_progress(u)->>'xp')::int<>40 then raise exception 'Canje o XP incorrectos'; end if;
 perform picrout_equip_reward(u,'leaf');
 if not exists(select 1 from reward_inventory where user_id=u and reward_id='leaf' and equipped) then raise exception 'Equipamiento incorrecto'; end if;
 if picrout_equip_reward(other_user,'leaf')->>'error'<>'not_found' then raise exception 'Equipamiento ajeno'; end if;
 if has_table_privilege('authenticated','public.point_movements','INSERT') or has_function_privilege('authenticated','public.picrout_redeem(uuid,text)','EXECUTE') then raise exception 'Permisos incorrectos'; end if;
end;$$;
rollback;
