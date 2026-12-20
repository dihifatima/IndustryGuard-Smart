package ma.emsi.industryguard.user_service.keycloak;

import lombok.RequiredArgsConstructor;
import ma.emsi.industryguard.user_service.config.KeycloakProperties;
import ma.emsi.industryguard.user_service.enumeration.Role;
import ma.emsi.industryguard.user_service.exception.DuplicateResourceException;
import ma.emsi.industryguard.user_service.exception.KeycloakUnavailableException;
import ma.emsi.industryguard.user_service.exception.ResourceNotFoundException;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.core.OAuth2AuthorizationException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

@Component
@RequiredArgsConstructor
public class KeycloakAdminClient {

    private static final String MAX = "first=0&max=1000";

    private final RestClient keycloakRestClient;
    private final KeycloakProperties props;

    // ---------- Utilisateurs ----------

    /** Crée l'utilisateur et renvoie son id. 409 si nom d'utilisateur ou e-mail déjà pris. */
    public String createUser(KeycloakUserRepresentation user) {
        return call(() -> {
            var response = keycloakRestClient.post()
                    .uri(props.adminUsersUrl())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(user)
                    .retrieve()
                    .toBodilessEntity();
            URI location = response.getHeaders().getLocation();
            if (location == null) {
                throw new IllegalStateException("Keycloak n'a pas renvoyé l'id du nouvel utilisateur");
            }
            String path = location.getPath();
            return path.substring(path.lastIndexOf('/') + 1);
        }, "Utilisateur déjà existant (nom d'utilisateur ou e-mail)", null);
    }

    public KeycloakUserRepresentation getUser(String id) {
        return call(() -> keycloakRestClient.get()
                        .uri(props.adminUsersUrl() + "/{id}", id)
                        .retrieve()
                        .body(KeycloakUserRepresentation.class),
                null, "Utilisateur introuvable : " + id);
    }

    public List<KeycloakUserRepresentation> listUsers() {
        return call(() -> keycloakRestClient.get()
                        .uri(props.adminUsersUrl() + "?" + MAX)
                        .retrieve()
                        .body(new ParameterizedTypeReference<List<KeycloakUserRepresentation>>() {}),
                null, null);
    }

    public List<KeycloakUserRepresentation> listUsersByRole(Role role) {
        return call(() -> keycloakRestClient.get()
                        .uri(props.adminRolesUrl() + "/{role}/users?" + MAX, role.name())
                        .retrieve()
                        .body(new ParameterizedTypeReference<List<KeycloakUserRepresentation>>() {}),
                null, "Rôle introuvable : " + role);
    }

    public void updateUser(String id, KeycloakUserRepresentation user) {
        call(() -> {
            keycloakRestClient.put()
                    .uri(props.adminUsersUrl() + "/{id}", id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(user)
                    .retrieve()
                    .toBodilessEntity();
            return null;
        }, "Nom d'utilisateur ou e-mail déjà pris", "Utilisateur introuvable : " + id);
    }

    public void setEnabled(String id, boolean enabled) {
        updateUser(id, getUser(id).withEnabled(enabled));
    }
    public void deleteUser(String id) {
        call(() -> {
            keycloakRestClient.delete()
                    .uri(props.adminUsersUrl() + "/{id}", id)
                    .retrieve()
                    .toBodilessEntity();
            return null;
        }, null, "Utilisateur introuvable : " + id);
    }
    public void resetPassword(String id, String password, boolean temporary) {
        call(() -> {
            keycloakRestClient.put()
                    .uri(props.adminUsersUrl() + "/{id}/reset-password", id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(KeycloakCredential.password(password, temporary))
                    .retrieve()
                    .toBodilessEntity();
            return null;
        }, null, "Utilisateur introuvable : " + id);
    }

    // ---------- Rôles ----------

    /** Renvoie les rôles de l'application (ADMIN, MAINTENANCE_MANAGER, TECHNICIAN) de l'utilisateur. */
    public List<Role> getUserRoles(String id) {
        List<KeycloakRoleRepresentation> mappings = call(() -> keycloakRestClient.get()
                        .uri(props.adminUsersUrl() + "/{id}/role-mappings/realm", id)
                        .retrieve()
                        .body(new ParameterizedTypeReference<List<KeycloakRoleRepresentation>>() {}),
                null, "Utilisateur introuvable : " + id);

        List<Role> roles = new ArrayList<>();
        if (mappings != null) {
            for (KeycloakRoleRepresentation mapping : mappings) {
                try {
                    roles.add(Role.valueOf(mapping.name()));
                } catch (IllegalArgumentException ignored) {
                    // rôle technique de Keycloak (offline_access, uma_authorization...) : on l'ignore
                }
            }
        }
        return roles;
    }

    public void assignRole(String id, Role role) {
        var roleRep = getRole(role);
        call(() -> {
            keycloakRestClient.post()
                    .uri(props.adminUsersUrl() + "/{id}/role-mappings/realm", id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(List.of(roleRep))
                    .retrieve()
                    .toBodilessEntity();
            return null;
        }, null, "Utilisateur introuvable : " + id);
    }

    public void removeRole(String id, Role role) {
        var roleRep = getRole(role);
        call(() -> {
            keycloakRestClient.method(HttpMethod.DELETE)
                    .uri(props.adminUsersUrl() + "/{id}/role-mappings/realm", id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(List.of(roleRep))
                    .retrieve()
                    .toBodilessEntity();
            return null;
        }, null, "Utilisateur introuvable : " + id);
    }

    private KeycloakRoleRepresentation getRole(Role role) {
        return call(() -> keycloakRestClient.get()
                        .uri(props.adminRolesUrl() + "/{role}", role.name())
                        .retrieve()
                        .body(KeycloakRoleRepresentation.class),
                null, "Rôle introuvable dans Keycloak : " + role);
    }

    // ---------- Traduction des erreurs ----------

    private <T> T call(Supplier<T> action, String conflictMessage, String notFoundMessage) {
        try {
            return action.get();
        } catch (HttpClientErrorException.Conflict e) {
            throw new DuplicateResourceException(conflictMessage != null ? conflictMessage : "Conflit dans Keycloak");
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResourceNotFoundException(notFoundMessage != null ? notFoundMessage : "Ressource introuvable dans Keycloak");
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            throw new KeycloakUnavailableException("Keycloak a refusé la requête (" + e.getStatusCode() + ")", e);
        } catch (ResourceAccessException | OAuth2AuthorizationException e) {
            throw new KeycloakUnavailableException("Keycloak est injoignable ou refuse le compte de service", e);
        }
    }
}