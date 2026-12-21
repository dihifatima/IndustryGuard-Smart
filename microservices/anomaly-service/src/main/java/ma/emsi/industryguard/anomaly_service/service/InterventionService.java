package ma.emsi.industryguard.anomaly_service.service;

import ma.emsi.industryguard.anomaly_service.dto.AssignInterventionRequest;
import ma.emsi.industryguard.anomaly_service.dto.CompleteInterventionRequest;
import ma.emsi.industryguard.anomaly_service.dto.CreateInterventionRequest;
import ma.emsi.industryguard.anomaly_service.dto.InterventionResponse;
import ma.emsi.industryguard.anomaly_service.enumeration.InterventionPriority;
import ma.emsi.industryguard.anomaly_service.enumeration.InterventionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface InterventionService {

    InterventionResponse create(CreateInterventionRequest request, String actor);

    InterventionResponse assign(UUID id, AssignInterventionRequest request);

    Page<InterventionResponse> search(InterventionStatus status, InterventionPriority priority,
                                      UUID equipmentId, String q,
                                      String currentUserId, boolean restrictToAssigned,
                                      Pageable pageable);

    InterventionResponse getById(UUID id, String currentUserId, boolean restrictToAssigned);

    InterventionResponse start(UUID id, String currentUserId, boolean restrictToAssigned);

    InterventionResponse complete(UUID id, CompleteInterventionRequest request, String currentUserId, boolean restrictToAssigned);

    InterventionResponse cancel(UUID id);
}
