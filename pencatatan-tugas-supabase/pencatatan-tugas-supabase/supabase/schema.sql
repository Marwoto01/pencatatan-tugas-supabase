-- Jalankan di Supabase Dashboard > SQL Editor

create table if not exists public.courses (
  id         uuid primary key default gen_random_uuid(),
  user_id    uuid not null default auth.uid() references auth.users(id) on delete cascade,
  name       text not null,
  lecturer   text,
  created_at timestamptz not null default now()
);

create table if not exists public.tasks (
  id          uuid primary key default gen_random_uuid(),
  user_id     uuid not null default auth.uid() references auth.users(id) on delete cascade,
  course_id   uuid references public.courses(id) on delete set null,
  title       text not null,
  description text,
  deadline    date,
  is_done     boolean not null default false,
  created_at  timestamptz not null default now()
);

-- AUTHORIZATION: tiap user hanya boleh akses baris miliknya
alter table public.courses enable row level security;
alter table public.tasks   enable row level security;

create policy "courses_owner_all" on public.courses
  for all to authenticated
  using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "tasks_owner_all" on public.tasks
  for all to authenticated
  using (auth.uid() = user_id) with check (auth.uid() = user_id);

-- Role anon (tanpa login) tidak diberi akses sama sekali
revoke all on public.courses, public.tasks from anon;
grant select, insert, update, delete on public.courses, public.tasks to authenticated;
