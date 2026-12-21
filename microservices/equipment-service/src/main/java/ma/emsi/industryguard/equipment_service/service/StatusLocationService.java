package ma.emsi.industryguard.equipment_service.service;

import ma.emsi.industryguard.equipment_service.dto.LocationDTO;
import ma.emsi.industryguard.equipment_service.dto.MachineStatusDTO;

import java.util.UUID;

/** Contrat de gestion de l'état de fonctionnement et de la localisation d'un équipement. */
public interface StatusLocationService {

    MachineStatusDTO getStatus(UUID equipmentId);

    MachineStatusDTO updateStatus(UUID equipmentId, MachineStatusDTO dto);

    LocationDTO getLocation(UUID equipmentId);

    LocationDTO updateLocation(UUID equipmentId, LocationDTO dto);
}
