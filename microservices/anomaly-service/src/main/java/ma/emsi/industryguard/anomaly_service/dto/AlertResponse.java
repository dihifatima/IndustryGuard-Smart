package ma.emsi.industryguard.anomaly_service.dto;

import ma.emsi.industryguard.anomaly_service.enumeration.AlertStatus;
import ma.emsi.industryguard.anomaly_service.enumeration.Severity;

import java.time.Instant;
import java.util.UUID;

public record AlertResponse(
        UUID id,
        UUID anomalyId,
        UUID equipmentId,
        String equipmentName,
        String title,
        String message,
        Severity severity,
        AlertStatus status,
        String reportSummary,
        String acknowledgedBy,
        Instant acknowledgedAt,
        String escalatedBy,
        Instant escalatedAt,
        String closedBy,
        Instant closedAt,
        Instant createdAt,
        Instant updatedAt,
        String anomalyType,
        Double cnnScore,
        Double tcnScore,
        Double combinedScore
) {
}
