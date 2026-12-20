package ma.emsi.industryguard.equipment_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ma.emsi.industryguard.equipment_service.enumeration.MachineState;

import java.time.Instant;

/** En entrée seuls state et reason sont lus ; updatedAt est calculé par le serveur. */
public record MachineStatusDTO(
        @NotNull MachineState state,
        @Size(max = 255) String reason,
        Instant updatedAt) {
}
