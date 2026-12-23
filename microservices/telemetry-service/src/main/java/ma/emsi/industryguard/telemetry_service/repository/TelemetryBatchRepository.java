package ma.emsi.industryguard.telemetry_service.repository;

import ma.emsi.industryguard.telemetry_service.entity.TelemetryBatch;
import ma.emsi.industryguard.telemetry_service.enumeration.BatchStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public interface TelemetryBatchRepository extends JpaRepository<TelemetryBatch, UUID> {

    @Query("""
            select b from TelemetryBatch b
            where (:status is null or b.status = :status)
              and (:equipmentId is null or b.equipmentId = :equipmentId)
            """)
    Page<TelemetryBatch> search(BatchStatus status, UUID equipmentId, Pageable pageable);

    /** Passage atomique à DELETING, refusé tant que l'import est en cours. */
    @Modifying
    @Transactional
    @Query("update TelemetryBatch b set b.status = DELETING where b.id = :id and b.status <> IN_PROGRESS")
    int markDeleting(UUID id);

    /** Au démarrage : les imports interrompus par un arrêt ne reprendront pas. */
    @Modifying
    @Transactional
    @Query("update TelemetryBatch b set b.status = FAILED, b.errorMessage = 'Import interrompu par un redémarrage' where b.status = IN_PROGRESS")
    int failInterrupted();
}
