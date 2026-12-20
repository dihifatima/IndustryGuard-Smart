package ma.emsi.industryguard.user_service.mapper;

import ma.emsi.industryguard.user_service.dto.CreateUserRequest;
import ma.emsi.industryguard.user_service.dto.TechnicianDTO;
import ma.emsi.industryguard.user_service.dto.UserResponse;
import ma.emsi.industryguard.user_service.enumeration.Role;
import ma.emsi.industryguard.user_service.keycloak.KeycloakCredential;
import ma.emsi.industryguard.user_service.keycloak.KeycloakUserRepresentation;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserMapper {

    public UserResponse toResponse(KeycloakUserRepresentation user, Role role) {
        return new UserResponse(
                user.id(),
                user.username(),
                user.email(),
                user.firstName(),
                user.lastName(),
                Boolean.TRUE.equals(user.enabled()),
                role
        );
    }

    public TechnicianDTO toTechnician(KeycloakUserRepresentation user) {
        String first = user.firstName() == null ? "" : user.firstName();
        String last = user.lastName() == null ? "" : user.lastName();
        String fullName = (first + " " + last).trim();
        return new TechnicianDTO(user.id(), fullName.isEmpty() ? user.username() : fullName);
    }

    public KeycloakUserRepresentation toKeycloakUser(CreateUserRequest request) {
        return new KeycloakUserRepresentation(
                null,
                request.username(),
                request.email(),
                request.firstName(),
                request.lastName(),
                true,
                true,
                List.of("UPDATE_PASSWORD"),
                List.of(KeycloakCredential.password(request.temporaryPassword(), true))
        );
    }
}