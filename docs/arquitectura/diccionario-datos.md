# Diccionario de datos
Derivado de migraciones 001–009; se conservan restricciones originales y cambios ALTER. auth.users y storage.objects son gestionadas por Supabase; no se reproducen sus esquemas internos.

## profiles
Origen: `001_auth_profiles.sql`. RLS habilitado.

| Campo o restricción | Definición SQL |
| --- | --- |
| id | `id uuid primary key references auth.users(id) on delete cascade` |
| name | `name text not null check (char_length(btrim(name)) between 2 and 80)` |
| created_at | `created_at timestamptz not null default now()` |

## routines
Origen: `002_routines_schedules.sql`. RLS habilitado.

| Campo o restricción | Definición SQL |
| --- | --- |
| id | `id uuid primary key default gen_random_uuid()` |
| user_id | `user_id uuid not null references auth.users(id) on delete cascade` |
| name | `name text not null check(char_length(btrim(name)) between 1 and 80)` |
| description | `description text not null check(char_length(btrim(description)) between 1 and 500)` |
| category | `category text` |
| difficulty | `difficulty text` |
| verification_method | `verification_method text check(verification_method in ('single_photo','before_after','quiz'))` |
| verification_criteria | `verification_criteria jsonb` |
| points | `points integer check(points in (5,10,15,20))` |
| active | `active boolean not null default true` |
| created_at | `created_at timestamptz not null default now()` |
| unique(id,user_id) | `unique(id,user_id)` |
| analysis_id | `analysis_id uuid unique references public.routine_analyses(id)` |
| schedule_changed_at | `schedule_changed_at timestamptz` |

## routine_schedules
Origen: `002_routines_schedules.sql`. RLS habilitado.

| Campo o restricción | Definición SQL |
| --- | --- |
| id | `id uuid primary key default gen_random_uuid()` |
| routine_id | `routine_id uuid not null` |
| user_id | `user_id uuid not null` |
| weekday | `weekday smallint not null check(weekday between 1 and 7)` |
| start_time | `start_time time(0) not null check(start_time < time '24:00')` |
| duration_minutes | `duration_minutes integer not null check(duration_minutes between 1 and 720)` |
| timezone | `timezone text not null default 'America/Bogota' check(timezone='America/Bogota')` |
| foreign | `foreign key(routine_id,user_id) references public.routines(id,user_id) on delete cascade` |
| unique(routine_id,weekday) | `unique(routine_id,weekday)` |

## routine_occurrences
Origen: `003_routine_occurrences.sql`. RLS habilitado.

| Campo o restricción | Definición SQL |
| --- | --- |
| id | `id uuid primary key default gen_random_uuid()` |
| routine_id | `routine_id uuid not null` |
| user_id | `user_id uuid not null` |
| scheduled_start_at | `scheduled_start_at timestamptz not null` |
| scheduled_end_at | `scheduled_end_at timestamptz not null` |
| evidence_deadline_at | `evidence_deadline_at timestamptz not null` |
| status | `status text not null default 'scheduled' check(status in ('scheduled','in_progress','awaiting_evidence','verifying','rejected','completed','missed','technical_error'))` |
| completed_at | `completed_at timestamptz` |
| points_awarded | `points_awarded integer not null default 0 check(points_awarded>=0)` |
| foreign | `foreign key(routine_id,user_id) references public.routines(id,user_id) on delete cascade` |
| unique(routine_id,scheduled_start_at) | `unique(routine_id,scheduled_start_at)` |
| check(scheduled_end_at>scheduled_start_at) | `check(scheduled_end_at>scheduled_start_at)` |
| check(evidence_deadline_at=scheduled_end_at+interval | `check(evidence_deadline_at=scheduled_end_at+interval '15 minutes')` |

## routine_analyses
Origen: `004_routine_analyses.sql`. RLS habilitado.

| Campo o restricción | Definición SQL |
| --- | --- |
| id | `id uuid primary key default gen_random_uuid()` |
| user_id | `user_id uuid not null references auth.users(id) on delete cascade` |
| draft | `draft jsonb not null` |
| category | `category text not null` |
| difficulty | `difficulty text not null check(difficulty in ('easy','medium','hard','advanced'))` |
| verification_method | `verification_method text not null check(verification_method in ('single_photo','before_after','quiz'))` |
| criteria | `criteria text not null` |
| points | `points integer not null check(points in (5,10,15,20))` |
| created_at | `created_at timestamptz not null default now()` |
| check(points=case | `check(points=case difficulty when 'easy' then 5 when 'medium' then 10 when 'hard' then 15 when 'advanced' then 20 end)` |

## verification_requests
Origen: `005_verifications.sql`. RLS habilitado.

| Campo o restricción | Definición SQL |
| --- | --- |
| id | `id uuid primary key default gen_random_uuid()` |
| occurrence_id | `occurrence_id uuid not null unique references public.routine_occurrences(id) on delete cascade` |
| user_id | `user_id uuid not null references auth.users(id) on delete cascade` |
| method | `method text not null check(method in ('single_photo','before_after','quiz'))` |
| status | `status text not null default 'ready' check(status in ('ready','processing','rejected','completed','technical_error'))` |
| initial_path | `initial_path text` |
| candidate_path | `candidate_path text` |
| action | `action text check(action in ('initial','final','quiz_generate'))` |
| operation_id | `operation_id uuid` |
| lease_until | `lease_until timestamptz` |
| round | `round integer not null default 0 check(round>=0)` |
| reason | `reason text` |
| correction | `correction text` |
| updated_at | `updated_at timestamptz not null default now()` |

## verification_photos
Origen: `005_verifications.sql`. RLS habilitado.

| Campo o restricción | Definición SQL |
| --- | --- |
| id | `id uuid primary key default gen_random_uuid()` |
| request_id | `request_id uuid not null references public.verification_requests(id) on delete cascade` |
| user_id | `user_id uuid not null references auth.users(id) on delete cascade` |
| stage | `stage text not null check(stage in ('initial','final'))` |
| object_path | `object_path text not null unique` |
| sha256 | `sha256 text not null check(sha256 ~ '^[0-9a-f]{64}$')` |
| uploaded | `uploaded boolean not null default false` |
| received_at | `received_at timestamptz not null default now()` |

## quiz_questions
Origen: `006_quizzes.sql`. RLS habilitado.

| Campo o restricción | Definición SQL |
| --- | --- |
| request_id | `request_id uuid not null references public.verification_requests(id) on delete cascade` |
| round | `round integer not null check(round>0)` |
| position | `position integer not null check(position between 1 and 5)` |
| question | `question text not null check(char_length(question) between 1 and 300)` |
| options | `options jsonb not null check(jsonb_typeof(options)='array' and jsonb_array_length(options)=4)` |
| correct_index | `correct_index integer not null check(correct_index between 0 and 3)` |
| primary | `primary key(request_id,round,position)` |

## quiz_attempts
Origen: `006_quizzes.sql`. RLS habilitado.

| Campo o restricción | Definición SQL |
| --- | --- |
| request_id | `request_id uuid not null references public.verification_requests(id) on delete cascade` |
| round | `round integer not null` |
| answers | `answers jsonb not null` |
| score | `score integer not null check(score between 0 and 5)` |
| accepted | `accepted boolean not null` |
| submitted_at | `submitted_at timestamptz not null default now()` |
| primary | `primary key(request_id,round)` |

## reward_catalog
Origen: `009_gamification.sql`. RLS habilitado.

| Campo o restricción | Definición SQL |
| --- | --- |
| id | `id text primary key` |
| name | `name text not null` |
| description | `description text not null` |
| price | `price integer not null check(price>0)` |
| active | `active boolean not null default true` |

## reward_inventory
Origen: `009_gamification.sql`. RLS habilitado.

| Campo o restricción | Definición SQL |
| --- | --- |
| user_id | `user_id uuid not null references auth.users(id) on delete cascade` |
| reward_id | `reward_id text not null references public.reward_catalog(id)` |
| acquired_at | `acquired_at timestamptz not null default now()` |
| equipped | `equipped boolean not null default false` |
| primary | `primary key(user_id,reward_id)` |

## point_movements
Origen: `009_gamification.sql`. RLS habilitado.

| Campo o restricción | Definición SQL |
| --- | --- |
| id | `id uuid primary key default gen_random_uuid()` |
| user_id | `user_id uuid not null references auth.users(id) on delete cascade` |
| occurrence_id | `occurrence_id uuid` |
| reward_id | `reward_id text references public.reward_catalog(id)` |
| amount | `amount integer not null` |
| label | `label text not null` |
| created_at | `created_at timestamptz not null default now()` |
| check | `check ((occurrence_id is not null and reward_id is null and amount in (5,10,15,20)) or (occurrence_id is null and reward_id is not null and amount<0))` |
| unique(occurrence_id) | `unique(occurrence_id)` |
| unique(user_id,reward_id) | `unique(user_id,reward_id)` |
