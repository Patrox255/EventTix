create table order_billing_details
(
    id           bigserial not null
        constraint order_billing_details_pk
            primary key,
    city         text      not null,
    postal_code  text      not null,
    street       text      not null,
    first_name   text      not null,
    last_name    text      not null,
    email        text      not null,
    phone_number text,
    country      text      not null,
    company_name text,
    tax_id       text,
    state text not null,
    user_id      integer   not null
        constraint order_billing_details_user_id_fk
            references "user"
            on delete set null
);

alter table "order"
    add column billing_details_snapshot jsonb not null default '{}';

alter table "user"
    add default_order_billing_details bigint
        constraint user_order_billing_details_id_fk
            references order_billing_details
            on update cascade on delete set null;

