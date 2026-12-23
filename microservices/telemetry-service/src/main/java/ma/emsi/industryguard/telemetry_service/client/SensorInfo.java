package ma.emsi.industryguard.telemetry_service.client;

import java.util.UUID;

public record SensorInfo(UUID id, String code, String unit, Boolean active, UUID equipmentId) {}
