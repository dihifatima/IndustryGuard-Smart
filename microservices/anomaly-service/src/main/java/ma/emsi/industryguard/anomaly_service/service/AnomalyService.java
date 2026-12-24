package ma.emsi.industryguard.anomaly_service.service;

import ma.emsi.industryguard.anomaly_service.dto.AnalyzeAnomalyRequest;
import ma.emsi.industryguard.anomaly_service.dto.AnomalyResponse;
import ma.emsi.industryguard.anomaly_service.dto.AnomalyStatsResponse;
import ma.emsi.industryguard.anomaly_service.dto.QualifyAnomalyRequest;
import ma.emsi.industryguard.anomaly_service.enumeration.QualificationStatus;
import ma.emsi.industryguard.anomaly_service.enumeration.Severity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface AnomalyService {

    AnomalyResponse analyze(AnalyzeAnomalyRequest request, String actor);

    Page<AnomalyResponse> search(Severity severity, QualificationStatus qualification,
                                 UUID equipmentId, UUID sensorId, String q, Boolean anomaly, Pageable pageable);

    AnomalyResponse getById(UUID id);

    AnomalyResponse qualify(UUID id, QualifyAnomalyRequest request, String actor);

    AnomalyStatsResponse getStats();
}
