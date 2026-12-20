package ma.emsi.industryguard.equipment_service.dto;

import ma.emsi.industryguard.equipment_service.enumeration.MachineState;

import java.util.UUID;

/** Version légère pour les listes (tableau du frontend). */
public record EquipmentSummaryDTO(
        UUID id,
        String code,
        String name,
        String type,
        String site,
        MachineState state) {
}
