alter table ticket
    alter column qr_token drop not null;

alter table ticket
    alter column scanned_by_user_id drop not null;

