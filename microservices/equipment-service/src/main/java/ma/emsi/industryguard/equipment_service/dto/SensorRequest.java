package ma.emsi.industryguard.equipment_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record SensorRequest(
        @NotBlank @Size(max = 50) String code,
        @NotBlank @Size(max = 100) String sensorType,
        @Positive Double samplingRateHz,
        @Size(max = 30) String unit,
        Boolean active) {          // null => true à la création, inchangé à la modification
}
