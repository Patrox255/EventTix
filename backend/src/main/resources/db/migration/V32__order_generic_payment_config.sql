alter table "order"
    rename column stripe_session_id to payment_session_id;

alter table "order"
    add payment_provider text;

