alter table public.seated_section
    add grid_definition jsonb default '{"x": 1, "y": 1}' not null;

