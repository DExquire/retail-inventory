create table stock_movements (
    id              bigserial primary key,
    product_id      bigint      not null references products (id) on delete cascade,
    type            varchar(20) not null,
    quantity        integer     not null,
    resulting_stock integer     not null,
    reason          varchar(200),
    created_at      timestamp
);

create index idx_movements_product on stock_movements (product_id);
