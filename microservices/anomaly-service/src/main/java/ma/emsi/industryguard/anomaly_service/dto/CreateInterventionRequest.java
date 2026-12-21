package ma.emsi.industryguard.anomaly_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ma.emsi.industryguard.anomaly_service.enumeration.InterventionPriority;

import java.time.Instant;
import java.util.UUID;

public record CreateInterventionRequest(
        UUID anomalyId,
        UUID alertId,
        @NotNull(message = "L'identifiant de l'équipement est requis")
        UUID equipmentId,
        String equipmentName,
        @NotBlank(message = "Le titre est requis")
        String title,
        String description,
        InterventionPriority priority,
        String assignedTechnicianId,
        String assignedTechnicianName,
        Instant scheduledAt
) {
}
