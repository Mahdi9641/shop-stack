create table if not exists users (
  id bigserial primary key,
  email varchar(255) not null unique,
  password varchar(255) not null,
  full_name varchar(255) not null,
  roles varchar(255) not null,
  created_at timestamp not null default now(),
  updated_at timestamp
);

create table if not exists products (
    id bigserial primary key,
    sku varchar(64) not null unique,
    title varchar(255) not null,
    description text,
    price numeric(19,2) not null,
    image bytea,
    created_at timestamp not null default now(),
    updated_at timestamp
    );



create table if not exists inventory_items (
  id bigserial primary key,
  product_id bigint not null references products(id),
  quantity int not null,
  reserved int not null default 0,
  updated_at timestamp
);

create table if not exists orders (
  id bigserial primary key,
  user_id bigint not null references users(id),
  status varchar(32) not null,
  total numeric(19,2) not null,
  created_at timestamp not null default now()
);

create table if not exists order_items (
  id bigserial primary key,
  order_id bigint not null references orders(id),
  product_id bigint not null references products(id),
  quantity int not null,
  price numeric(19,2) not null
);
