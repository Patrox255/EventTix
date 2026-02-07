create table role
(
    id   serial not null
        constraint role_pk
            primary key,
    name text   not null
);

create table "user"
(
    id       serial not null
        constraint user_pk
            primary key,
    name     text   not null,
    password text   not null,
    email    text   not null,
    role_id  serial not null
        constraint user_role_id_fk
            references role (id)
            on delete restrict
);

create unique index user_email_uindex
    on "user" (email);

create unique index user_name_uindex
    on "user" (name);

create unique index role_name_uindex
    on role (name);

create table user_profile
(
    id          serial       not null
        constraint user_profile_pk
            primary key
        constraint user_profile_user_id_fk
            references "user" (id)
            on delete cascade,
    first_name  varchar(100) not null,
    surname     varchar(100) not null,
    picture_url text,
    bio         varchar(300)
);

