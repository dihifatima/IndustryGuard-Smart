package ma.emsi.industryguard.anomaly_service.dto;

import ma.emsi.industryguard.anomaly_service.enumeration.InterventionPriority;
import ma.emsi.industryguard.anomaly_service.enumeration.InterventionStatus;

import java.time.Instant;
import java.util.UUID;

public record InterventionResponse(
        UUID id,
        UUID anomalyId,
        UUID alertId,
        UUID equipmentId,
        String equipmentName,
        String title,
        String description,
        InterventionPriority priority,
        InterventionStatus status,
        String assignedTechnicianId,
        String assignedTechnicianName,
        Instant scheduledAt,
        Instant startedAt,
        Instant completedAt,
        Instant cancelledAt,
        String completionReport,
        String createdBy,
        Instant createdAt,
        Instant updatedAt
) {
}
