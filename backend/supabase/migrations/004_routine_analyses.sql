begin;
create table public.routine_analyses (
 id uuid primary key default gen_random_uuid(), user_id uuid not null references auth.users(id) on delete cascade,
 draft jsonb not null, category text not null, difficulty text not null check(difficulty in ('easy','medium','hard','advanced')),
 verification_method text not null check(verification_method in ('single_photo','before_after','quiz')),
 criteria text not null, points integer not null check(points in (5,10,15,20)), created_at timestamptz not null default now(),
 check(points=case difficulty when 'easy' then 5 when 'medium' then 10 when 'hard' then 15 when 'advanced' then 20 end)
);
alter table public.routine_analyses enable row level security;
revoke all on public.routine_analyses from public,anon,authenticated;
grant select,insert,update on public.routine_analyses to service_role;
commit;
