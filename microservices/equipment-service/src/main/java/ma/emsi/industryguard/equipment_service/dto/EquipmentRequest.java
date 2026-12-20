package ma.emsi.industryguard.equipment_service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Création : tous les champs sont pris en compte (capteurs et caractéristiques inclus).
 * Modification (PUT) : code, name, type, serialNumber, location et characteristics sont remplacés ;
 * sensors et machineStatus sont ignorés (gérés par leurs propres endpoints).
 */
public record EquipmentRequest(
        @NotBlank @Size(max = 50) String code,
        @NotBlank @Size(max = 150) String name,
        @Size(max = 100) String type,
        @Size(max = 100) String serialNumber,
        @Valid LocationDTO location,
        @Valid MachineStatusDTO machineStatus,
        @Valid List<SensorRequest> sensors,
        @Valid List<CharacteristicDTO> characteristics) {

    public EquipmentRequest {
        sensors = sensors == null ? List.of() : sensors;
        characteristics = characteristics == null ? List.of() : characteristics;
    }
}
