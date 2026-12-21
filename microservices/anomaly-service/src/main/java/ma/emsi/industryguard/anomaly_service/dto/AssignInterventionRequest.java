package ma.emsi.industryguard.anomaly_service.dto;

import jakarta.validation.constraints.NotBlank;
import ma.emsi.industryguard.anomaly_service.enumeration.InterventionPriority;

import java.time.Instant;

public record AssignInterventionRequest(
        @NotBlank(message = "L'identifiant du technicien est requis")
        String assignedTechnicianId,
        String assignedTechnicianName,
        Instant scheduledAt,
        InterventionPriority priority,
        String title,
        String description
) {
}
