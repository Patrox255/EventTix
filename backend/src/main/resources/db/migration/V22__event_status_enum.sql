create table event_status
(
    id   serial not null
        constraint event_status_pk
            primary key,
    name text   not null
);

create unique index event_status_name_uindex
    on event_status (name);

alter table event
    drop column status;

alter table event
    add status_id integer not null
        constraint event_event_status_id_fk
            references event_status (id)
            on delete set null;

insert into event_status (id, name) values (1, 'DRAFT');
insert into event_status (id, name) values (2, 'ACTIVE');
insert into event_status (id, name) values (3, 'ON_HOLD');
insert into event_status (id, name) values (4, 'CANCELLED');
insert into event_status (id, name) values (5, 'COMPLETED');

alter table event
    alter column status_id set default 1;


