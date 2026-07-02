alter table public.location_section_subdivision
    add creator_id integer
        constraint location_section_subdivision_user_id_fk
            references public."user";

