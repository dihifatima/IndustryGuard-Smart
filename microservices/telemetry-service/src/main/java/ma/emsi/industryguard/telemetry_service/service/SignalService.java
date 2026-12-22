package ma.emsi.industryguard.telemetry_service.service;

import ma.emsi.industryguard.telemetry_service.client.SensorInfo;
import ma.emsi.industryguard.telemetry_service.entity.Signal;
import ma.emsi.industryguard.telemetry_service.enumeration.ValueType;
import ma.emsi.industryguard.telemetry_service.repository.SignalRepository;
import ma.emsi.industryguard.telemetry_service.repository.TelemetryJdbcRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SignalService {

    private final SignalRepository signals;
    private final TelemetryJdbcRepository jdbc;

    /** Retrouve le signal (par capteur, puis par nom) ou le crée ; supporte les appels concurrents. */
    public Signal resolve(UUID equipmentId, SensorInfo sensor, String name, ValueType type) {
        UUID sensorId = sensor == null ? null : sensor.id();
        Optional<Signal> bySensor = sensorId == null ? Optional.empty() : signals.findBySensorId(sensorId);
        if (bySensor.isPresent()) {
            return bySensor.get();
        }
        Optional<Signal> byName = signals.findByEquipmentIdAndName(equipmentId, name);
        if (byName.isPresent()) {
            if (sensorId != null && byName.get().getSensorId() == null) {
                jdbc.linkSensor(byName.get().getId(), sensorId, sensor.unit());
                return signals.findById(byName.get().getId()).orElseThrow();
            }
            return byName.get();
        }
        jdbc.insertSignalIfAbsent(equipmentId, sensorId, name, type, sensor == null ? null : sensor.unit());
        return signals.findByEquipmentIdAndName(equipmentId, name).orElseThrow();
    }
}
