create table credit_cards (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references users(id),
  person_id uuid not null references persons(id),
  name varchar(120) not null,
  limit_amount numeric(19,2) not null,
  closing_day int not null check (closing_day between 1 and 31),
  due_day int not null check (due_day between 1 and 31),
  active boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table card_purchases (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references users(id),
  person_id uuid not null references persons(id),
  card_id uuid not null references credit_cards(id),
  category_id uuid references categories(id),
  description varchar(255) not null,
  purchase_date date not null,
  total_amount numeric(19,2) not null,
  installments int not null check (installments >= 1),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table card_statements (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references users(id),
  card_id uuid not null references credit_cards(id),
  reference_month date not null,
  due_date date not null,
  status varchar(40) not null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  unique(card_id, reference_month)
);

create table card_installments (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references users(id),
  purchase_id uuid not null references card_purchases(id),
  statement_id uuid not null references card_statements(id),
  installment_number int not null,
  amount numeric(19,2) not null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
