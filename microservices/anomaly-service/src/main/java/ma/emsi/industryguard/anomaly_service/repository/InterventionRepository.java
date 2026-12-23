package ma.emsi.industryguard.anomaly_service.repository;

import ma.emsi.industryguard.anomaly_service.entity.Intervention;
import ma.emsi.industryguard.anomaly_service.enumeration.InterventionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface InterventionRepository extends JpaRepository<Intervention, UUID>, JpaSpecificationExecutor<Intervention> {

    long countByStatus(InterventionStatus status);

    long countByAssignedTechnicianIdAndStatus(String technicianId, InterventionStatus status);
}
