create table users (
  id uuid primary key default gen_random_uuid(),
  email varchar(320) not null unique,
  password_hash varchar(255) not null,
  two_factor_enabled boolean not null default false,
  two_factor_secret varchar(255),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
