CREATE EXTENSION IF NOT EXISTS postgis;

ALTER TABLE public.location
    DROP COLUMN latitude,
    DROP COLUMN longitude,
    ADD COLUMN coords geography(Point, 4326);

CREATE INDEX idx_location_coords ON public.location USING GIST (coords);