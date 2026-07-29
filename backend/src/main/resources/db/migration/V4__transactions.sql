create table transactions (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references users(id),
  person_id uuid not null references persons(id),
  account_id uuid not null references accounts(id),
  category_id uuid references categories(id),
  transfer_group_id uuid,
  type varchar(40) not null,
  status varchar(40) not null,
  amount numeric(19,2) not null,
  occurred_on date not null,
  description varchar(255) not null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create index idx_transactions_user_month on transactions(user_id, occurred_on);
create index idx_transactions_transfer_group on transactions(transfer_group_id);
