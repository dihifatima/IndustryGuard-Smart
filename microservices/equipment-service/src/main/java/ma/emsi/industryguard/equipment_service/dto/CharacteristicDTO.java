package ma.emsi.industryguard.equipment_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/** Utilisé en entrée (id ignoré) et en sortie. */
public record CharacteristicDTO(
        UUID id,
        @NotBlank @Size(max = 100) String name,
        @Size(max = 255) String value,
        @Size(max = 30) String unit) {
}
