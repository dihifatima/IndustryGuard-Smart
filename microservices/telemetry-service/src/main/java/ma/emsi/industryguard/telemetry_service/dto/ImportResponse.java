package ma.emsi.industryguard.telemetry_service.dto;

import ma.emsi.industryguard.telemetry_service.enumeration.BatchStatus;

import java.util.UUID;

public record ImportResponse(UUID batchId, BatchStatus status) {}
