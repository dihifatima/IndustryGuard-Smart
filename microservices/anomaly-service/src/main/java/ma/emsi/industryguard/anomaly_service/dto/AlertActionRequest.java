package ma.emsi.industryguard.anomaly_service.dto;

import ma.emsi.industryguard.anomaly_service.enumeration.AlertAction;

public record AlertActionRequest(
        AlertAction action,
        String reportSummary
) {
}
