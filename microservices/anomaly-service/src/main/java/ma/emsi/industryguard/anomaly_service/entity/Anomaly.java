package ma.emsi.industryguard.anomaly_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ma.emsi.industryguard.anomaly_service.enumeration.QualificationStatus;
import ma.emsi.industryguard.anomaly_service.enumeration.Severity;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "anomalies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Anomaly {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "equipment_id", nullable = false)
    private UUID equipmentId;

    @Column(name = "equipment_code", length = 100)
    private String equipmentCode;

    @Column(name = "equipment_name")
    private String equipmentName;

    @Column(name = "sensor_id", nullable = false)
    private UUID sensorId;

    @Column(name = "sensor_code", length = 100)
    private String sensorCode;

    @Column(name = "detected_at", nullable = false)
    private Instant detectedAt;

    @Column(name = "anomaly_type", nullable = false, length = 100)
    private String anomalyType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private Severity severity;

    @Column(name = "cnn_score", nullable = false)
    private Double cnnScore;

    @Column(name = "tcn_score", nullable = false)
    private Double tcnScore;

    @Column(name = "combined_score", nullable = false)
    private Double combinedScore;

    @Column(name = "cnn_prediction", nullable = false, length = 64)
    private String cnnPrediction;

    @Column(name = "tcn_prediction", nullable = false, length = 64)
    private String tcnPrediction;

    @Column(name = "model_agreement", nullable = false)
    @Builder.Default
    private Boolean modelAgreement = true;

    @Column(name = "is_anomaly", nullable = false)
    private boolean anomaly;

    @Column(name = "window_size")
    private Integer windowSize;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    @Builder.Default
    private QualificationStatus qualification = QualificationStatus.PENDING;

    @Column(name = "qualification_comment", length = 1000)
    private String qualificationComment;

    @Column(name = "qualified_by")
    private String qualifiedBy;

    @Column(name = "qualified_at")
    private Instant qualifiedAt;

    @Column(length = 1000)
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void prePersist() {
        Instant now = Instant.now();
        if (createdAt == null) createdAt = now;
        if (detectedAt == null) detectedAt = now;
        if (qualification == null) qualification = QualificationStatus.PENDING;
        if (modelAgreement == null) modelAgreement = true;
    }
}
