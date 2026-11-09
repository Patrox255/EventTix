alter table ticket
    add order_id uuid
        constraint ticket_order_id_fk
            references "order";

