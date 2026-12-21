package ma.emsi.industryguard.user_service.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.keycloak")
public record KeycloakProperties(
        String baseUrl,
        String realm,
        String clientId,
        String clientSecret
) {
    public String adminUsersUrl() {
        return baseUrl + "/admin/realms/" + realm + "/users";
    }

    public String adminRolesUrl() {
        return baseUrl + "/admin/realms/" + realm + "/roles";
    }
}