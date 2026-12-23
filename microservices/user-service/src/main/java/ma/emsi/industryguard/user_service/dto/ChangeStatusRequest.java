package ma.emsi.industryguard.user_service.dto;

import jakarta.validation.constraints.NotNull;

public record ChangeStatusRequest(@NotNull Boolean enabled) {
}