create table person
(
    id         bigint                   not null generated always as identity primary key ,
    created_at timestamp with time zone not null default now(),
    updated_at timestamp with time zone not null default now(),
    key        uuid                     not null unique ,
    name       varchar(255)             not null,
    age        int
)