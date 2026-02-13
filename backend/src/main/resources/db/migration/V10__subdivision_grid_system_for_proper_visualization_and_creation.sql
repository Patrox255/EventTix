alter table public.location_section_subdivision
    add grid_width_height jsonb default '{"x": 1, "y": 1}' not null;

comment on column public.location_section_subdivision.grid_width_height is 'Stores object in JSON format which is intended to contain both width and height of grid subdivision in cells';

alter table public.standing_section
    add occupied_cells jsonb default '[]' not null;

comment on column public.standing_section.occupied_cells is 'Intended to hold information about which grid cells the section occupies therefore it is possible to visualize it';

alter table public.seated_section
    add occupied_cells jsonb default '[]' not null;

comment on column public.seated_section.occupied_cells is 'Intended to hold information about which grid cells the section occupies therefore it is possible to visualize it';

