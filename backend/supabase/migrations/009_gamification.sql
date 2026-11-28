begin;
create table public.reward_catalog (
 id text primary key, name text not null, description text not null, price integer not null check(price>0), active boolean not null default true
);
insert into public.reward_catalog(id,name,description,price) values
 ('leaf','Insignia Hoja','Distintivo decorativo de naturaleza',25),
 ('star','Insignia Estrella','Distintivo decorativo de creatividad',50),
 ('book','Insignia Libro','Distintivo decorativo de aprendizaje',75);
create table public.reward_inventory (
 user_id uuid not null references auth.users(id) on delete cascade,
 reward_id text not null references public.reward_catalog(id), acquired_at timestamptz not null default now(),
 equipped boolean not null default false, primary key(user_id,reward_id)
);
create unique index reward_one_equipped on public.reward_inventory(user_id) where equipped;
create table public.point_movements (
 id uuid primary key default gen_random_uuid(), user_id uuid not null references auth.users(id) on delete cascade,
 occurrence_id uuid, reward_id text references public.reward_catalog(id), amount integer not null,
 label text not null, created_at timestamptz not null default now(),
 check ((occurrence_id is not null and reward_id is null and amount in (5,10,15,20)) or (occurrence_id is null and reward_id is not null and amount<0)),
 unique(occurrence_id), unique(user_id,reward_id)
);
create index point_movements_user_date on public.point_movements(user_id,created_at desc);
alter table public.point_movements enable row level security;
alter table public.reward_inventory enable row level security;
alter table public.reward_catalog enable row level security;
revoke all on public.point_movements,public.reward_inventory,public.reward_catalog from public,anon,authenticated;
grant select,insert on public.point_movements to service_role;
grant select,insert,update on public.reward_inventory to service_role;
grant select on public.reward_catalog to service_role;
-- Only completed, verified, previously analyzed routines in low-risk categories qualify.
-- Wellbeing and miscellaneous activities remain usable but do not earn spendable points.
create function public.picrout_award_occurrence() returns trigger language plpgsql set search_path=public,pg_temp as $$
declare reward integer; title text;
begin
 if new.status<>'completed' or old.status='completed' then return new; end if;
 select r.points,r.name into reward,title from routines r join routine_analyses a on a.id=r.analysis_id and a.user_id=r.user_id
 where r.id=new.routine_id and r.user_id=new.user_id and r.category in ('Estudio','Organización','Creatividad','Hogar')
 and a.category=r.category and a.points=r.points and exists(select 1 from verification_requests v where v.occurrence_id=new.id and v.user_id=new.user_id and v.status='completed');
 if reward is null then new.points_awarded:=0;return new; end if;
 perform pg_advisory_xact_lock(hashtextextended(new.user_id::text,4109));
 insert into point_movements(user_id,occurrence_id,amount,label,created_at) values(new.user_id,new.id,reward,title,coalesce(new.completed_at,now())) on conflict(occurrence_id) do nothing;
 select amount into new.points_awarded from point_movements where occurrence_id=new.id and user_id=new.user_id;
 return new;
end;$$;
revoke all on function public.picrout_award_occurrence() from public,anon,authenticated;
grant execute on function public.picrout_award_occurrence() to service_role;
-- Backfill only verifications with a persisted accepted result; no credit for demo rows.
insert into public.point_movements(user_id,occurrence_id,amount,label,created_at)
select o.user_id,o.id,r.points,r.name,o.completed_at from public.routine_occurrences o
join public.routines r on r.id=o.routine_id and r.user_id=o.user_id
join public.routine_analyses a on a.id=r.analysis_id and a.user_id=r.user_id
join public.verification_requests v on v.occurrence_id=o.id and v.user_id=o.user_id
where o.status='completed' and o.completed_at is not null and v.status='completed' and r.category in ('Estudio','Organización','Creatividad','Hogar') and a.category=r.category and a.points=r.points
on conflict(occurrence_id) do nothing;
update public.routine_occurrences o set points_awarded=coalesce((select m.amount from public.point_movements m where m.occurrence_id=o.id and m.user_id=o.user_id),0) where o.status='completed';
create trigger picrout_award_completed before update of status on public.routine_occurrences for each row execute function public.picrout_award_occurrence();
create function public.picrout_redeem(p_user uuid,p_reward text) returns jsonb language plpgsql set search_path=public,pg_temp as $$
declare item reward_catalog%rowtype; balance bigint;
begin
 perform pg_advisory_xact_lock(hashtextextended(p_user::text,4109));
 select * into item from reward_catalog where id=p_reward and active;
 if not found then return jsonb_build_object('error','not_found'); end if;
 if exists(select 1 from reward_inventory where user_id=p_user and reward_id=p_reward) then return jsonb_build_object('ok',true); end if;
 select coalesce(sum(amount),0) into balance from point_movements where user_id=p_user;
 if balance<item.price then return jsonb_build_object('error','insufficient'); end if;
 insert into reward_inventory(user_id,reward_id) values(p_user,item.id);
 insert into point_movements(user_id,reward_id,amount,label) values(p_user,item.id,-item.price,item.name);
 return jsonb_build_object('ok',true);
end;$$;
create function public.picrout_equip_reward(p_user uuid,p_reward text) returns jsonb language plpgsql set search_path=public,pg_temp as $$
begin
 perform pg_advisory_xact_lock(hashtextextended(p_user::text,4109));
 if p_reward is not null and not exists(select 1 from reward_inventory where user_id=p_user and reward_id=p_reward) then return jsonb_build_object('error','not_found'); end if;
 update reward_inventory set equipped=false where user_id=p_user and equipped;
 if p_reward is not null then update reward_inventory set equipped=true where user_id=p_user and reward_id=p_reward; end if;
 return jsonb_build_object('ok',true);
end;$$;
create function public.picrout_progress(p_user uuid) returns jsonb language sql stable set search_path=public,pg_temp as $$
 with local_today as (select (now() at time zone 'America/Bogota')::date as d),
 totals as (select coalesce(sum(amount),0) balance,coalesce(sum(amount) filter(where amount>0),0) earned,-coalesce(sum(amount) filter(where amount<0),0) spent from point_movements where user_id=p_user),
 days as (select (scheduled_start_at at time zone 'America/Bogota')::date d,bool_or(status='completed') done,bool_and(evidence_deadline_at<=now() and status in ('missed','rejected')) closed from routine_occurrences where user_id=p_user and scheduled_start_at<=now() group by 1),
 streak_groups as (select d,done,sum(case when not done and closed then 1 else 0 end) over(order by d) grp from days),
 streaks as (select grp,count(*) filter(where done) n from streak_groups group by grp),
 calendar_week as (select local_today.d - offsets.n as calendar_date from local_today cross join generate_series(0,6) as offsets(n)),
 stats as (select count(*) filter(where status='completed') completed,count(*) filter(where status='completed' and completed_at>=now()-interval '7 days') week_completed,count(*) filter(where status='completed' and completed_at>=now()-interval '30 days') month_completed,count(*) filter(where status='completed' and completed_at>=now()-interval '365 days') year_completed from routine_occurrences where user_id=p_user)
 select jsonb_build_object('balance',balance,'earned',earned,'spent',spent,'xp',earned,'level',1+earned/100,'level_xp',earned%100,
 'streak',coalesce((select n from streaks order by grp desc limit 1),0),'best_streak',coalesce((select max(n) from streaks),0),
 'completed',completed,'week_completed',week_completed,'month_completed',month_completed,'year_completed',year_completed,
 'week',coalesce((select jsonb_agg(jsonb_build_object('date',w.calendar_date,'completed',coalesce(d.done,false)) order by w.calendar_date) from calendar_week w left join days d on d.d=w.calendar_date),'[]'::jsonb),
 'movements',coalesce((select jsonb_agg(to_jsonb(m) order by m.created_at desc,m.id) from (select id,amount,label,created_at from point_movements where user_id=p_user order by created_at desc,id limit 50) m),'[]'::jsonb),
 'rewards',coalesce((select jsonb_agg(jsonb_build_object('id',c.id,'name',c.name,'description',c.description,'price',c.price,'owned',i.reward_id is not null,'equipped',coalesce(i.equipped,false)) order by c.price,c.id) from reward_catalog c left join reward_inventory i on i.reward_id=c.id and i.user_id=p_user where c.active or i.reward_id is not null),'[]'::jsonb)) from totals cross join stats;
$$;
revoke all on function public.picrout_progress(uuid),public.picrout_redeem(uuid,text),public.picrout_equip_reward(uuid,text) from public,anon,authenticated;
grant execute on function public.picrout_progress(uuid),public.picrout_redeem(uuid,text),public.picrout_equip_reward(uuid,text) to service_role;
notify pgrst,'reload schema';
commit;
