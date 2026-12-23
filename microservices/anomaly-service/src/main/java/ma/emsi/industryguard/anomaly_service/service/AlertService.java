package ma.emsi.industryguard.anomaly_service.service;

import ma.emsi.industryguard.anomaly_service.dto.AlertActionRequest;
import ma.emsi.industryguard.anomaly_service.dto.AlertResponse;
import ma.emsi.industryguard.anomaly_service.enumeration.AlertAction;
import ma.emsi.industryguard.anomaly_service.enumeration.AlertStatus;
import ma.emsi.industryguard.anomaly_service.enumeration.Severity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface AlertService {

    Page<AlertResponse> search(AlertStatus status, Severity severity, UUID equipmentId, String q, Pageable pageable);

    AlertResponse getById(UUID id);

    AlertResponse processAction(UUID id, AlertAction action, AlertActionRequest request, String actor);
}
