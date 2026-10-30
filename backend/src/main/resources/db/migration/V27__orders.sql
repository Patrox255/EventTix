create table order_status
(
    id   integer not null
        constraint order_status_pk
            primary key,
    name text    not null
);

create unique index order_status_name_uindex
    on order_status (name);

insert into order_status (id, name) values (1,  'PENDING');
insert into order_status (id, name) values (2,  'PAID');
insert into order_status (id, name) values (3,  'EXPIRED');
insert into order_status (id, name) values (4,  'REFUNDED');

create table "order"
(
    id                uuid    default gen_random_uuid() not null
        constraint id
            primary key,
    status_id         integer                           not null
        constraint order_order_status_id_fk
            references order_status (id)
            on update cascade on delete restrict,
    price             decimal default 0.00              not null,
    stripe_session_id text,
    expires_at        timestamptz                       not null,
    user_order_number text                              not null,
    user_id           integer                           not null
        constraint order_user_id_fk
            references "user"
            on update cascade on delete set null
);

create unique index order_user_order_number__uindex
    on "order" (user_order_number, user_id);

alter table ticket
    add qr_token text not null;

alter table ticket
    add scanned_at timestamptz;

alter table ticket
    add scanned_by_user_id integer not null
        constraint ticket_user_id_fk_2
            references "user"
            on delete set null;

create unique index ticket_qr_token_uindex
    on ticket (qr_token);

