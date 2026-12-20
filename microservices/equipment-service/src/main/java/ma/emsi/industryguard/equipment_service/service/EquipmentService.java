package ma.emsi.industryguard.equipment_service.service;

import ma.emsi.industryguard.equipment_service.dto.EquipmentDTO;
import ma.emsi.industryguard.equipment_service.dto.EquipmentRequest;
import ma.emsi.industryguard.equipment_service.dto.EquipmentSummaryDTO;
import ma.emsi.industryguard.equipment_service.enumeration.MachineState;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

/** Contrat métier de gestion des équipements. */
public interface EquipmentService {

    /** Recherche paginée ; tous les filtres sont optionnels (null ou vide = ignoré). */
    Page<EquipmentSummaryDTO> search(String q, String type, MachineState state, String site, Pageable pageable);

    /** @throws ma.emsi.industryguard.equipment_service.exception.ResourceNotFoundException si l'id n'existe pas */
    EquipmentDTO getById(UUID id);

    /** @throws ma.emsi.industryguard.equipment_service.exception.DuplicateResourceException si code, numéro de série ou code de capteur déjà utilisé */
    EquipmentDTO create(EquipmentRequest request);

    /** Remplace code, name, type, serialNumber, location et characteristics (sensors et statut non touchés). */
    EquipmentDTO update(UUID id, EquipmentRequest request);

    void delete(UUID id);
}
