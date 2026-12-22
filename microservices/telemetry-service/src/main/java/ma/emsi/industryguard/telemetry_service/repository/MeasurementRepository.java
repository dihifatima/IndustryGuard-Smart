package ma.emsi.industryguard.telemetry_service.repository;

import ma.emsi.industryguard.telemetry_service.entity.Measurement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface MeasurementRepository extends JpaRepository<Measurement, Long>, JpaSpecificationExecutor<Measurement> {
    @Override
    @EntityGraph(attributePaths = "signal")
    Page<Measurement> findAll(Specification<Measurement> spec, Pageable pageable);

    @EntityGraph(attributePaths = "signal")
    Optional<Measurement> findWithSignalById(Long id);
}
