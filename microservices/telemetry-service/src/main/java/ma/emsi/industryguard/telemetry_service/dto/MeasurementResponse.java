package ma.emsi.industryguard.telemetry_service.dto;

import ma.emsi.industryguard.telemetry_service.entity.Measurement;

import java.time.Instant;
import java.util.UUID;

public record MeasurementResponse(Long id, UUID signalId, String signalName, Instant measuredAt,
                                  Double valueNum, String valueText, String unit, UUID batchId) {
    public static MeasurementResponse of(Measurement m) {
        return new MeasurementResponse(m.getId(), m.getSignal().getId(), m.getSignal().getName(),
                m.getMeasuredAt(), m.getValueNum(), m.getValueText(), m.getSignal().getUnit(), m.getBatchId());
    }
}
