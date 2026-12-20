package ma.emsi.industryguard.equipment_service.service.impl;

import lombok.RequiredArgsConstructor;
import ma.emsi.industryguard.equipment_service.dto.SensorDTO;
import ma.emsi.industryguard.equipment_service.dto.SensorRequest;
import ma.emsi.industryguard.equipment_service.entity.Equipment;
import ma.emsi.industryguard.equipment_service.entity.Sensor;
import ma.emsi.industryguard.equipment_service.exception.DuplicateResourceException;
import ma.emsi.industryguard.equipment_service.exception.ResourceNotFoundException;
import ma.emsi.industryguard.equipment_service.mapper.EquipmentMapper;
import ma.emsi.industryguard.equipment_service.repository.EquipmentRepository;
import ma.emsi.industryguard.equipment_service.repository.SensorRepository;
import ma.emsi.industryguard.equipment_service.service.SensorService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SensorServiceImpl implements SensorService {

    private final SensorRepository sensorRepository;
    private final EquipmentRepository equipmentRepository;
    private final EquipmentMapper mapper;

    @Override
    public List<SensorDTO> listByEquipment(UUID equipmentId) {
        if (!equipmentRepository.existsById(equipmentId)) {
            throw ResourceNotFoundException.of("Équipement", equipmentId);
        }
        return sensorRepository.findByEquipmentIdOrderByCodeAsc(equipmentId).stream()
                .map(mapper::toSensorDTO)
                .toList();
    }

    @Override
    public SensorDTO get(UUID equipmentId, UUID sensorId) {
        return mapper.toSensorDTO(findSensor(equipmentId, sensorId));
    }

    @Override
    @Transactional
    public SensorDTO create(UUID equipmentId, SensorRequest request) {
        Equipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> ResourceNotFoundException.of("Équipement", equipmentId));

        String code = request.code().trim();
        if (sensorRepository.existsByCode(code)) {
            throw DuplicateResourceException.of("Capteur", "code", code);
        }

        Sensor sensor = mapper.toSensor(request);
        sensor.setEquipment(equipment);
        return mapper.toSensorDTO(sensorRepository.save(sensor));
    }

    @Override
    @Transactional
    public SensorDTO update(UUID equipmentId, UUID sensorId, SensorRequest request) {
        Sensor sensor = findSensor(equipmentId, sensorId);

        String code = request.code().trim();
        if (sensorRepository.existsByCodeAndIdNot(code, sensorId)) {
            throw DuplicateResourceException.of("Capteur", "code", code);
        }

        mapper.updateSensor(sensor, request);
        return mapper.toSensorDTO(sensor);
    }

    @Override
    @Transactional
    public void delete(UUID equipmentId, UUID sensorId) {
        sensorRepository.delete(findSensor(equipmentId, sensorId));
    }

    @Override
    @Transactional
    public SensorDTO activate(UUID equipmentId, UUID sensorId) {
        Sensor sensor = findSensor(equipmentId, sensorId);
        sensor.activate();
        return mapper.toSensorDTO(sensor);
    }

    @Override
    @Transactional
    public SensorDTO deactivate(UUID equipmentId, UUID sensorId) {
        Sensor sensor = findSensor(equipmentId, sensorId);
        sensor.deactivate();
        return mapper.toSensorDTO(sensor);
    }

    @Override
    @Transactional
    public SensorDTO calibrate(UUID equipmentId, UUID sensorId) {
        Sensor sensor = findSensor(equipmentId, sensorId);
        sensor.calibrate();
        return mapper.toSensorDTO(sensor);
    }

    private Sensor findSensor(UUID equipmentId, UUID sensorId) {
        return sensorRepository.findByIdAndEquipmentId(sensorId, equipmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Capteur " + sensorId + " introuvable pour l'équipement " + equipmentId));
    }
}
