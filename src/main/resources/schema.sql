create table if not exists registrations (
    id char(36) primary key,
    name varchar(100) not null,
    email varchar(254) not null,
    received_at timestamp not null default current_timestamp
);
