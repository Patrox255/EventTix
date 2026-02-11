create table public.organizer
(
    id      uuid default gen_random_uuid() not null
        constraint organizer_pk
            primary key,
    name    text                           not null,
    summary text                           not null
);

create table public.event_information
(
    id                   serial not null
        constraint event_information_pk
            primary key,
    title                text                           not null,
    summary              text                           not null,
    detailed_description text                           not null,
    organizer_id         uuid                        not null
        constraint event_information_organizer_id_fk
            references public.organizer (id)
            on delete restrict
);

create table public.location
(
    id          uuid default gen_random_uuid() not null
        constraint location_pk
            primary key,
    name        text                           not null,
    city        text                           not null,
    address     text                           not null,
    postal_code text                           not null,
    latitude    decimal(9, 6)                  not null,
    longitude   decimal(9, 6)                  not null
);

create table public.seated_section
(
    id       bigserial                  not null
        constraint seated_section_pk
            primary key,
    name     text                       not null,
    active             boolean       default true not null
);

create table public.standing_section
(
    id                 bigserial                  not null
        constraint standing_section_pk
            primary key,
    name               text                       not null,
    max_capacity integer                    not null,
    active             boolean       default true not null
);

create table public.location_section_subdivision
(
    id          bigserial not null
        constraint location_section_subdivision_pk
            primary key,
    location_id uuid      not null
        constraint location_section_subdivision_location_id_fk
            references public.location (id)
            on delete cascade,
    name        text      not null,
    active             boolean       default true not null
);

create table public.seat
(
    id                bigserial not null
        constraint seat_pk
            primary key,
    seated_section_id bigint not null
        constraint seat_seated_section_id_fk
            references public.seated_section (id)
            on delete cascade,
    seat_number       integer   not null,
    coordinate_x      integer   not null,
    coordinate_y      integer   not null
);

create unique index seat_seated_section_id_coordinate_x_coordinate_y_uindex
    on public.seat (seated_section_id, coordinate_x, coordinate_y);

create unique index seat_seated_section_id_seat_number_uindex
    on public.seat (seated_section_id, seat_number);

create table public.event
(
    id                   uuid default gen_random_uuid() not null
        constraint event_pk
            primary key,
    event_information_id int                        not null
        constraint event_event_information_id_fk
            references public.event_information (id)
            on delete restrict,
    start_datetime       timestamp                      not null,
    end_datetime         timestamp                      not null,
    status               text default 'ACTIVE'          not null,
    location_id          uuid                           not null
        constraint event_location_id_fk
            references public.location (id)
            on delete restrict,
    location_section_subdivision_id          bigint                           not null
        constraint event_location_section_subdivision_id_fk
            references public.location_section_subdivision (id)
            on delete restrict
);

create table public.event_section
(
    id                  uuid      default gen_random_uuid() not null
        constraint event_section_pk
            primary key,
    event_id            uuid                                not null
        constraint event_section_event_id_fk
            references public.event (id)
            on delete restrict,
    standing_section_id bigint default null
        constraint event_section_standing_section_id_fk
            references public.standing_section (id)
            on delete restrict,
    seated_section_id   bigint default null
        constraint event_section_seated_section_id_fk
            references public.seated_section (id)
            on delete restrict,
    price decimal(8, 2) default 0.00 not null,
    discount decimal(3, 2) default 0.00 not null,
    max_tickets_number integer default null,
    active             boolean       default true not null
);

create unique index event_section_event_id_seated_section_id_standing_section_id_uindex
    on public.event_section (event_id, seated_section_id, standing_section_id);

create table public.ticket
(
    id                  uuid                       not null
        constraint ticket_pk
            primary key,
    user_id             int                     not null
        constraint ticket_user_id_fk
            references public."user"
            on delete restrict,
    seat_id             bigint     default null
        constraint ticket_seat_id_fk
            references public.seat (id)
            on update restrict,
    standing_section_id bigint     default null
        constraint ticket_standing_section_id_fk
            references public.standing_section (id)
            on delete restrict,
    event_id uuid     not null
        constraint ticket_event_id_fk
            references public.event (id)
            on delete restrict,
    status              text         default 'NOT_PAID'          not null,
    price               decimal(8, 2) default 0.00 not null,
    discount            decimal(3, 2) default 0.00 not null
);

create table public.organizer_creator
(
    id           serial not null
        constraint organizer_creator_pk
            primary key,
    organizer_id uuid   not null
        constraint organizer_creator_organizer_id_fk
            references public.organizer (id),
    user_id      int not null
        constraint organizer_creator_user_id_fk
            references public."user"
            on delete cascade
);

create unique index organizer_creator_user_id_organizer_id_uindex
    on public.organizer_creator (user_id, organizer_id);

create table public.location_manager
(
    location_id uuid   not null,
    id          serial not null
        constraint location_manager_pk
            primary key,
    user_id     int not null,
    constraint location_manager_user_id_fk foreign key (user_id) references public."user" (id),
    constraint location_manager_location_id_fk foreign key (location_id) references public.location (id)
);

create unique index location_manager_user_id_location_id_uindex
    on public.location_manager (user_id, location_id);




