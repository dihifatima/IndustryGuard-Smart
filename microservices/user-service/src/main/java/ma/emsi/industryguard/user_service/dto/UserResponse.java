package ma.emsi.industryguard.user_service.dto;

import ma.emsi.industryguard.user_service.enumeration.Role;

public record UserResponse(
        String id,
        String username,
        String email,
        String firstName,
        String lastName,
        boolean enabled,
        Role role
) {
}