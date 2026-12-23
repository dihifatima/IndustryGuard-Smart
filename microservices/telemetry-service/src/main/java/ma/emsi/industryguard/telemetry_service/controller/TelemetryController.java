package ma.emsi.industryguard.telemetry_service.controller;

import ma.emsi.industryguard.telemetry_service.dto.HistoryPoint;
import ma.emsi.industryguard.telemetry_service.dto.ImportResponse;
import ma.emsi.industryguard.telemetry_service.dto.IngestRequest;
import ma.emsi.industryguard.telemetry_service.dto.MeasurementResponse;
import ma.emsi.industryguard.telemetry_service.dto.SequenceResponse;
import ma.emsi.industryguard.telemetry_service.entity.Signal;
import ma.emsi.industryguard.telemetry_service.service.ImportService;
import ma.emsi.industryguard.telemetry_service.service.IngestService;
import ma.emsi.industryguard.telemetry_service.service.QueryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/telemetry")
@RequiredArgsConstructor
public class TelemetryController {

    private static final String READERS = "hasAnyRole('ADMIN','MAINTENANCE_MANAGER','TECHNICIAN')";

    private final ImportService importService;
    private final IngestService ingestService;
    private final QueryService queryService;

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.ACCEPTED)
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER')")
    public ImportResponse importCsv(@RequestParam MultipartFile file, @RequestParam UUID equipmentId,
                                    @AuthenticationPrincipal Jwt jwt) {
        return importService.start(file, equipmentId, jwt);
    }

    @PostMapping("/ingest")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @PreAuthorize("hasRole('DATA_INGESTOR')")
    public void ingest(@RequestBody @NotEmpty @Size(max = 1000) List<@Valid IngestRequest> measures) {
        ingestService.ingest(measures);
    }

    @GetMapping
    @PreAuthorize(READERS)
    public Page<MeasurementResponse> list(
            @RequestParam(required = false) UUID equipmentId, @RequestParam(required = false) UUID signalId,
            @RequestParam(required = false) UUID sensorId, @RequestParam(required = false) UUID batchId,
            @RequestParam(required = false) Instant from, @RequestParam(required = false) Instant to,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "50") int size) {
        return queryService.search(equipmentId, signalId, sensorId, batchId, from, to, page, size);
    }

    @GetMapping("/{id}")
    @PreAuthorize(READERS)
    public MeasurementResponse one(@PathVariable Long id) {
        return queryService.one(id);
    }

    @GetMapping("/signals")
    @PreAuthorize(READERS)
    public List<Signal> signals(@RequestParam(required = false) UUID equipmentId) {
        return queryService.signals(equipmentId);
    }

    @GetMapping("/signals/{id}")
    @PreAuthorize(READERS)
    public Signal signal(@PathVariable UUID id) {
        return queryService.signal(id);
    }

    @GetMapping("/history")
    @PreAuthorize(READERS)
    public List<HistoryPoint> history(
            @RequestParam(required = false) UUID signalId, @RequestParam(required = false) UUID sensorId,
            @RequestParam Instant from, @RequestParam Instant to,
            @RequestParam(required = false) String bucket) {
        return queryService.history(signalId, sensorId, from, to, bucket);
    }

    @GetMapping("/sequence")
    @PreAuthorize("hasAnyRole('ANOMALY_SERVICE','ADMIN','MAINTENANCE_MANAGER')")
    public SequenceResponse sequence(@RequestParam UUID sensorId, @RequestParam(defaultValue = "500") int window,
                                     @RequestParam(required = false) UUID batchId) {
        return queryService.sequence(sensorId, window, batchId);
    }
}
