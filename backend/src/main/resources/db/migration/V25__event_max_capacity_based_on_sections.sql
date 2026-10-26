alter table event
    add max_capacity integer default 0 not null;

create index event_max_capacity_index
    on event (max_capacity);