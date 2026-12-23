create table customer (
                          id          bigserial primary key,
                          full_name   varchar(100) not null,
                          created_at  timestamp    not null default now()
);

create table account (
                         id           bigserial primary key,
                         iban         varchar(34)    not null unique,
                         customer_id  bigint         not null references customer (id),
                         balance      numeric(19, 2) not null check (balance >= 0),
                         currency     varchar(3)     not null,
                         version      bigint         not null default 0,
                         created_at   timestamp      not null default now()
);

create index idx_account_customer on account (customer_id);