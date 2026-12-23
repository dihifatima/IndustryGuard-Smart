package ma.emsi.industryguard.equipment_service.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.emsi.industryguard.equipment_service.dto.*;
import ma.emsi.industryguard.equipment_service.enumeration.MachineState;
import ma.emsi.industryguard.equipment_service.service.EquipmentService;
import ma.emsi.industryguard.equipment_service.service.StatusLocationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

/**
 * La sécurité (JWT + rôles Keycloak) est gérée par le gateway : pas de Spring Security ici.
 */
@RestController
@RequestMapping("/api/equipment")
@RequiredArgsConstructor
@Tag(name = "Equipment", description = "CRUD, recherche, statut et localisation")

public class EquipmentController {

    private final EquipmentService equipmentService;
    private final StatusLocationService statusLocationService;

    // GET /api/equipment?q=pompe&type=Pompe&state=RUNNING&site=Marrakech&page=0&size=20&sort=name,asc
    @GetMapping
    public Page<EquipmentSummaryDTO> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) MachineState state,
            @RequestParam(required = false) String site,
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return equipmentService.search(q, type, state, site, pageable);
    }

    @GetMapping("/{id}")
    public EquipmentDTO getById(@PathVariable UUID id) {
        return equipmentService.getById(id);
    }

    @PostMapping
    public ResponseEntity<EquipmentDTO> create(@Valid @RequestBody EquipmentRequest request) {
        EquipmentDTO created = equipmentService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public EquipmentDTO update(@PathVariable UUID id, @Valid @RequestBody EquipmentRequest request) {
        return equipmentService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        equipmentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ----- statut -----

    @GetMapping("/{id}/status")
    public MachineStatusDTO getStatus(@PathVariable UUID id) {
        return statusLocationService.getStatus(id);
    }

    @PutMapping("/{id}/status")
    public MachineStatusDTO updateStatus(@PathVariable UUID id, @Valid @RequestBody MachineStatusDTO dto) {
        return statusLocationService.updateStatus(id, dto);
    }

    // ----- localisation -----

    @GetMapping("/{id}/location")
    public LocationDTO getLocation(@PathVariable UUID id) {
        return statusLocationService.getLocation(id);
    }

    @PutMapping("/{id}/location")
    public LocationDTO updateLocation(@PathVariable UUID id, @Valid @RequestBody LocationDTO dto) {
        return statusLocationService.updateLocation(id, dto);
    }
}
