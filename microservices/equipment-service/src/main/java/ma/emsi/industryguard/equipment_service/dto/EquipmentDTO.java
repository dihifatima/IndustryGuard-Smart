package ma.emsi.industryguard.equipment_service.dto;

import java.util.List;
import java.util.UUID;

public record EquipmentDTO(
        UUID id,
        String code,
        String name,
        String type,
        String serialNumber,
        LocationDTO location,
        MachineStatusDTO machineStatus,
        List<SensorDTO> sensors,
        List<CharacteristicDTO> characteristics) {
}
