package ma.emsi.industryguard.equipment_service.mapper;

import ma.emsi.industryguard.equipment_service.dto.*;
import ma.emsi.industryguard.equipment_service.entity.*;
import ma.emsi.industryguard.equipment_service.enumeration.MachineState;
import org.springframework.stereotype.Component;

@Component
public class EquipmentMapper {

    // ===================== Equipment =====================

    /** Crée une entité complète. Sans statut fourni, la machine démarre à STOPPED. */
    public Equipment toEntity(EquipmentRequest r) {
        Equipment equipment = Equipment.builder()
                .code(r.code().trim())
                .name(r.name().trim())
                .type(blankToNull(r.type()))
                .serialNumber(blankToNull(r.serialNumber()))
                .location(toLocation(r.location()))
                .machineStatus(r.machineStatus() != null
                        ? toStatus(r.machineStatus())
                        : MachineStatus.builder().state(MachineState.STOPPED).build())
                .build();

        r.sensors().forEach(s -> equipment.addSensor(toSensor(s)));
        r.characteristics().forEach(c -> equipment.addCharacteristic(toCharacteristic(c)));
        return equipment;
    }

    /** Met à jour code/name/type/serialNumber/location/characteristics (sensors et statut non touchés). */
    public void updateEntity(Equipment equipment, EquipmentRequest r) {
        equipment.setCode(r.code().trim());
        equipment.setName(r.name().trim());
        equipment.setType(blankToNull(r.type()));
        equipment.setSerialNumber(blankToNull(r.serialNumber()));
        applyLocation(equipment, r.location());

        equipment.getCharacteristics().clear();           // orphanRemoval supprime les anciennes
        r.characteristics().forEach(c -> equipment.addCharacteristic(toCharacteristic(c)));
    }

    public EquipmentDTO toDTO(Equipment e) {
        return new EquipmentDTO(
                e.getId(),
                e.getCode(),
                e.getName(),
                e.getType(),
                e.getSerialNumber(),
                toLocationDTO(e.getLocation()),
                toStatusDTO(e.getMachineStatus()),
                e.getSensors().stream().map(this::toSensorDTO).toList(),
                e.getCharacteristics().stream().map(this::toCharacteristicDTO).toList());
    }

    public EquipmentSummaryDTO toSummary(Equipment e) {
        return new EquipmentSummaryDTO(
                e.getId(),
                e.getCode(),
                e.getName(),
                e.getType(),
                e.getLocation() != null ? e.getLocation().getSite() : null,
                e.getMachineStatus() != null ? e.getMachineStatus().getState() : null);
    }

    // ===================== Location =====================

    public Location toLocation(LocationDTO dto) {
        if (dto == null) {
            return null;
        }
        return Location.builder()
                .site(dto.site())
                .workshop(dto.workshop())
                .line(dto.line())
                .zone(dto.zone())
                .build();
    }

    public LocationDTO toLocationDTO(Location l) {
        return l == null ? null : new LocationDTO(l.getSite(), l.getWorkshop(), l.getLine(), l.getZone());
    }

    /** Remplace la localisation : null => supprimée, sinon créée ou modifiée en place. */
    public void applyLocation(Equipment equipment, LocationDTO dto) {
        if (dto == null) {
            equipment.setLocation(null);
            return;
        }
        if (equipment.getLocation() == null) {
            equipment.setLocation(toLocation(dto));
            return;
        }
        Location l = equipment.getLocation();
        l.setSite(dto.site());
        l.setWorkshop(dto.workshop());
        l.setLine(dto.line());
        l.setZone(dto.zone());
    }

    // ===================== MachineStatus =====================

    public MachineStatus toStatus(MachineStatusDTO dto) {
        return MachineStatus.builder()
                .state(dto.state())
                .reason(dto.reason())
                .build();
    }

    public MachineStatusDTO toStatusDTO(MachineStatus s) {
        return s == null ? null : new MachineStatusDTO(s.getState(), s.getReason(), s.getUpdatedAt());
    }

    public void applyStatus(Equipment equipment, MachineStatusDTO dto) {
        if (equipment.getMachineStatus() == null) {
            equipment.setMachineStatus(toStatus(dto));
            return;
        }
        equipment.getMachineStatus().setState(dto.state());
        equipment.getMachineStatus().setReason(dto.reason());
    }

    // ===================== Sensor =====================

    public Sensor toSensor(SensorRequest r) {
        return Sensor.builder()
                .code(r.code().trim())
                .sensorType(r.sensorType().trim())
                .samplingRateHz(r.samplingRateHz())
                .unit(blankToNull(r.unit()))
                .active(r.active() != null ? r.active() : Boolean.TRUE)
                .build();
    }

    public void updateSensor(Sensor sensor, SensorRequest r) {
        sensor.setCode(r.code().trim());
        sensor.setSensorType(r.sensorType().trim());
        sensor.setSamplingRateHz(r.samplingRateHz());
        sensor.setUnit(blankToNull(r.unit()));
        if (r.active() != null) {
            sensor.setActive(r.active());
        }
    }

    public SensorDTO toSensorDTO(Sensor s) {
        return new SensorDTO(
                s.getId(),
                s.getCode(),
                s.getSensorType(),
                s.getSamplingRateHz(),
                s.getUnit(),
                s.getActive(),
                s.getLastCalibratedAt(),
                s.getEquipment() != null ? s.getEquipment().getId() : null);
    }

    // ===================== Characteristic =====================

    public Characteristic toCharacteristic(CharacteristicDTO dto) {
        return Characteristic.builder()
                .name(dto.name().trim())
                .value(dto.value())
                .unit(blankToNull(dto.unit()))
                .build();
    }

    public CharacteristicDTO toCharacteristicDTO(Characteristic c) {
        return new CharacteristicDTO(c.getId(), c.getName(), c.getValue(), c.getUnit());
    }

    // ===================== utilitaire =====================

    private String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
