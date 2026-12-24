package ma.emsi.industryguard.telemetry_service.repository;

import ma.emsi.industryguard.telemetry_service.dto.HistoryPoint;
import ma.emsi.industryguard.telemetry_service.enumeration.ValueType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.sql.Types;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Requêtes SQL propres à TimescaleDB et insertions en masse. */
@Repository
public class TelemetryJdbcRepository {

    public record Row(UUID signalId, Instant at, Double num, String text, UUID batchId) {}

    private final JdbcTemplate jdbc;

    public TelemetryJdbcRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void insertMeasurements(List<Row> rows) {
        jdbc.batchUpdate("""
                INSERT INTO measurements (signal_id, measured_at, value_num, value_text, batch_id)
                VALUES (?, ?, ?, ?, ?) ON CONFLICT DO NOTHING
                """, rows, 5000, (ps, r) -> {
            ps.setObject(1, r.signalId());
            ps.setTimestamp(2, Timestamp.from(r.at()));
            ps.setObject(3, r.num(), Types.DOUBLE);
            ps.setString(4, r.text());
            ps.setObject(5, r.batchId(), Types.OTHER);
        });
    }

    public void insertSignalIfAbsent(UUID equipmentId, UUID sensorId, String name, ValueType type, String unit) {
        jdbc.update("""
                INSERT INTO signals (id, equipment_id, sensor_id, name, value_type, unit)
                VALUES (?, ?, ?, ?, ?, ?) ON CONFLICT DO NOTHING
                """, UUID.randomUUID(), equipmentId, sensorId, name, type.name(), unit);
    }

    public void linkSensor(UUID signalId, UUID sensorId, String unit) {
        jdbc.update("UPDATE signals SET sensor_id = ?, unit = ? WHERE id = ? AND sensor_id IS NULL",
                sensorId, unit, signalId);
    }

    public List<HistoryPoint> raw(UUID signalId, Instant from, Instant to, int limit) {
        return jdbc.query("""
                SELECT measured_at, value_num, value_text FROM measurements
                WHERE signal_id = ? AND measured_at BETWEEN ? AND ?
                ORDER BY measured_at LIMIT ?
                """, (rs, i) -> new HistoryPoint(rs.getTimestamp(1).toInstant(),
                        rs.getObject(2, Double.class), rs.getString(3), null, null, null),
                signalId, Timestamp.from(from), Timestamp.from(to), limit);
    }

    public List<HistoryPoint> aggregated(UUID signalId, Instant from, Instant to, String interval, int limit) {
        return jdbc.query("""
                SELECT time_bucket(CAST(? AS interval), measured_at) AS b,
                       avg(value_num), min(value_num), max(value_num)
                FROM measurements
                WHERE signal_id = ? AND measured_at BETWEEN ? AND ?
                GROUP BY b ORDER BY b LIMIT ?
                """, (rs, i) -> new HistoryPoint(rs.getTimestamp(1).toInstant(), null, null,
                        rs.getDouble(2), rs.getDouble(3), rs.getDouble(4)),
                interval, signalId, Timestamp.from(from), Timestamp.from(to), limit);
    }

    /** Les N dernières valeurs numériques (d'un import si batchId est fourni), en ordre chronologique. */
    public List<HistoryPoint> lastValues(UUID signalId, int window, UUID batchId) {
        String filter = batchId == null ? "" : " AND batch_id = ?";
        Object[] args = batchId == null
                ? new Object[]{signalId, window}
                : new Object[]{signalId, batchId, window};
        return jdbc.query("SELECT measured_at, value_num FROM ("
                        + "SELECT measured_at, value_num FROM measurements "
                        + "WHERE signal_id = ? AND value_num IS NOT NULL" + filter
                        + " ORDER BY measured_at DESC LIMIT ?) recent ORDER BY measured_at",
                (rs, i) -> new HistoryPoint(rs.getTimestamp(1).toInstant(), rs.getDouble(2), null, null, null, null),
                args);
    }

    public int deleteChunk(UUID batchId) {
        return jdbc.update("""
                DELETE FROM measurements WHERE batch_id = ? AND id IN
                    (SELECT id FROM measurements WHERE batch_id = ? LIMIT 50000)
                """, batchId, batchId);
    }
}
