create table app_users (
    id       bigserial primary key,
    username varchar(60)  not null unique,
    password varchar(100) not null,
    role     varchar(20)  not null
);
