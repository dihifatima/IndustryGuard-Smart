-- Exécuté une seule fois, à la première création du volume postgres-data.
-- equipment_db est déjà créée via POSTGRES_DB.
CREATE DATABASE telemetry_db;
CREATE DATABASE anomaly_db;
CREATE DATABASE keycloak_db;
