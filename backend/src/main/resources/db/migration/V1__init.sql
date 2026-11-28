create table products (
    id            bigserial primary key,
    name          varchar(120) not null,
    sku           varchar(60)  not null unique,
    category      varchar(60),
    price         numeric(12, 2) not null,
    stock         integer      not null default 0,
    reorder_level integer      not null default 0,
    supplier      varchar(120),
    version       bigint,
    created_at    timestamp,
    updated_at    timestamp
);

create index idx_products_category on products (category);
