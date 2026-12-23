package ma.emsi.industryguard.telemetry_service.controller;

import ma.emsi.industryguard.telemetry_service.entity.TelemetryBatch;
import ma.emsi.industryguard.telemetry_service.enumeration.BatchStatus;
import ma.emsi.industryguard.telemetry_service.service.BatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/telemetry/batches")
@RequiredArgsConstructor
public class BatchController {

    private final BatchService batchService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER')")
    public Page<TelemetryBatch> list(@RequestParam(required = false) BatchStatus status,
                                     @RequestParam(required = false) UUID equipmentId,
                                     @RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "20") int size) {
        return batchService.search(status, equipmentId, page, size);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER')")
    public TelemetryBatch get(@PathVariable UUID id) {
        return batchService.get(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable UUID id) {
        batchService.delete(id);
    }
}
