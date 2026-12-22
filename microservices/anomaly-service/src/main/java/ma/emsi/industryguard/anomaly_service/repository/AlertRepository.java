package ma.emsi.industryguard.anomaly_service.repository;

import ma.emsi.industryguard.anomaly_service.entity.Alert;
import ma.emsi.industryguard.anomaly_service.enumeration.AlertStatus;
import ma.emsi.industryguard.anomaly_service.enumeration.Severity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface AlertRepository extends JpaRepository<Alert, UUID>, JpaSpecificationExecutor<Alert> {

    long countByStatus(AlertStatus status);

    long countBySeverity(Severity severity);
}
