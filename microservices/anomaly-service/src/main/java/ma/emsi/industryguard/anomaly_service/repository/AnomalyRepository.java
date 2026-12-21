package ma.emsi.industryguard.anomaly_service.repository;

import ma.emsi.industryguard.anomaly_service.entity.Anomaly;
import ma.emsi.industryguard.anomaly_service.enumeration.QualificationStatus;
import ma.emsi.industryguard.anomaly_service.enumeration.Severity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface AnomalyRepository extends JpaRepository<Anomaly, UUID>, JpaSpecificationExecutor<Anomaly> {

    long countBySeverity(Severity severity);

    long countByQualification(QualificationStatus qualification);

    long countByModelAgreementTrue();

    @Query("SELECT COALESCE(AVG(a.combinedScore), 0.0) FROM Anomaly a")
    Double findAverageCombinedScore();

    List<Anomaly> findTop5ByOrderByDetectedAtDesc();

    Page<Anomaly> findByEquipmentId(UUID equipmentId, Pageable pageable);
}
