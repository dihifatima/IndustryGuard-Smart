package ma.emsi.industryguard.anomaly_service.service.impl;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import ma.emsi.industryguard.anomaly_service.dto.AlertActionRequest;
import ma.emsi.industryguard.anomaly_service.dto.AlertResponse;
import ma.emsi.industryguard.anomaly_service.entity.Alert;
import ma.emsi.industryguard.anomaly_service.enumeration.AlertAction;
import ma.emsi.industryguard.anomaly_service.enumeration.AlertStatus;
import ma.emsi.industryguard.anomaly_service.enumeration.Severity;
import ma.emsi.industryguard.anomaly_service.exception.InvalidStateTransitionException;
import ma.emsi.industryguard.anomaly_service.exception.ResourceNotFoundException;
import ma.emsi.industryguard.anomaly_service.mapper.AnomalyMapper;
import ma.emsi.industryguard.anomaly_service.repository.AlertRepository;
import ma.emsi.industryguard.anomaly_service.service.AlertService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AlertServiceImpl implements AlertService {

    private final AlertRepository alertRepository;
    private final AnomalyMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public Page<AlertResponse> search(AlertStatus status, Severity severity, UUID equipmentId, String q, Pageable pageable) {
        Specification<Alert> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (severity != null) {
                predicates.add(cb.equal(root.get("severity"), severity));
            }
            if (equipmentId != null) {
                predicates.add(cb.equal(root.get("equipmentId"), equipmentId));
            }
            if (q != null && !q.isBlank()) {
                String pattern = "%" + q.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("message"), "")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("equipmentName"), "")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return alertRepository.findAll(spec, pageable).map(mapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public AlertResponse getById(UUID id) {
        Alert alert = alertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alerte introuvable : " + id));
        return mapper.toResponse(alert);
    }

    @Override
    public AlertResponse processAction(UUID id, AlertAction action, AlertActionRequest request, String actor) {
        Alert alert = alertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alerte introuvable : " + id));

        AlertAction resolvedAction = action != null ? action : (request != null ? request.action() : null);
        if (resolvedAction == null) {
            throw new InvalidStateTransitionException("L'action sur l'alerte est requise (ACKNOWLEDGE, ESCALATE ou CLOSE)");
        }
        if (alert.getStatus() == AlertStatus.CLOSED) {
            throw new InvalidStateTransitionException("Une alerte clôturée ne peut plus être modifiée");
        }

        Instant now = Instant.now();
        switch (resolvedAction) {
            case ACKNOWLEDGE -> {
                alert.setStatus(AlertStatus.ACKNOWLEDGED);
                alert.setAcknowledgedBy(actor);
                alert.setAcknowledgedAt(now);
            }
            case ESCALATE -> {
                alert.setStatus(AlertStatus.ESCALATED);
                alert.setEscalatedBy(actor);
                alert.setEscalatedAt(now);
            }
            case CLOSE -> {
                alert.setStatus(AlertStatus.CLOSED);
                alert.setClosedBy(actor);
                alert.setClosedAt(now);
            }
        }

        if (request != null && request.reportSummary() != null && !request.reportSummary().isBlank()) {
            alert.setReportSummary(request.reportSummary().trim());
        }

        return mapper.toResponse(alertRepository.save(alert));
    }
}
