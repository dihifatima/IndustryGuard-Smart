package ma.emsi.industryguard.anomaly_service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.emsi.industryguard.anomaly_service.dto.AssignInterventionRequest;
import ma.emsi.industryguard.anomaly_service.dto.CompleteInterventionRequest;
import ma.emsi.industryguard.anomaly_service.dto.CreateInterventionRequest;
import ma.emsi.industryguard.anomaly_service.dto.InterventionResponse;
import ma.emsi.industryguard.anomaly_service.enumeration.InterventionPriority;
import ma.emsi.industryguard.anomaly_service.enumeration.InterventionStatus;
import ma.emsi.industryguard.anomaly_service.service.InterventionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/interventions")
@RequiredArgsConstructor
@Tag(name = "Interventions", description = "Planification, assignation et exécution des interventions de maintenance")
public class InterventionController {

    private final InterventionService interventionService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTENANCE_MANAGER')")
    @Operation(summary = "Créer et planifier une intervention")
    public ResponseEntity<InterventionResponse> create(@Valid @RequestBody CreateInterventionRequest request,
                                                       @AuthenticationPrincipal Jwt jwt) {
        String username = jwt.getClaimAsString("preferred_username");
        String actor = username != null ? username : jwt.getSubject();
        return ResponseEntity.status(HttpStatus.CREATED).body(interventionService.create(request, actor));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTENANCE_MANAGER')")
    @Operation(summary = "Assigner un technicien et mettre à jour la planification")
    public InterventionResponse assign(@PathVariable UUID id,
                                       @Valid @RequestBody AssignInterventionRequest request) {
        return interventionService.assign(id, request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTENANCE_MANAGER', 'TECHNICIAN')")
    @Operation(summary = "Lister les interventions (filtrées par technicien assigné pour le rôle TECHNICIAN)")
    public Page<InterventionResponse> search(
            @RequestParam(required = false) InterventionStatus status,
            @RequestParam(required = false) InterventionPriority priority,
            @RequestParam(required = false) UUID equipmentId,
            @RequestParam(required = false) String q,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal Jwt jwt,
            Authentication authentication) {
        return interventionService.search(
                status, priority, equipmentId, q,
                jwt.getSubject(), isTechnicianOnly(authentication), pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTENANCE_MANAGER', 'TECHNICIAN')")
    @Operation(summary = "Détail d'une intervention")
    public InterventionResponse getById(@PathVariable UUID id,
                                        @AuthenticationPrincipal Jwt jwt,
                                        Authentication authentication) {
        return interventionService.getById(id, jwt.getSubject(), isTechnicianOnly(authentication));
    }

    @PatchMapping("/{id}/start")
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTENANCE_MANAGER', 'TECHNICIAN')")
    @Operation(summary = "Démarrer une intervention")
    public InterventionResponse start(@PathVariable UUID id,
                                      @AuthenticationPrincipal Jwt jwt,
                                      Authentication authentication) {
        return interventionService.start(id, jwt.getSubject(), isTechnicianOnly(authentication));
    }

    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTENANCE_MANAGER', 'TECHNICIAN')")
    @Operation(summary = "Terminer une intervention avec compte rendu")
    public InterventionResponse complete(@PathVariable UUID id,
                                         @Valid @RequestBody CompleteInterventionRequest request,
                                         @AuthenticationPrincipal Jwt jwt,
                                         Authentication authentication) {
        return interventionService.complete(id, request, jwt.getSubject(), isTechnicianOnly(authentication));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTENANCE_MANAGER')")
    @Operation(summary = "Annuler une intervention")
    public InterventionResponse cancel(@PathVariable UUID id) {
        return interventionService.cancel(id);
    }

    private boolean isTechnicianOnly(Authentication authentication) {
        boolean hasAdminOrManager = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()) || "ROLE_MAINTENANCE_MANAGER".equals(a.getAuthority()));
        return !hasAdminOrManager;
    }
}
