alter table location_section_subdivision
    add version_group_id uuid default gen_random_uuid() not null;

alter table location_section_subdivision
    add version integer default 0 not null;

create unique index location_section_subdivision_version_group_id_version_uindex
    on location_section_subdivision (version_group_id, version);

