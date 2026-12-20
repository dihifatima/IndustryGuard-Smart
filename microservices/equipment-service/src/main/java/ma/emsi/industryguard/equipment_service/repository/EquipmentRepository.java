package ma.emsi.industryguard.equipment_service.repository;

import ma.emsi.industryguard.equipment_service.entity.Equipment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface EquipmentRepository
        extends JpaRepository<Equipment, UUID>, JpaSpecificationExecutor<Equipment> {

    boolean existsByCode(String code);

    boolean existsByCodeAndIdNot(String code, UUID id);

    boolean existsBySerialNumber(String serialNumber);

    boolean existsBySerialNumberAndIdNot(String serialNumber, UUID id);

    /**
     * Détail d'un équipement : on charge localisation, statut et capteurs en une requête.
     * Les caractéristiques restent LAZY (charger deux List en même temps provoque
     * MultipleBagFetchException) ; elles sont lues dans la transaction du service.
     */
    @EntityGraph(attributePaths = {"location", "machineStatus", "sensors"})
    @Query("select e from Equipment e where e.id = :id")
    Optional<Equipment> findDetailById(@Param("id") UUID id);
}
