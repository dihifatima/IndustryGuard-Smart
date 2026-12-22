package ma.emsi.industryguard.anomaly_service.service.impl;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.emsi.industryguard.anomaly_service.dto.AnalyzeAnomalyRequest;
import ma.emsi.industryguard.anomaly_service.dto.AnomalyResponse;
import ma.emsi.industryguard.anomaly_service.dto.AnomalyStatsResponse;
import ma.emsi.industryguard.anomaly_service.dto.QualifyAnomalyRequest;
import ma.emsi.industryguard.anomaly_service.entity.Alert;
import ma.emsi.industryguard.anomaly_service.entity.Anomaly;
import ma.emsi.industryguard.anomaly_service.enumeration.AlertStatus;
import ma.emsi.industryguard.anomaly_service.enumeration.InterventionStatus;
import ma.emsi.industryguard.anomaly_service.enumeration.QualificationStatus;
import ma.emsi.industryguard.anomaly_service.enumeration.Severity;
import ma.emsi.industryguard.anomaly_service.exception.ResourceNotFoundException;
import ma.emsi.industryguard.anomaly_service.mapper.AnomalyMapper;
import ma.emsi.industryguard.anomaly_service.repository.AlertRepository;
import ma.emsi.industryguard.anomaly_service.repository.AnomalyRepository;
import ma.emsi.industryguard.anomaly_service.repository.InterventionRepository;
import ma.emsi.industryguard.anomaly_service.service.AnomalyService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AnomalyServiceImpl implements AnomalyService {

    private final AnomalyRepository anomalyRepository;
    private final AlertRepository alertRepository;
    private final InterventionRepository interventionRepository;
    private final AnomalyMapper mapper;

    @Override
    public AnomalyResponse analyze(AnalyzeAnomalyRequest request, String actor) {
        int windowSize = request.windowSize() != null && request.windowSize() > 0 ? request.windowSize() : 64;

        // Calcul des scores CNN 1D et TCN (fallback déterministe tant que ai-inference / telemetry-service ne sont pas connectés)
        long seed = Math.abs(request.equipmentId().getMostSignificantBits() ^ request.sensorId().getLeastSignificantBits());
        double cnnScore = roundScore(0.45 + ((seed % 50) / 100.0));
        double tcnScore = roundScore(0.42 + (((seed / 7) % 53) / 100.0));
        double combinedScore = roundScore((cnnScore + tcnScore) / 2.0);

        String cnnPrediction = cnnScore >= 0.5 ? "ANOMALY" : "NORMAL";
        String tcnPrediction = tcnScore >= 0.5 ? "ANOMALY" : "NORMAL";
        boolean modelAgreement = cnnPrediction.equals(tcnPrediction);
        Severity severity = resolveSeverity(combinedScore);

        String anomalyType = (request.anomalyType() != null && !request.anomalyType().isBlank())
                ? request.anomalyType().trim()
                : inferAnomalyType(combinedScore);

        String description = (request.description() != null && !request.description().isBlank())
                ? request.description().trim()
                : String.format("Analyse CNN 1D (%.2f) vs TCN (%.2f) sur fenêtre de %d points", cnnScore, tcnScore, windowSize);

        Anomaly anomaly = Anomaly.builder()
                .equipmentId(request.equipmentId())
                .equipmentCode(request.equipmentCode())
                .equipmentName(request.equipmentName())
                .sensorId(request.sensorId())
                .sensorCode(request.sensorCode())
                .detectedAt(Instant.now())
                .anomalyType(anomalyType)
                .severity(severity)
                .cnnScore(cnnScore)
                .tcnScore(tcnScore)
                .combinedScore(combinedScore)
                .cnnPrediction(cnnPrediction)
                .tcnPrediction(tcnPrediction)
                .modelAgreement(modelAgreement)
                .windowSize(windowSize)
                .qualification(QualificationStatus.PENDING)
                .description(description)
                .build();

        Anomaly saved = anomalyRepository.save(anomaly);

        // Création automatique d'une alerte si la sévérité est HIGH ou CRITICAL
        if (severity == Severity.HIGH || severity == Severity.CRITICAL) {
            String equipLabel = request.equipmentName() != null ? request.equipmentName() : request.equipmentId().toString();
            Alert alert = Alert.builder()
                    .anomaly(saved)
                    .equipmentId(saved.getEquipmentId())
                    .equipmentName(saved.getEquipmentName())
                    .title("Alerte " + severity + " - " + anomalyType)
                    .message("Anomalie détectée sur " + equipLabel + " (score combiné: " + combinedScore + ")")
                    .severity(severity)
                    .status(AlertStatus.OPEN)
                    .reportSummary("Alerte générée automatiquement suite à l'analyse lancée par " + actor)
                    .build();
            alertRepository.save(alert);
        }

        log.info("Anomalie {} créée par {} (sévérité={}, score={})", saved.getId(), actor, severity, combinedScore);
        return mapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AnomalyResponse> search(Severity severity, QualificationStatus qualification,
                                        UUID equipmentId, UUID sensorId, String q, Pageable pageable) {
        Specification<Anomaly> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (severity != null) {
                predicates.add(cb.equal(root.get("severity"), severity));
            }
            if (qualification != null) {
                predicates.add(cb.equal(root.get("qualification"), qualification));
            }
            if (equipmentId != null) {
                predicates.add(cb.equal(root.get("equipmentId"), equipmentId));
            }
            if (sensorId != null) {
                predicates.add(cb.equal(root.get("sensorId"), sensorId));
            }
            if (q != null && !q.isBlank()) {
                String pattern = "%" + q.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("anomalyType")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("equipmentName"), "")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("equipmentCode"), "")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("sensorCode"), "")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("description"), "")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return anomalyRepository.findAll(spec, pageable).map(mapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public AnomalyResponse getById(UUID id) {
        Anomaly anomaly = anomalyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Anomalie introuvable : " + id));
        return mapper.toResponse(anomaly);
    }

    @Override
    public AnomalyResponse qualify(UUID id, QualifyAnomalyRequest request, String actor) {
        Anomaly anomaly = anomalyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Anomalie introuvable : " + id));
        anomaly.setQualification(request.qualification());
        anomaly.setQualificationComment(request.comment());
        anomaly.setQualifiedBy(actor);
        anomaly.setQualifiedAt(Instant.now());
        return mapper.toResponse(anomalyRepository.save(anomaly));
    }

    @Override
    @Transactional(readOnly = true)
    public AnomalyStatsResponse getStats() {
        long total = anomalyRepository.count();
        long agreed = anomalyRepository.countByModelAgreementTrue();
        double agreementRate = total > 0 ? roundScore((double) agreed / total) : 0.0;
        Double avgScore = anomalyRepository.findAverageCombinedScore();

        return new AnomalyStatsResponse(
                total,
                anomalyRepository.countBySeverity(Severity.CRITICAL),
                anomalyRepository.countBySeverity(Severity.HIGH),
                anomalyRepository.countBySeverity(Severity.MEDIUM),
                anomalyRepository.countBySeverity(Severity.LOW),
                anomalyRepository.countByQualification(QualificationStatus.PENDING),
                anomalyRepository.countByQualification(QualificationStatus.CONFIRMED),
                anomalyRepository.countByQualification(QualificationStatus.FALSE_POSITIVE),
                anomalyRepository.countByQualification(QualificationStatus.UNDER_INVESTIGATION),
                agreementRate,
                avgScore != null ? roundScore(avgScore) : 0.0,
                alertRepository.countByStatus(AlertStatus.OPEN),
                alertRepository.countByStatus(AlertStatus.ESCALATED),
                interventionRepository.countByStatus(InterventionStatus.PLANNED),
                interventionRepository.countByStatus(InterventionStatus.IN_PROGRESS)
        );
    }

    private Severity resolveSeverity(double score) {
        if (score >= 0.85) return Severity.CRITICAL;
        if (score >= 0.70) return Severity.HIGH;
        if (score >= 0.50) return Severity.MEDIUM;
        return Severity.LOW;
    }

    private String inferAnomalyType(double score) {
        if (score >= 0.85) return "VIBRATION_SPIKE";
        if (score >= 0.70) return "OVERHEATING";
        if (score >= 0.50) return "SIGNAL_DRIFT";
        return "MINOR_FLUCTUATION";
    }

    private double roundScore(double value) {
        return Math.round(value * 1000.0) / 1000.0;
    }
}
