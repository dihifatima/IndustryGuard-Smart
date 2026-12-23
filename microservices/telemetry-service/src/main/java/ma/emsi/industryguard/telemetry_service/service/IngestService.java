package ma.emsi.industryguard.telemetry_service.service;

import ma.emsi.industryguard.telemetry_service.client.EquipmentClient;
import ma.emsi.industryguard.telemetry_service.client.SensorInfo;
import ma.emsi.industryguard.telemetry_service.dto.IngestRequest;
import ma.emsi.industryguard.telemetry_service.entity.Signal;
import ma.emsi.industryguard.telemetry_service.enumeration.ValueType;
import ma.emsi.industryguard.telemetry_service.exception.ApiException;
import ma.emsi.industryguard.telemetry_service.repository.TelemetryJdbcRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class IngestService {

    private final EquipmentClient equipmentClient;
    private final SignalService signalService;
    private final TelemetryJdbcRepository jdbc;

    public void ingest(List<IngestRequest> measures) {
        Map<UUID, Signal> signals = new HashMap<>();
        List<TelemetryJdbcRepository.Row> rows = new ArrayList<>();
        for (IngestRequest m : measures) {
            Signal signal = signals.computeIfAbsent(m.sensorId(), id -> {
                SensorInfo sensor = equipmentClient.sensor(id);
                if (!Boolean.TRUE.equals(sensor.active())) {
                    throw new ApiException(HttpStatus.CONFLICT, "Capteur inactif : " + sensor.code());
                }
                return signalService.resolve(sensor.equipmentId(), sensor, sensor.code(), ValueType.NUMERIC);
            });
            if (signal.getValueType() != ValueType.NUMERIC) {
                throw new ApiException(HttpStatus.UNPROCESSABLE_CONTENT, "Le signal de ce capteur est de type texte.");
            }
            if (!Double.isFinite(m.value())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Valeur non numérique.");
            }
            rows.add(new TelemetryJdbcRepository.Row(signal.getId(), m.timestamp(), m.value(), null, null));
        }
        jdbc.insertMeasurements(rows);
    }
}
