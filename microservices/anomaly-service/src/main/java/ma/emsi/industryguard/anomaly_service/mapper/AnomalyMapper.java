package ma.emsi.industryguard.anomaly_service.mapper;

import ma.emsi.industryguard.anomaly_service.dto.AlertResponse;
import ma.emsi.industryguard.anomaly_service.dto.AnomalyResponse;
import ma.emsi.industryguard.anomaly_service.dto.InterventionResponse;
import ma.emsi.industryguard.anomaly_service.entity.Alert;
import ma.emsi.industryguard.anomaly_service.entity.Anomaly;
import ma.emsi.industryguard.anomaly_service.entity.Intervention;
import org.springframework.stereotype.Component;

@Component
public class AnomalyMapper {

    public AnomalyResponse toResponse(Anomaly a) {
        return new AnomalyResponse(
                a.getId(),
                a.getEquipmentId(),
                a.getEquipmentCode(),
                a.getEquipmentName(),
                a.getSensorId(),
                a.getSensorCode(),
                a.getDetectedAt(),
                a.getAnomalyType(),
                a.getSeverity(),
                a.getCnnScore(),
                a.getTcnScore(),
                a.getCombinedScore(),
                a.getCnnPrediction(),
                a.getTcnPrediction(),
                a.getModelAgreement(),
                a.getWindowSize(),
                a.getQualification(),
                a.getQualificationComment(),
                a.getQualifiedBy(),
                a.getQualifiedAt(),
                a.getDescription(),
                a.getCreatedAt(),
                a.isAnomaly()
        );
    }

    public AlertResponse toResponse(Alert alert) {
        Anomaly anomaly = alert.getAnomaly();
        return new AlertResponse(
                alert.getId(),
                anomaly != null ? anomaly.getId() : null,
                alert.getEquipmentId(),
                alert.getEquipmentName(),
                alert.getTitle(),
                alert.getMessage(),
                alert.getSeverity(),
                alert.getStatus(),
                alert.getReportSummary(),
                alert.getAcknowledgedBy(),
                alert.getAcknowledgedAt(),
                alert.getEscalatedBy(),
                alert.getEscalatedAt(),
                alert.getClosedBy(),
                alert.getClosedAt(),
                alert.getCreatedAt(),
                alert.getUpdatedAt(),
                anomaly != null ? anomaly.getAnomalyType() : null,
                anomaly != null ? anomaly.getCnnScore() : null,
                anomaly != null ? anomaly.getTcnScore() : null,
                anomaly != null ? anomaly.getCombinedScore() : null
        );
    }

    public InterventionResponse toResponse(Intervention i) {
        return new InterventionResponse(
                i.getId(),
                i.getAnomaly() != null ? i.getAnomaly().getId() : null,
                i.getAlert() != null ? i.getAlert().getId() : null,
                i.getEquipmentId(),
                i.getEquipmentName(),
                i.getTitle(),
                i.getDescription(),
                i.getPriority(),
                i.getStatus(),
                i.getAssignedTechnicianId(),
                i.getAssignedTechnicianName(),
                i.getScheduledAt(),
                i.getStartedAt(),
                i.getCompletedAt(),
                i.getCancelledAt(),
                i.getCompletionReport(),
                i.getCreatedBy(),
                i.getCreatedAt(),
                i.getUpdatedAt()
        );
    }
}
