package ma.emsi.industryguard.equipment_service.dto;

import java.time.Instant;
import java.util.UUID;

public record SensorDTO(
        UUID id,
        String code,
        String sensorType,
        Double samplingRateHz,
        String unit,
        Boolean active,
        Instant lastCalibratedAt,
        UUID equipmentId) {
}
