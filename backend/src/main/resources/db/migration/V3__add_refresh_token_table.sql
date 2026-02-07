create table public.refresh_tokens
(
    id          serial8               not null
        constraint refresh_tokens_pk
            primary key,
    user_id     serial                not null
        constraint refresh_tokens_user_id_fk
            references public."user"
            on delete cascade,
    token       text                  not null,
    expiry_date timestamp             not null,
    revoked     boolean default false not null
);

