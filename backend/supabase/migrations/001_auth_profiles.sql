begin;
create table public.profiles (
 id uuid primary key references auth.users(id) on delete cascade,
 name text not null check (char_length(btrim(name)) between 2 and 80),
 created_at timestamptz not null default now()
);
alter table public.profiles enable row level security;
revoke all on public.profiles from public, anon, authenticated;
grant select(id) on public.profiles to anon;
grant select on public.profiles to authenticated;
grant update(name) on public.profiles to authenticated;
create policy own_profile_read on public.profiles for select to authenticated using (auth.uid() = id);
create policy own_profile_update on public.profiles for update to authenticated using (auth.uid() = id) with check (auth.uid() = id);
create function public.create_picrout_profile() returns trigger language plpgsql security definer set search_path = '' as $$
begin
 insert into public.profiles(id,name) values(new.id,case when char_length(btrim(coalesce(new.raw_user_meta_data->>'name',''))) between 2 and 80 then btrim(new.raw_user_meta_data->>'name') else 'Usuario' end);
 return new;
end; $$;
revoke all on function public.create_picrout_profile() from public, anon, authenticated;
create trigger picrout_profile_after_signup after insert on auth.users for each row execute function public.create_picrout_profile();
commit;
