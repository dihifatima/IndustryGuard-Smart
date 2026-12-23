package ma.emsi.industryguard.telemetry_service.repository;

import ma.emsi.industryguard.telemetry_service.entity.Signal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SignalRepository extends JpaRepository<Signal, UUID> {
    Optional<Signal> findBySensorId(UUID sensorId);
    Optional<Signal> findByEquipmentIdAndName(UUID equipmentId, String name);
    List<Signal> findByEquipmentIdOrderByNameAsc(UUID equipmentId);
}
