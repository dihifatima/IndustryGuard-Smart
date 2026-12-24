-- Les lignes existantes ont des scores simulés : on les supprime avec leurs dépendances.
DELETE FROM interventions WHERE anomaly_id IS NOT NULL OR alert_id IS NOT NULL;
DELETE FROM alerts;
DELETE FROM anomalies;

ALTER TABLE anomalies ADD COLUMN is_anomaly BOOLEAN NOT NULL;
