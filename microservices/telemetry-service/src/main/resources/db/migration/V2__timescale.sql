SELECT create_hypertable('measurements', 'measured_at', chunk_time_interval => INTERVAL '7 days');
SELECT add_retention_policy('measurements', INTERVAL '90 days');
