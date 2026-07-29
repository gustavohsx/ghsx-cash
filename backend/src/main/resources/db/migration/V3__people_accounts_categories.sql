create table persons (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references users(id),
  name varchar(120) not null,
  relation varchar(80),
  active boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table accounts (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references users(id),
  person_id uuid not null references persons(id),
  name varchar(120) not null,
  type varchar(40) not null,
  institution varchar(120),
  initial_balance numeric(19,2) not null default 0,
  currency char(3) not null default 'BRL',
  active boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table categories (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references users(id),
  name varchar(120) not null,
  type varchar(40) not null,
  active boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
