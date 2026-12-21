package ma.emsi.industryguard.equipment_service.service.impl;

import lombok.RequiredArgsConstructor;
import ma.emsi.industryguard.equipment_service.dto.EquipmentDTO;
import ma.emsi.industryguard.equipment_service.dto.EquipmentRequest;
import ma.emsi.industryguard.equipment_service.dto.EquipmentSummaryDTO;
import ma.emsi.industryguard.equipment_service.dto.SensorRequest;
import ma.emsi.industryguard.equipment_service.entity.Equipment;
import ma.emsi.industryguard.equipment_service.enumeration.MachineState;
import ma.emsi.industryguard.equipment_service.exception.DuplicateResourceException;
import ma.emsi.industryguard.equipment_service.exception.ResourceNotFoundException;
import ma.emsi.industryguard.equipment_service.mapper.EquipmentMapper;
import ma.emsi.industryguard.equipment_service.repository.EquipmentRepository;
import ma.emsi.industryguard.equipment_service.repository.EquipmentSpecifications;
import ma.emsi.industryguard.equipment_service.repository.SensorRepository;
import ma.emsi.industryguard.equipment_service.service.EquipmentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EquipmentServiceImpl implements EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final SensorRepository sensorRepository;
    private final EquipmentMapper mapper;

    @Override
    public Page<EquipmentSummaryDTO> search(String q, String type, MachineState state,
                                            String site, Pageable pageable) {
        return equipmentRepository
                .findAll(EquipmentSpecifications.search(q, type, state, site), pageable)
                .map(mapper::toSummary);
    }

    @Override
    public EquipmentDTO getById(UUID id) {
        return mapper.toDTO(findDetail(id));
    }

    @Override
    @Transactional
    public EquipmentDTO create(EquipmentRequest request) {
        String code = request.code().trim();
        if (equipmentRepository.existsByCode(code)) {
            throw DuplicateResourceException.of("Équipement", "code", code);
        }
        String serial = normalize(request.serialNumber());
        if (serial != null && equipmentRepository.existsBySerialNumber(serial)) {
            throw DuplicateResourceException.of("Équipement", "serialNumber", serial);
        }
        checkSensorCodes(request);

        Equipment saved = equipmentRepository.save(mapper.toEntity(request));
        return mapper.toDTO(saved);
    }

    @Override
    @Transactional
    public EquipmentDTO update(UUID id, EquipmentRequest request) {
        Equipment equipment = findDetail(id);

        String code = request.code().trim();
        if (equipmentRepository.existsByCodeAndIdNot(code, id)) {
            throw DuplicateResourceException.of("Équipement", "code", code);
        }
        String serial = normalize(request.serialNumber());
        if (serial != null && equipmentRepository.existsBySerialNumberAndIdNot(serial, id)) {
            throw DuplicateResourceException.of("Équipement", "serialNumber", serial);
        }

        mapper.updateEntity(equipment, request);
        return mapper.toDTO(equipmentRepository.saveAndFlush(equipment));
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        Equipment equipment = equipmentRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Équipement", id));
        equipmentRepository.delete(equipment);       // cascade : capteurs, caractéristiques, localisation, statut
    }

    // ------------------------------------------------------------------

    private Equipment findDetail(UUID id) {
        return equipmentRepository.findDetailById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Équipement", id));
    }

    /** Codes de capteurs uniques dans la requête et en base. */
    private void checkSensorCodes(EquipmentRequest request) {
        Set<String> seen = new HashSet<>();
        for (SensorRequest s : request.sensors()) {
            String sensorCode = s.code().trim();
            if (!seen.add(sensorCode) || sensorRepository.existsByCode(sensorCode)) {
                throw DuplicateResourceException.of("Capteur", "code", sensorCode);
            }
        }
    }

    private String normalize(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
