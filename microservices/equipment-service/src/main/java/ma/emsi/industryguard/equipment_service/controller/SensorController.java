package ma.emsi.industryguard.equipment_service.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.emsi.industryguard.equipment_service.dto.SensorDTO;
import ma.emsi.industryguard.equipment_service.dto.SensorRequest;
import ma.emsi.industryguard.equipment_service.service.SensorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/equipment/{equipmentId}/sensors")
@RequiredArgsConstructor
public class SensorController {

    private final SensorService sensorService;

    @GetMapping
    public List<SensorDTO> list(@PathVariable UUID equipmentId) {
        return sensorService.listByEquipment(equipmentId);
    }

    @GetMapping("/{sensorId}")
    public SensorDTO get(@PathVariable UUID equipmentId, @PathVariable UUID sensorId) {
        return sensorService.get(equipmentId, sensorId);
    }

    @PostMapping
    public ResponseEntity<SensorDTO> create(@PathVariable UUID equipmentId,
                                            @Valid @RequestBody SensorRequest request) {
        SensorDTO created = sensorService.create(equipmentId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{sensorId}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{sensorId}")
    public SensorDTO update(@PathVariable UUID equipmentId, @PathVariable UUID sensorId,
                            @Valid @RequestBody SensorRequest request) {
        return sensorService.update(equipmentId, sensorId, request);
    }

    @DeleteMapping("/{sensorId}")
    public ResponseEntity<Void> delete(@PathVariable UUID equipmentId, @PathVariable UUID sensorId) {
        sensorService.delete(equipmentId, sensorId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{sensorId}/activate")
    public SensorDTO activate(@PathVariable UUID equipmentId, @PathVariable UUID sensorId) {
        return sensorService.activate(equipmentId, sensorId);
    }

    @PostMapping("/{sensorId}/deactivate")
    public SensorDTO deactivate(@PathVariable UUID equipmentId, @PathVariable UUID sensorId) {
        return sensorService.deactivate(equipmentId, sensorId);
    }

    @PostMapping("/{sensorId}/calibrate")
    public SensorDTO calibrate(@PathVariable UUID equipmentId, @PathVariable UUID sensorId) {
        return sensorService.calibrate(equipmentId, sensorId);
    }
}
