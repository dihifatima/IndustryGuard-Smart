package ma.emsi.industryguard.anomaly_service.dto;

import jakarta.validation.constraints.NotNull;
import ma.emsi.industryguard.anomaly_service.enumeration.QualificationStatus;

public record QualifyAnomalyRequest(
        @NotNull(message = "Le statut de qualification est requis")
        QualificationStatus qualification,
        String comment
) {
}
