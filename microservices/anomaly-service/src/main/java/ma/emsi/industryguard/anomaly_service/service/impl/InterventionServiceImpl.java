package ma.emsi.industryguard.anomaly_service.service.impl;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import ma.emsi.industryguard.anomaly_service.dto.AssignInterventionRequest;
import ma.emsi.industryguard.anomaly_service.dto.CompleteInterventionRequest;
import ma.emsi.industryguard.anomaly_service.dto.CreateInterventionRequest;
import ma.emsi.industryguard.anomaly_service.dto.InterventionResponse;
import ma.emsi.industryguard.anomaly_service.entity.Alert;
import ma.emsi.industryguard.anomaly_service.entity.Anomaly;
import ma.emsi.industryguard.anomaly_service.entity.Intervention;
import ma.emsi.industryguard.anomaly_service.enumeration.InterventionPriority;
import ma.emsi.industryguard.anomaly_service.enumeration.InterventionStatus;
import ma.emsi.industryguard.anomaly_service.exception.InvalidStateTransitionException;
import ma.emsi.industryguard.anomaly_service.exception.ResourceNotFoundException;
import ma.emsi.industryguard.anomaly_service.mapper.AnomalyMapper;
import ma.emsi.industryguard.anomaly_service.repository.AlertRepository;
import ma.emsi.industryguard.anomaly_service.repository.AnomalyRepository;
import ma.emsi.industryguard.anomaly_service.repository.InterventionRepository;
import ma.emsi.industryguard.anomaly_service.service.InterventionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class InterventionServiceImpl implements InterventionService {

    private final InterventionRepository interventionRepository;
    private final AnomalyRepository anomalyRepository;
    private final AlertRepository alertRepository;
    private final AnomalyMapper mapper;

    @Override
    public InterventionResponse create(CreateInterventionRequest request, String actor) {
        Anomaly anomaly = request.anomalyId() != null
                ? anomalyRepository.findById(request.anomalyId())
                .orElseThrow(() -> new ResourceNotFoundException("Anomalie introuvable : " + request.anomalyId()))
                : null;
        Alert alert = request.alertId() != null
                ? alertRepository.findById(request.alertId())
                .orElseThrow(() -> new ResourceNotFoundException("Alerte introuvable : " + request.alertId()))
                : null;

        boolean hasTechnician = request.assignedTechnicianId() != null && !request.assignedTechnicianId().isBlank();
        Intervention intervention = Intervention.builder()
                .anomaly(anomaly)
                .alert(alert)
                .equipmentId(request.equipmentId())
                .equipmentName(request.equipmentName())
                .title(request.title().trim())
                .description(request.description())
                .priority(request.priority() != null ? request.priority() : InterventionPriority.MEDIUM)
                .status(hasTechnician ? InterventionStatus.ASSIGNED : InterventionStatus.PLANNED)
                .assignedTechnicianId(hasTechnician ? request.assignedTechnicianId().trim() : null)
                .assignedTechnicianName(request.assignedTechnicianName())
                .scheduledAt(request.scheduledAt())
                .createdBy(actor)
                .build();

        return mapper.toResponse(interventionRepository.save(intervention));
    }

    @Override
    public InterventionResponse assign(UUID id, AssignInterventionRequest request) {
        Intervention intervention = findOrThrow(id);
        if (intervention.getStatus() == InterventionStatus.COMPLETED || intervention.getStatus() == InterventionStatus.CANCELLED) {
            throw new InvalidStateTransitionException("Impossible d'assigner une intervention terminée ou annulée");
        }
        intervention.setAssignedTechnicianId(request.assignedTechnicianId().trim());
        if (request.assignedTechnicianName() != null) {
            intervention.setAssignedTechnicianName(request.assignedTechnicianName().trim());
        }
        if (request.scheduledAt() != null) {
            intervention.setScheduledAt(request.scheduledAt());
        }
        if (request.priority() != null) {
            intervention.setPriority(request.priority());
        }
        if (request.title() != null && !request.title().isBlank()) {
            intervention.setTitle(request.title().trim());
        }
        if (request.description() != null) {
            intervention.setDescription(request.description());
        }
        if (intervention.getStatus() == InterventionStatus.PLANNED) {
            intervention.setStatus(InterventionStatus.ASSIGNED);
        }
        return mapper.toResponse(interventionRepository.save(intervention));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InterventionResponse> search(InterventionStatus status, InterventionPriority priority,
                                             UUID equipmentId, String q,
                                             String currentUserId, boolean restrictToAssigned,
                                             Pageable pageable) {
        Specification<Intervention> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (restrictToAssigned) {
                predicates.add(cb.equal(root.get("assignedTechnicianId"), currentUserId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (priority != null) {
                predicates.add(cb.equal(root.get("priority"), priority));
            }
            if (equipmentId != null) {
                predicates.add(cb.equal(root.get("equipmentId"), equipmentId));
            }
            if (q != null && !q.isBlank()) {
                String pattern = "%" + q.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("description"), "")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("equipmentName"), "")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("assignedTechnicianName"), "")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return interventionRepository.findAll(spec, pageable).map(mapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public InterventionResponse getById(UUID id, String currentUserId, boolean restrictToAssigned) {
        Intervention intervention = findOrThrow(id);
        enforceAssignedIfTechnician(intervention, currentUserId, restrictToAssigned);
        return mapper.toResponse(intervention);
    }

    @Override
    public InterventionResponse start(UUID id, String currentUserId, boolean restrictToAssigned) {
        Intervention intervention = findOrThrow(id);
        enforceAssignedIfTechnician(intervention, currentUserId, restrictToAssigned);
        if (intervention.getStatus() != InterventionStatus.PLANNED && intervention.getStatus() != InterventionStatus.ASSIGNED) {
            throw new InvalidStateTransitionException("L'intervention doit être PLANNED ou ASSIGNED pour être démarrée");
        }
        intervention.setStatus(InterventionStatus.IN_PROGRESS);
        intervention.setStartedAt(Instant.now());
        return mapper.toResponse(interventionRepository.save(intervention));
    }

    @Override
    public InterventionResponse complete(UUID id, CompleteInterventionRequest request,
                                         String currentUserId, boolean restrictToAssigned) {
        Intervention intervention = findOrThrow(id);
        enforceAssignedIfTechnician(intervention, currentUserId, restrictToAssigned);
        if (intervention.getStatus() != InterventionStatus.IN_PROGRESS && intervention.getStatus() != InterventionStatus.ASSIGNED) {
            throw new InvalidStateTransitionException("L'intervention doit être en cours ou assignée pour être terminée");
        }
        Instant now = Instant.now();
        if (intervention.getStartedAt() == null) {
            intervention.setStartedAt(now);
        }
        intervention.setStatus(InterventionStatus.COMPLETED);
        intervention.setCompletedAt(now);
        intervention.setCompletionReport(request.completionReport().trim());
        return mapper.toResponse(interventionRepository.save(intervention));
    }

    @Override
    public InterventionResponse cancel(UUID id) {
        Intervention intervention = findOrThrow(id);
        if (intervention.getStatus() == InterventionStatus.COMPLETED || intervention.getStatus() == InterventionStatus.CANCELLED) {
            throw new InvalidStateTransitionException("Impossible d'annuler une intervention déjà terminée ou annulée");
        }
        intervention.setStatus(InterventionStatus.CANCELLED);
        intervention.setCancelledAt(Instant.now());
        return mapper.toResponse(interventionRepository.save(intervention));
    }

    private Intervention findOrThrow(UUID id) {
        return interventionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Intervention introuvable : " + id));
    }

    private void enforceAssignedIfTechnician(Intervention intervention, String currentUserId, boolean restrictToAssigned) {
        if (restrictToAssigned && !currentUserId.equals(intervention.getAssignedTechnicianId())) {
            throw new AccessDeniedException("Vous ne pouvez accéder qu'aux interventions qui vous sont assignées");
        }
    }
}
