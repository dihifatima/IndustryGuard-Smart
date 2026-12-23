package ma.emsi.industryguard.user_service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.emsi.industryguard.user_service.dto.ChangeRoleRequest;
import ma.emsi.industryguard.user_service.dto.ChangeStatusRequest;
import ma.emsi.industryguard.user_service.dto.CreateUserRequest;
import ma.emsi.industryguard.user_service.dto.ResetPasswordRequest;
import ma.emsi.industryguard.user_service.dto.TechnicianDTO;
import ma.emsi.industryguard.user_service.dto.UpdateUserRequest;
import ma.emsi.industryguard.user_service.dto.UserResponse;
import ma.emsi.industryguard.user_service.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Utilisateurs", description = "Gestion des utilisateurs via Keycloak")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @Operation(summary = "Profil de l'utilisateur connecté")
    public UserResponse me(@AuthenticationPrincipal Jwt jwt) {
        return userService.getById(jwt.getSubject());
    }

    @GetMapping("/technicians")
    @Operation(summary = "Liste réduite des techniciens (id et nom)")
    public List<TechnicianDTO> technicians() {
        return userService.findTechnicians();
    }

    @GetMapping
    @Operation(summary = "Liste de tous les utilisateurs avec leur rôle")
    public List<UserResponse> findAll() {
        return userService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Détail d'un utilisateur")
    public UserResponse getById(@PathVariable String id) {
        return userService.getById(id);
    }

    @PostMapping
    @Operation(summary = "Créer un utilisateur avec un mot de passe temporaire")
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {
        UserResponse created = userService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier l'e-mail, le prénom et le nom")
    public UserResponse update(@PathVariable String id, @Valid @RequestBody UpdateUserRequest request) {
        return userService.update(id, request);
    }

    @PatchMapping("/{id}/role")
    @Operation(summary = "Changer le rôle d'un utilisateur")
    public UserResponse changeRole(@PathVariable String id,
                                   @Valid @RequestBody ChangeRoleRequest request,
                                   @AuthenticationPrincipal Jwt jwt) {
        return userService.changeRole(id, request.role(), jwt.getSubject());
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Activer ou désactiver un compte")
    public UserResponse changeStatus(@PathVariable String id,
                                     @Valid @RequestBody ChangeStatusRequest request,
                                     @AuthenticationPrincipal Jwt jwt) {
        return userService.changeStatus(id, request.enabled(), jwt.getSubject());
    }

    @PostMapping("/{id}/reset-password")
    @Operation(summary = "Définir un nouveau mot de passe temporaire")
    public ResponseEntity<Void> resetPassword(@PathVariable String id,
                                              @Valid @RequestBody ResetPasswordRequest request) {
        userService.resetPassword(id, request.temporaryPassword());
        return ResponseEntity.noContent().build();
    }
}