package ma.emsi.industryguard.equipment_service.service.impl;

import lombok.RequiredArgsConstructor;
import ma.emsi.industryguard.equipment_service.dto.LocationDTO;
import ma.emsi.industryguard.equipment_service.dto.MachineStatusDTO;
import ma.emsi.industryguard.equipment_service.entity.Equipment;
import ma.emsi.industryguard.equipment_service.exception.ResourceNotFoundException;
import ma.emsi.industryguard.equipment_service.mapper.EquipmentMapper;
import ma.emsi.industryguard.equipment_service.repository.EquipmentRepository;
import ma.emsi.industryguard.equipment_service.service.StatusLocationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatusLocationServiceImpl implements StatusLocationService {

    private final EquipmentRepository equipmentRepository;
    private final EquipmentMapper mapper;

    @Override
    public MachineStatusDTO getStatus(UUID equipmentId) {
        return mapper.toStatusDTO(find(equipmentId).getMachineStatus());
    }

    @Override
    @Transactional
    public MachineStatusDTO updateStatus(UUID equipmentId, MachineStatusDTO dto) {
        Equipment equipment = find(equipmentId);
        mapper.applyStatus(equipment, dto);
        // flush : déclenche @PreUpdate/@PrePersist pour que updatedAt soit à jour dans la réponse
        equipmentRepository.saveAndFlush(equipment);
        return mapper.toStatusDTO(equipment.getMachineStatus());
    }

    @Override
    public LocationDTO getLocation(UUID equipmentId) {
        return mapper.toLocationDTO(find(equipmentId).getLocation());
    }

    @Override
    @Transactional
    public LocationDTO updateLocation(UUID equipmentId, LocationDTO dto) {
        Equipment equipment = find(equipmentId);
        mapper.applyLocation(equipment, dto);
        equipmentRepository.saveAndFlush(equipment);
        return mapper.toLocationDTO(equipment.getLocation());
    }

    private Equipment find(UUID id) {
        return equipmentRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Équipement", id));
    }
}
