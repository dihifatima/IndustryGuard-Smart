package ma.emsi.industryguard.anomaly_service.dto;

public record AnomalyStatsResponse(
        long totalAnomalies,
        long criticalCount,
        long highCount,
        long mediumCount,
        long lowCount,
        long pendingCount,
        long confirmedCount,
        long falsePositiveCount,
        long underInvestigationCount,
        double modelAgreementRate,
        double averageCombinedScore,
        long openAlertsCount,
        long escalatedAlertsCount,
        long plannedInterventionsCount,
        long inProgressInterventionsCount
) {
}
