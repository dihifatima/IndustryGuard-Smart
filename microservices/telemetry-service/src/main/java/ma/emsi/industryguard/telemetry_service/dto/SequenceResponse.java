package ma.emsi.industryguard.telemetry_service.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record SequenceResponse(UUID sensorId, int window, int count, Instant from, Instant to, List<Value> values) {
    public record Value(Instant t, Double v) {}
}
