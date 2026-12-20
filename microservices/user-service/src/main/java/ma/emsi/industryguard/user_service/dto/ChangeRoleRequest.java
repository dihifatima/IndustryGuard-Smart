package ma.emsi.industryguard.user_service.dto;

import jakarta.validation.constraints.NotNull;
import ma.emsi.industryguard.user_service.enumeration.Role;

public record ChangeRoleRequest(@NotNull Role role) {
}