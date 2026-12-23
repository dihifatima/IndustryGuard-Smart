package ma.emsi.industryguard.anomaly_service.dto;

import ma.emsi.industryguard.anomaly_service.enumeration.QualificationStatus;
import ma.emsi.industryguard.anomaly_service.enumeration.Severity;

import java.time.Instant;
import java.util.UUID;

public record AnomalyResponse(
        UUID id,
        UUID equipmentId,
        String equipmentCode,
        String equipmentName,
        UUID sensorId,
        String sensorCode,
        Instant detectedAt,
        String anomalyType,
        Severity severity,
        Double cnnScore,
        Double tcnScore,
        Double combinedScore,
        String cnnPrediction,
        String tcnPrediction,
        Boolean modelAgreement,
        Integer windowSize,
        QualificationStatus qualification,
        String qualificationComment,
        String qualifiedBy,
        Instant qualifiedAt,
        String description,
        Instant createdAt,
        boolean anomaly
) {
}
