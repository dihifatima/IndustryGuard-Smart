package ma.emsi.industryguard.user_service.keycloak;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record KeycloakUserRepresentation(
        String id,
        String username,
        String email,
        String firstName,
        String lastName,
        Boolean enabled,
        Boolean emailVerified,
        List<String> requiredActions,
        List<KeycloakCredential> credentials
) {
    public KeycloakUserRepresentation withEnabled(boolean value) {
        return new KeycloakUserRepresentation(id, username, email, firstName, lastName,
                value, emailVerified, requiredActions, null);
    }
}