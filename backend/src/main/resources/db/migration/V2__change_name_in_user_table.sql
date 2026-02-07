alter table public."user"
    rename column name to username;

alter index public.user_name_uindex rename to user_username_uindex;

