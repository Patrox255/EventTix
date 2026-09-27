alter table location_manager
    drop constraint location_manager_user_id_fk;

alter table location_manager
    add constraint location_manager_user_id_fk
        foreign key (user_id) references "user"
            on delete cascade;

alter table location_manager
    drop constraint location_manager_location_id_fk;

alter table location_manager
    add constraint location_manager_location_id_fk
        foreign key (location_id) references location
            on delete cascade;

