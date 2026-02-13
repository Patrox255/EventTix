alter table public.seat
alter column seat_number type text using seat_number::text;