-- Identifiant technique d'une mesure, pour GET /api/telemetry/{id}
ALTER TABLE measurements ADD COLUMN id BIGSERIAL;
CREATE INDEX idx_measurements_id ON measurements(id);
