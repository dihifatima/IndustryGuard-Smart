package ma.emsi.industryguard.anomaly_service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.emsi.industryguard.anomaly_service.dto.AnalyzeAnomalyRequest;
import ma.emsi.industryguard.anomaly_service.dto.AnomalyResponse;
import ma.emsi.industryguard.anomaly_service.dto.AnomalyStatsResponse;
import ma.emsi.industryguard.anomaly_service.dto.QualifyAnomalyRequest;
import ma.emsi.industryguard.anomaly_service.enumeration.QualificationStatus;
import ma.emsi.industryguard.anomaly_service.enumeration.Severity;
import ma.emsi.industryguard.anomaly_service.service.AnomalyService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/anomalies")
@RequiredArgsConstructor
@Tag(name = "Anomalies", description = "Détection, consultation et qualification des anomalies (CNN 1D vs TCN)")
public class AnomalyController {

    private final AnomalyService anomalyService;

    @PostMapping("/analyze")
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTENANCE_MANAGER')")
    @Operation(summary = "Lancer une analyse d'anomalie sur un capteur")
    public ResponseEntity<AnomalyResponse> analyze(@Valid @RequestBody AnalyzeAnomalyRequest request,
                                                   @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED).body(anomalyService.analyze(request, actorOf(jwt)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTENANCE_MANAGER', 'TECHNICIAN')")
    @Operation(summary = "Lister les anomalies avec filtres et pagination")
    public Page<AnomalyResponse> search(
            @RequestParam(required = false) Severity severity,
            @RequestParam(required = false) QualificationStatus qualification,
            @RequestParam(required = false) UUID equipmentId,
            @RequestParam(required = false) UUID sensorId,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Boolean anomaly,
            @PageableDefault(size = 10, sort = "detectedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return anomalyService.search(severity, qualification, equipmentId, sensorId, q, anomaly, pageable);
    }

    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTENANCE_MANAGER', 'TECHNICIAN')")
    @Operation(summary = "Statistiques du tableau de bord des anomalies")
    public AnomalyStatsResponse stats() {
        return anomalyService.getStats();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTENANCE_MANAGER', 'TECHNICIAN')")
    @Operation(summary = "Détail d'une anomalie (comparaison CNN 1D vs TCN)")
    public AnomalyResponse getById(@PathVariable UUID id) {
        return anomalyService.getById(id);
    }

    @PatchMapping("/{id}/qualification")
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTENANCE_MANAGER')")
    @Operation(summary = "Qualifier une anomalie (confirmée, faux positif, en cours d'investigation)")
    public AnomalyResponse qualify(@PathVariable UUID id,
                                   @Valid @RequestBody QualifyAnomalyRequest request,
                                   @AuthenticationPrincipal Jwt jwt) {
        return anomalyService.qualify(id, request, actorOf(jwt));
    }

    private String actorOf(Jwt jwt) {
        String username = jwt.getClaimAsString("preferred_username");
        return username != null ? username : jwt.getSubject();
    }
}
