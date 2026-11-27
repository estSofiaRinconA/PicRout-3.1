begin;
create table public.routine_occurrences (
 id uuid primary key default gen_random_uuid(), routine_id uuid not null, user_id uuid not null,
 scheduled_start_at timestamptz not null, scheduled_end_at timestamptz not null, evidence_deadline_at timestamptz not null,
 status text not null default 'scheduled' check(status in ('scheduled','in_progress','awaiting_evidence','verifying','rejected','completed','missed','technical_error')),
 completed_at timestamptz, points_awarded integer not null default 0 check(points_awarded>=0),
 foreign key(routine_id,user_id) references public.routines(id,user_id) on delete cascade,
 unique(routine_id,scheduled_start_at), check(scheduled_end_at>scheduled_start_at), check(evidence_deadline_at=scheduled_end_at+interval '15 minutes')
);
create index occurrences_user_start_idx on public.routine_occurrences(user_id,scheduled_start_at);
alter table public.routine_occurrences enable row level security;
revoke all on public.routine_occurrences from public,anon,authenticated;
grant select on public.routine_occurrences to authenticated;
create policy own_occurrences_read on public.routine_occurrences for select to authenticated using(auth.uid()=user_id);
commit;
