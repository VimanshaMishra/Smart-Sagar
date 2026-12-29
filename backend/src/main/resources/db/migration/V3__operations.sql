CREATE EXTENSION IF NOT EXISTS postgis;

CREATE TABLE accounts (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email VARCHAR(254) NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    role TEXT NOT NULL CHECK (role IN ('FISHERMAN','RESEARCHER','OPERATOR','ADMIN')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE sessions (
    token_hash TEXT PRIMARY KEY,
    account_id BIGINT NOT NULL REFERENCES accounts,
    expires_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX sessions_user ON sessions(account_id);
CREATE TABLE audit_log (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    actor BIGINT REFERENCES accounts,
    event TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE vessels (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    owner_id BIGINT NOT NULL REFERENCES accounts,
    name VARCHAR(100) NOT NULL,
    crew INT NOT NULL CHECK(crew > 0),
    UNIQUE(owner_id,name)
);
CREATE TABLE positions (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    vessel_id BIGINT NOT NULL REFERENCES vessels,
    point geography(Point,4326) NOT NULL,
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX positions_history ON positions(vessel_id,id DESC);
ALTER TABLE radio_stations ADD COLUMN point geography(Point,4326)
    GENERATED ALWAYS AS (ST_SetSRID(ST_MakePoint(longitude,latitude),4326)::geography) STORED;
CREATE INDEX station_distance ON radio_stations USING gist(point);
ALTER TABLE fishing_zones ADD COLUMN boundary geometry(Polygon,4326);
CREATE FUNCTION zone_envelope() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF NEW.boundary IS NULL THEN
        NEW.boundary := ST_MakeEnvelope(NEW.min_lng,NEW.min_lat,NEW.max_lng,NEW.max_lat,4326);
    END IF;
    RETURN NEW;
END $$;
CREATE TRIGGER zone_shape BEFORE INSERT OR UPDATE ON fishing_zones FOR EACH ROW EXECUTE FUNCTION zone_envelope();
UPDATE fishing_zones SET boundary=ST_MakeEnvelope(min_lng,min_lat,max_lng,max_lat,4326);
ALTER TABLE fishing_zones ALTER COLUMN boundary SET NOT NULL;
CREATE INDEX zone_geometry ON fishing_zones USING gist(boundary);
CREATE INDEX zone_distance ON fishing_zones USING gist((boundary::geography));
CREATE TABLE violations (
    position_id BIGINT REFERENCES positions,
    zone_id BIGINT REFERENCES fishing_zones,
    PRIMARY KEY(position_id,zone_id)
);
ALTER TABLE sos_incidents ADD COLUMN owner_id BIGINT REFERENCES accounts,
    ADD COLUMN operator_id BIGINT REFERENCES accounts,
    ADD COLUMN vessel_id BIGINT REFERENCES vessels,
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
DROP INDEX uq_sos_request_key;
CREATE UNIQUE INDEX uq_incident_retry ON sos_incidents(owner_id,request_key);
CREATE INDEX owner_history ON sos_incidents(owner_id,id DESC);
CREATE TABLE incident_events (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    incident_id BIGINT NOT NULL REFERENCES sos_incidents,
    actor BIGINT REFERENCES accounts,
    state TEXT NOT NULL,
    occurred_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX incident_timeline ON incident_events(incident_id,id);
CREATE TABLE outbox (
    event_id BIGINT PRIMARY KEY REFERENCES incident_events,
    attempts INT NOT NULL DEFAULT 0,
    next_attempt TIMESTAMPTZ NOT NULL DEFAULT now(),
    published_at TIMESTAMPTZ,
    dead BOOLEAN NOT NULL DEFAULT false
);
CREATE INDEX pending ON outbox(next_attempt) WHERE published_at IS NULL AND NOT dead;
CREATE TABLE notifications (
    event_id BIGINT PRIMARY KEY REFERENCES incident_events,
    delivered_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE observations (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    species VARCHAR(100) NOT NULL,
    region VARCHAR(100) NOT NULL,
    observed_on DATE NOT NULL,
    sightings INT NOT NULL CHECK(sightings >= 0),
    source VARCHAR(255) NOT NULL,
    UNIQUE(species,region,observed_on,source)
);
CREATE INDEX species_history ON observations(lower(species),observed_on);
CREATE TABLE weather_snapshots (
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    observed_at TIMESTAMPTZ NOT NULL,
    temperature DOUBLE PRECISION NOT NULL,
    wind DOUBLE PRECISION NOT NULL,
    condition TEXT NOT NULL,
    PRIMARY KEY(latitude,longitude,observed_at)
);
ALTER TABLE market_price ADD COLUMN recorded_at TIMESTAMPTZ DEFAULT now(),
    ADD COLUMN source TEXT NOT NULL DEFAULT 'Sample';
CREATE INDEX latest_prices ON market_price(fish_name,recorded_at DESC);
