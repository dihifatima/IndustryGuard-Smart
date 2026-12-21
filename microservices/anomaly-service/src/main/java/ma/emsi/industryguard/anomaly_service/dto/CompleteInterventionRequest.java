package ma.emsi.industryguard.anomaly_service.dto;

import jakarta.validation.constraints.NotBlank;

public record CompleteInterventionRequest(
        @NotBlank(message = "Le compte rendu d'intervention est requis")
        String completionReport
) {
}
