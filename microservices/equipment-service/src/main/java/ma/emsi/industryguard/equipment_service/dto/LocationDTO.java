package ma.emsi.industryguard.equipment_service.dto;

import jakarta.validation.constraints.Size;

public record LocationDTO(
        @Size(max = 100) String site,
        @Size(max = 100) String workshop,
        @Size(max = 100) String line,
        @Size(max = 100) String zone) {
}
