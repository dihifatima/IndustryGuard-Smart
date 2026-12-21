package ma.emsi.industryguard.equipment_service.repository;

import ma.emsi.industryguard.equipment_service.entity.Sensor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SensorRepository extends JpaRepository<Sensor, UUID> {

    boolean existsByCode(String code);

    boolean existsByCodeAndIdNot(String code, UUID id);

    List<Sensor> findByEquipmentIdOrderByCodeAsc(UUID equipmentId);

    Optional<Sensor> findByIdAndEquipmentId(UUID id, UUID equipmentId);
}
