package ma.emsi.industryguard.equipment_service.service;

import ma.emsi.industryguard.equipment_service.dto.SensorDTO;
import ma.emsi.industryguard.equipment_service.dto.SensorRequest;

import java.util.List;
import java.util.UUID;

/** Contrat métier de gestion des capteurs d'un équipement. */
public interface SensorService {

    List<SensorDTO> listByEquipment(UUID equipmentId);

    SensorDTO get(UUID equipmentId, UUID sensorId);

    SensorDTO create(UUID equipmentId, SensorRequest request);

    SensorDTO update(UUID equipmentId, UUID sensorId, SensorRequest request);

    void delete(UUID equipmentId, UUID sensorId);

    SensorDTO activate(UUID equipmentId, UUID sensorId);

    SensorDTO deactivate(UUID equipmentId, UUID sensorId);

    /** Met lastCalibratedAt à l'instant courant. */
    SensorDTO calibrate(UUID equipmentId, UUID sensorId);
}
