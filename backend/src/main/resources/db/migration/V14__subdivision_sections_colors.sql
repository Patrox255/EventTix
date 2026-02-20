alter table public.seated_section
    add color varchar(7) default '#FFFFFF' not null;

alter table public.standing_section
    add color varchar(7) default '#FFFFFF' not null;