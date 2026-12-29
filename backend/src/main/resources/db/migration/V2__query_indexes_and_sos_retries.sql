CREATE INDEX idx_species_type_id ON marine_species (species_type, id);
CREATE INDEX idx_zone_type_id ON fishing_zones (zone_type, id);
CREATE INDEX idx_predictions_recent ON fish_predictions (created_at, id);
ALTER TABLE sos_incidents ADD COLUMN request_key VARCHAR(36);
CREATE UNIQUE INDEX uq_sos_request_key ON sos_incidents (request_key);
