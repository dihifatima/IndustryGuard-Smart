-- telemetry-service : schéma initial
-- Ne jamais modifier ce fichier une fois appliqué : créer V3__..., V4__... pour chaque évolution.

CREATE EXTENSION IF NOT EXISTS timescaledb;

CREATE TABLE telemetry_batches (
    id               UUID PRIMARY KEY,
    equipment_id     UUID         NOT NULL,
    file_name        VARCHAR(255) NOT NULL,
    imported_by      VARCHAR(100) NOT NULL,   -- sub du JWT
    imported_by_name VARCHAR(150),            -- preferred_username du JWT
    status           VARCHAR(30)  NOT NULL,   -- IN_PROGRESS, COMPLETED, COMPLETED_WITH_ERRORS, FAILED, DELETING
    row_count        BIGINT       NOT NULL DEFAULT 0,
    rejected_rows    BIGINT       NOT NULL DEFAULT 0,
    error_message    VARCHAR(500),
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    finished_at      TIMESTAMPTZ
);

CREATE TABLE signals (
    id           UUID PRIMARY KEY,
    equipment_id UUID         NOT NULL,
    sensor_id    UUID,                        -- NULL si la colonne n'est pas un capteur
    name         VARCHAR(100) NOT NULL,
    value_type   VARCHAR(10)  NOT NULL,       -- NUMERIC ou TEXT
    unit         VARCHAR(30),
    UNIQUE (equipment_id, name)
);
CREATE UNIQUE INDEX uq_signals_sensor ON signals(sensor_id) WHERE sensor_id IS NOT NULL;

CREATE TABLE measurements (
    signal_id   UUID        NOT NULL REFERENCES signals(id),
    measured_at TIMESTAMPTZ NOT NULL,
    value_num   DOUBLE PRECISION,
    value_text  VARCHAR(255),
    batch_id    UUID REFERENCES telemetry_batches(id),
    PRIMARY KEY (signal_id, measured_at),
    CHECK (num_nonnulls(value_num, value_text) = 1)
);
CREATE INDEX idx_measurements_batch ON measurements(batch_id);
