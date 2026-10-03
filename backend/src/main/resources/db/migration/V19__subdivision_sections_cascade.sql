alter table seated_section
    drop constraint seated_section_location_section_subdivision_id_fk;

alter table seated_section
    add constraint seated_section_location_section_subdivision_id_fk
        foreign key (location_section_subdivision_id) references location_section_subdivision
            on delete cascade;

alter table standing_section
    drop constraint standing_section_location_section_subdivision_id_fk;

alter table standing_section
    add constraint standing_section_location_section_subdivision_id_fk
        foreign key (location_section_subdivision_id) references location_section_subdivision
            on delete cascade;

