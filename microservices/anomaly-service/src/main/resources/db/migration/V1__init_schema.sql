-- anomaly-service : schéma initial (anomalies, alerts, interventions)

CREATE TABLE anomalies (
    id                    UUID PRIMARY KEY,
    equipment_id          UUID NOT NULL,
    equipment_code        VARCHAR(100),
    equipment_name        VARCHAR(255),
    sensor_id             UUID NOT NULL,
    sensor_code           VARCHAR(100),
    detected_at           TIMESTAMPTZ NOT NULL,
    anomaly_type          VARCHAR(100) NOT NULL,
    severity              VARCHAR(32) NOT NULL,
    cnn_score             DOUBLE PRECISION NOT NULL,
    tcn_score             DOUBLE PRECISION NOT NULL,
    combined_score        DOUBLE PRECISION NOT NULL,
    cnn_prediction        VARCHAR(64) NOT NULL,
    tcn_prediction        VARCHAR(64) NOT NULL,
    model_agreement       BOOLEAN NOT NULL DEFAULT TRUE,
    window_size           INTEGER,
    qualification         VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    qualification_comment VARCHAR(1000),
    qualified_by          VARCHAR(255),
    qualified_at          TIMESTAMPTZ,
    description           VARCHAR(1000),
    created_at            TIMESTAMPTZ NOT NULL,
    CONSTRAINT ck_anomalies_severity
        CHECK (severity IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    CONSTRAINT ck_anomalies_qualification
        CHECK (qualification IN ('PENDING', 'CONFIRMED', 'FALSE_POSITIVE', 'UNDER_INVESTIGATION'))
);

CREATE TABLE alerts (
    id              UUID PRIMARY KEY,
    anomaly_id      UUID NOT NULL,
    equipment_id    UUID NOT NULL,
    equipment_name  VARCHAR(255),
    title           VARCHAR(255) NOT NULL,
    message         VARCHAR(1000),
    severity        VARCHAR(32) NOT NULL,
    status          VARCHAR(32) NOT NULL DEFAULT 'OPEN',
    report_summary  VARCHAR(2000),
    acknowledged_by VARCHAR(255),
    acknowledged_at TIMESTAMPTZ,
    escalated_by    VARCHAR(255),
    escalated_at    TIMESTAMPTZ,
    closed_by       VARCHAR(255),
    closed_at       TIMESTAMPTZ,
    created_at      TIMESTAMPTZ NOT NULL,
    updated_at      TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_alerts_anomaly FOREIGN KEY (anomaly_id) REFERENCES anomalies (id),
    CONSTRAINT ck_alerts_severity CHECK (severity IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    CONSTRAINT ck_alerts_status CHECK (status IN ('OPEN', 'ACKNOWLEDGED', 'ESCALATED', 'CLOSED'))
);

CREATE TABLE interventions (
    id                       UUID PRIMARY KEY,
    anomaly_id               UUID,
    alert_id                 UUID,
    equipment_id             UUID NOT NULL,
    equipment_name           VARCHAR(255),
    title                    VARCHAR(255) NOT NULL,
    description              VARCHAR(2000),
    priority                 VARCHAR(32) NOT NULL DEFAULT 'MEDIUM',
    status                   VARCHAR(32) NOT NULL DEFAULT 'PLANNED',
    assigned_technician_id   VARCHAR(255),
    assigned_technician_name VARCHAR(255),
    scheduled_at             TIMESTAMPTZ,
    started_at               TIMESTAMPTZ,
    completed_at             TIMESTAMPTZ,
    cancelled_at             TIMESTAMPTZ,
    completion_report        VARCHAR(2000),
    created_by               VARCHAR(255),
    created_at               TIMESTAMPTZ NOT NULL,
    updated_at               TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_interventions_anomaly FOREIGN KEY (anomaly_id) REFERENCES anomalies (id),
    CONSTRAINT fk_interventions_alert FOREIGN KEY (alert_id) REFERENCES alerts (id),
    CONSTRAINT ck_interventions_priority CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'URGENT')),
    CONSTRAINT ck_interventions_status CHECK (status IN ('PLANNED', 'ASSIGNED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'))
);

CREATE INDEX idx_anomalies_equipment     ON anomalies (equipment_id);
CREATE INDEX idx_anomalies_sensor        ON anomalies (sensor_id);
CREATE INDEX idx_anomalies_severity      ON anomalies (severity);
CREATE INDEX idx_anomalies_qualification ON anomalies (qualification);
CREATE INDEX idx_anomalies_detected_at   ON anomalies (detected_at DESC);

CREATE INDEX idx_alerts_anomaly          ON alerts (anomaly_id);
CREATE INDEX idx_alerts_status           ON alerts (status);
CREATE INDEX idx_alerts_severity         ON alerts (severity);

CREATE INDEX idx_interventions_tech      ON interventions (assigned_technician_id);
CREATE INDEX idx_interventions_status    ON interventions (status);
CREATE INDEX idx_interventions_equipment ON interventions (equipment_id);
