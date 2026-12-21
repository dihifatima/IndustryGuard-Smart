package ma.emsi.industryguard.user_service.service.impl;

import lombok.RequiredArgsConstructor;
import ma.emsi.industryguard.user_service.dto.CreateUserRequest;
import ma.emsi.industryguard.user_service.dto.TechnicianDTO;
import ma.emsi.industryguard.user_service.dto.UpdateUserRequest;
import ma.emsi.industryguard.user_service.dto.UserResponse;
import ma.emsi.industryguard.user_service.enumeration.Role;
import ma.emsi.industryguard.user_service.exception.ForbiddenOperationException;
import ma.emsi.industryguard.user_service.keycloak.KeycloakAdminClient;
import ma.emsi.industryguard.user_service.keycloak.KeycloakUserRepresentation;
import ma.emsi.industryguard.user_service.mapper.UserMapper;
import ma.emsi.industryguard.user_service.service.UserService;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final KeycloakAdminClient keycloak;
    private final UserMapper mapper;

    // ---------- Lecture ----------

    @Override
    public List<UserResponse> findAll() {
        // 3 appels « membres du rôle » au lieu d'un appel par utilisateur
        Map<String, Role> roleById = new HashMap<>();
        for (Role role : Role.values()) {
            for (KeycloakUserRepresentation user : keycloak.listUsersByRole(role)) {
                roleById.merge(user.id(), role, (a, b) -> a.compareTo(b) <= 0 ? a : b);
            }
        }
        return keycloak.listUsers().stream()
                .filter(u -> !u.username().startsWith("service-account-"))
                .map(u -> mapper.toResponse(u, roleById.get(u.id())))
                .toList();
    }

    @Override
    public List<TechnicianDTO> findTechnicians() {
        return keycloak.listUsersByRole(Role.TECHNICIAN).stream()
                .filter(u -> Boolean.TRUE.equals(u.enabled()))
                .map(mapper::toTechnician)
                .toList();
    }

    @Override
    public UserResponse getById(String id) {
        KeycloakUserRepresentation user = keycloak.getUser(id);
        return mapper.toResponse(user, primaryRole(keycloak.getUserRoles(id)));
    }

    // ---------- Écriture ----------

    @Override
    public UserResponse create(CreateUserRequest request) {
        String id = keycloak.createUser(mapper.toKeycloakUser(request));
        try {
            keycloak.assignRole(id, request.role());
        } catch (RuntimeException e) {
            keycloak.deleteUser(id); // pas d'utilisateur sans rôle
            throw e;
        }
        return getById(id);
    }

    @Override
    public UserResponse update(String id, UpdateUserRequest request) {
        KeycloakUserRepresentation existing = keycloak.getUser(id);
        KeycloakUserRepresentation updated = new KeycloakUserRepresentation(
                null,
                existing.username(),
                request.email(),
                request.firstName(),
                request.lastName(),
                existing.enabled(),
                existing.emailVerified(),
                null,
                null
        );
        keycloak.updateUser(id, updated);
        return getById(id);
    }

    @Override
    public UserResponse changeRole(String id, Role role, String currentUserId) {
        ensureNotSelf(id, currentUserId, "Un administrateur ne peut pas modifier son propre rôle");

        List<Role> current = keycloak.getUserRoles(id);
        if (current.contains(Role.ADMIN) && role != Role.ADMIN) {
            ensureAnotherActiveAdmin(id);
        }
        if (!current.contains(role)) {
            keycloak.assignRole(id, role);
        }
        for (Role old : current) {
            if (old != role) {
                keycloak.removeRole(id, old);
            }
        }
        return getById(id);
    }

    @Override
    public UserResponse changeStatus(String id, boolean enabled, String currentUserId) {
        ensureNotSelf(id, currentUserId, "Un administrateur ne peut pas désactiver son propre compte");

        if (!enabled && keycloak.getUserRoles(id).contains(Role.ADMIN)) {
            ensureAnotherActiveAdmin(id);
        }
        keycloak.setEnabled(id, enabled);
        return getById(id);
    }

    @Override
    public void resetPassword(String id, String temporaryPassword) {
        keycloak.resetPassword(id, temporaryPassword, true);
    }

    // ---------- Règles ----------

    private void ensureNotSelf(String id, String currentUserId, String message) {
        if (id.equals(currentUserId)) {
            throw new ForbiddenOperationException(message);
        }
    }

    private void ensureAnotherActiveAdmin(String excludedId) {
        long others = keycloak.listUsersByRole(Role.ADMIN).stream()
                .filter(u -> !u.id().equals(excludedId))
                .filter(u -> Boolean.TRUE.equals(u.enabled()))
                .count();
        if (others == 0) {
            throw new ForbiddenOperationException("Il doit rester au moins un administrateur actif");
        }
    }

    private Role primaryRole(List<Role> roles) {
        return roles.stream().min(Comparator.naturalOrder()).orElse(null);
    }
}