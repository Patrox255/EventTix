alter table public.standing_section
    add location_section_subdivision_id bigint not null
        constraint standing_section_location_section_subdivision_id_fk
            references public.location_section_subdivision
            on delete restrict;


alter table public.seated_section
    add location_section_subdivision_id bigint not null
        constraint seated_section_location_section_subdivision_id_fk
            references public.location_section_subdivision
            on delete restrict;

