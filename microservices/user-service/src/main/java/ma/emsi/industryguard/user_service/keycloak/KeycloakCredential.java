package ma.emsi.industryguard.user_service.keycloak;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record KeycloakCredential(String type, String value, Boolean temporary) {

    public static KeycloakCredential password(String value, boolean temporary) {
        return new KeycloakCredential("password", value, temporary);
    }
}