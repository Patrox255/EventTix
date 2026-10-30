alter table ticket
    add reserved_until timestamp;

alter table ticket
    add created_at timestamptz default now() not null;

create table ticket_status
(
    id   serial not null
        constraint ticket_status_pk
            primary key,
    name text   not null
);

create unique index ticket_status_name_uindex
    on ticket_status (name);

alter table ticket
    rename column status to status_id;

alter table ticket
    alter column status_id drop default;

alter table ticket
    alter column status_id type integer using status_id::integer;

alter table ticket
    add constraint ticket_ticket_status_id_fk
        foreign key (status_id) references ticket_status (id);

insert into ticket_status(id, name) values (1, 'IN_CART');
insert into ticket_status(id, name) values (2, 'NOT_PAID');
insert into ticket_status(id, name) values (3, 'PAID');
insert into ticket_status(id, name) values (4, 'REFUNDED');
insert into ticket_status(id, name) values (5, 'CANCELLED');