begin;
create table public.routines (
 id uuid primary key default gen_random_uuid(), user_id uuid not null references auth.users(id) on delete cascade,
 name text not null check(char_length(btrim(name)) between 1 and 80), description text not null check(char_length(btrim(description)) between 1 and 500),
 category text, difficulty text, verification_method text check(verification_method in ('single_photo','before_after','quiz')),
 verification_criteria jsonb, points integer check(points in (5,10,15,20)), active boolean not null default true,
 created_at timestamptz not null default now(), unique(id,user_id)
);
create table public.routine_schedules (
 id uuid primary key default gen_random_uuid(), routine_id uuid not null, user_id uuid not null,
 weekday smallint not null check(weekday between 1 and 7), start_time time(0) not null check(start_time < time '24:00'),
 duration_minutes integer not null check(duration_minutes between 1 and 720), timezone text not null default 'America/Bogota' check(timezone='America/Bogota'),
 foreign key(routine_id,user_id) references public.routines(id,user_id) on delete cascade, unique(routine_id,weekday)
);
create index routines_user_idx on public.routines(user_id);
create index schedules_user_idx on public.routine_schedules(user_id);
alter table public.routines enable row level security;
alter table public.routine_schedules enable row level security;
revoke all on public.routines,public.routine_schedules from public,anon,authenticated;
grant select(id,user_id,name,description,category,verification_method,points,active,created_at) on public.routines to authenticated;
grant select on public.routine_schedules to authenticated;
create policy own_routines_read on public.routines for select to authenticated using(auth.uid()=user_id);
create policy own_schedules_read on public.routine_schedules for select to authenticated using(auth.uid()=user_id);
commit;
