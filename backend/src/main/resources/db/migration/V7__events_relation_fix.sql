alter table public.event
drop column event_information_id;

alter table public.event_information
drop constraint event_information_pk;

drop index if exists public.event_information_pk;

alter table public.event_information
drop column id;

alter table public.event_information
add column id uuid not null primary key ;

drop sequence if exists public.event_information_id_seq;

alter table public.event_information
    add constraint event_information_event_id_fk
        foreign key (id) references public.event;



