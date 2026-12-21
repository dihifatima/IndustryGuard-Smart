package ma.emsi.industryguard.anomaly_service.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AnalyzeAnomalyRequest(
        @NotNull(message = "L'identifiant de l'équipement est requis")
        UUID equipmentId,
        String equipmentCode,
        String equipmentName,
        @NotNull(message = "L'identifiant du capteur est requis")
        UUID sensorId,
        String sensorCode,
        Integer windowSize,
        String anomalyType,
        String description
) {
}
