-- equipment-service : schéma initial (aligné sur les entités JPA)
-- Ne jamais modifier ce fichier une fois appliqué : créer V2__..., V3__... pour chaque évolution.

CREATE TABLE locations (
    id       UUID PRIMARY KEY,
    site     VARCHAR(255),
    workshop VARCHAR(255),
    line     VARCHAR(255),
    zone     VARCHAR(255)
);

CREATE TABLE machine_status (
    id         UUID PRIMARY KEY,
    state      VARCHAR(255) NOT NULL,
    reason     VARCHAR(255),
    updated_at TIMESTAMPTZ,
    CONSTRAINT ck_machine_status_state
        CHECK (state IN ('RUNNING', 'STOPPED', 'MAINTENANCE', 'FAULT'))
);

CREATE TABLE equipment (
    id                UUID PRIMARY KEY,
    code              VARCHAR(255) NOT NULL,
    name              VARCHAR(255) NOT NULL,
    type              VARCHAR(255),
    serial_number     VARCHAR(255),
    location_id       UUID,
    machine_status_id UUID,
    CONSTRAINT uk_equipment_code           UNIQUE (code),
    CONSTRAINT uk_equipment_serial_number  UNIQUE (serial_number),
    CONSTRAINT uk_equipment_location       UNIQUE (location_id),
    CONSTRAINT uk_equipment_machine_status UNIQUE (machine_status_id),
    CONSTRAINT fk_equipment_location       FOREIGN KEY (location_id)       REFERENCES locations (id),
    CONSTRAINT fk_equipment_machine_status FOREIGN KEY (machine_status_id) REFERENCES machine_status (id)
);

CREATE TABLE sensors (
    id                 UUID PRIMARY KEY,
    code               VARCHAR(255) NOT NULL,
    sensor_type        VARCHAR(255) NOT NULL,
    sampling_rate_hz   DOUBLE PRECISION,
    unit               VARCHAR(255),
    active             BOOLEAN NOT NULL DEFAULT TRUE,
    last_calibrated_at TIMESTAMPTZ,
    equipment_id       UUID NOT NULL,
    CONSTRAINT uk_sensors_code      UNIQUE (code),
    CONSTRAINT fk_sensors_equipment FOREIGN KEY (equipment_id) REFERENCES equipment (id)
);

CREATE TABLE characteristics (
    id                   UUID PRIMARY KEY,
    name                 VARCHAR(255) NOT NULL,
    characteristic_value VARCHAR(255),
    unit                 VARCHAR(255),
    equipment_id         UUID NOT NULL,
    CONSTRAINT fk_characteristics_equipment FOREIGN KEY (equipment_id) REFERENCES equipment (id)
);

-- Index sur les clés étrangères (listes de capteurs / caractéristiques par équipement)
CREATE INDEX idx_sensors_equipment         ON sensors (equipment_id);
CREATE INDEX idx_characteristics_equipment ON characteristics (equipment_id);
-- Filtre de recherche par état
CREATE INDEX idx_machine_status_state      ON machine_status (state);
