package ma.emsi.industryguard.anomaly_service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import ma.emsi.industryguard.anomaly_service.dto.AlertActionRequest;
import ma.emsi.industryguard.anomaly_service.dto.AlertResponse;
import ma.emsi.industryguard.anomaly_service.enumeration.AlertAction;
import ma.emsi.industryguard.anomaly_service.enumeration.AlertStatus;
import ma.emsi.industryguard.anomaly_service.enumeration.Severity;
import ma.emsi.industryguard.anomaly_service.service.AlertService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
@Tag(name = "Alertes", description = "Consultation et traitement des alertes (acquitter, escalader, clôturer)")
public class AlertController {

    private final AlertService alertService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTENANCE_MANAGER', 'TECHNICIAN')")
    @Operation(summary = "Lister les alertes avec filtres et pagination")
    public Page<AlertResponse> search(
            @RequestParam(required = false) AlertStatus status,
            @RequestParam(required = false) Severity severity,
            @RequestParam(required = false) UUID equipmentId,
            @RequestParam(required = false) String q,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return alertService.search(status, severity, equipmentId, q, pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTENANCE_MANAGER', 'TECHNICIAN')")
    @Operation(summary = "Consulter une alerte et son rapport")
    public AlertResponse getById(@PathVariable UUID id) {
        return alertService.getById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTENANCE_MANAGER')")
    @Operation(summary = "Acquitter, escalader ou clôturer une alerte (action=ACKNOWLEDGE|ESCALATE|CLOSE)")
    public AlertResponse processAction(@PathVariable UUID id,
                                       @RequestParam(required = false) AlertAction action,
                                       @RequestBody(required = false) AlertActionRequest request,
                                       @AuthenticationPrincipal Jwt jwt) {
        String username = jwt.getClaimAsString("preferred_username");
        String actor = username != null ? username : jwt.getSubject();
        return alertService.processAction(id, action, request, actor);
    }
}
