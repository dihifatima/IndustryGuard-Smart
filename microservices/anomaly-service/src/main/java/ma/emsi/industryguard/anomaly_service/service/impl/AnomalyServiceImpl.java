package ma.emsi.industryguard.anomaly_service.service.impl;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.emsi.industryguard.anomaly_service.client.AiFeign;
import ma.emsi.industryguard.anomaly_service.client.TelemetryFeign;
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
import org.springframework.beans.factory.annotation.Value;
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
    private final TelemetryFeign telemetry;
    private final AiFeign ai;

    @Value("${app.forda-normal-class}")
    private int fordaNormalClass;

    @Override
    public AnomalyResponse analyze(AnalyzeAnomalyRequest request, String actor) {
        String dataset = request.dataset() != null ? request.dataset() : "forda";
        String model = request.model() != null ? request.model() : "tcn";
        boolean forda = dataset.equals("forda");
        int windowSize = forda ? 500 : 1024;
        int normalClass = forda ? fordaNormalClass : 0;

        // 1. Lire le signal importé (telemetry-service)
        List<Double> values = telemetry.sequence(request.sensorId(), windowSize, request.batchId())
                .values().stream().map(TelemetryFeign.Value::v).toList();
        if (values.size() < windowSize) {
            throw new IllegalArgumentException(
                    "Il faut au moins " + windowSize + " mesures (reçu : " + values.size() + ").");
        }

        // 2. Interroger les deux modèles (ai-inference-service)
        AiFeign.Response cnn = ai.predict(new AiFeign.Request(dataset, "cnn1d", values));
        AiFeign.Response tcn = ai.predict(new AiFeign.Request(dataset, "tcn", values));

        // 3. Le modèle choisi donne le verdict ; score = probabilité d'anomalie
        double cnnScore = roundScore(1 - cnn.probabilities().get(normalClass));
        double tcnScore = roundScore(1 - tcn.probabilities().get(normalClass));
        boolean useCnn = model.equals("cnn1d");
        AiFeign.Response chosen = useCnn ? cnn : tcn;
        double score = useCnn ? cnnScore : tcnScore;
        boolean isAnomaly = chosen.classe() != normalClass;

        Severity severity = isAnomaly ? resolveSeverity(score) : Severity.LOW;
        String anomalyType = isAnomaly ? chosen.label() : "NORMAL";

        String description = (request.description() != null && !request.description().isBlank())
                ? request.description().trim()
                : String.format("Modèle choisi : %s (%s). CNN 1D %.3f, TCN %.3f, fenêtre de %d points",
                        model, dataset, cnnScore, tcnScore, windowSize);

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
                .combinedScore(score)
                .cnnPrediction(cnn.label())
                .tcnPrediction(tcn.label())
                .modelAgreement(cnn.classe() == tcn.classe())
                .anomaly(isAnomaly)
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
                    .message("Anomalie détectée sur " + equipLabel + " (score : " + score + ")")
                    .severity(severity)
                    .status(AlertStatus.OPEN)
                    .reportSummary("Alerte générée automatiquement suite à l'analyse lancée par " + actor)
                    .build();
            alertRepository.save(alert);
        }

        log.info("Analyse {} créée par {} (anomalie={}, score={})", saved.getId(), actor, isAnomaly, score);
        return mapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AnomalyResponse> search(Severity severity, QualificationStatus qualification,
                                        UUID equipmentId, UUID sensorId, String q, Boolean anomaly, Pageable pageable) {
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
            if (anomaly != null) {
                predicates.add(cb.equal(root.get("anomaly"), anomaly));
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

    private double roundScore(double value) {
        return Math.round(value * 1000.0) / 1000.0;
    }
}
