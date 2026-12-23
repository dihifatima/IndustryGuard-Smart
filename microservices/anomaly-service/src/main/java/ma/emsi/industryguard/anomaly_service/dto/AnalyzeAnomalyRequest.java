package ma.emsi.industryguard.anomaly_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.UUID;

public record AnalyzeAnomalyRequest(
        @NotNull(message = "L'identifiant de l'équipement est requis")
        UUID equipmentId,
        String equipmentCode,
        String equipmentName,
        @NotNull(message = "L'identifiant du capteur est requis")
        UUID sensorId,
        String sensorCode,
        String description,
        @Pattern(regexp = "forda|cwru_p1|cwru_p2", message = "dataset : forda, cwru_p1 ou cwru_p2")
        String dataset,
        @Pattern(regexp = "cnn1d|tcn", message = "model : cnn1d ou tcn")
        String model,
        UUID batchId
) {
}
