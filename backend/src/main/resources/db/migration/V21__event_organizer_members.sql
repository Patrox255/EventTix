alter table event
    add creator_id integer not null
        constraint event_user_id_fk
            references "user"
            on delete set null;

drop table organizer_creator;

create table organizer_member_role
(
    id   serial not null
        constraint organizer_member_role_pk
            primary key,
    name text   not null
);

insert into organizer_member_role (id, name) values (1, 'ADMIN');
insert into organizer_member_role (id, name) values (2, 'MEMBER');

create unique index organizer_member_role_name_uindex
    on organizer_member_role (name);

create table organizer_member
(
    id           serial  not null
        constraint organizer_member_pk
            primary key,
    organizer_id uuid not null
        constraint organizer_member_organizer_id_fk
            references organizer
            on delete cascade,
    user_id      integer not null
        constraint organizer_member_user_id_fk
            references "user"
            on delete cascade,
    member_role_id integer not null default 2
        constraint organizer_member_member_role_id_fk
            references organizer_member_role
            on delete set null
);

create unique index organizer_member_user_id_organizer_id_uindex
    on organizer_member (user_id, organizer_id);