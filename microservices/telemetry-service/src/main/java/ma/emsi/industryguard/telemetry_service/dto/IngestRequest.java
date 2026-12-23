package ma.emsi.industryguard.telemetry_service.dto;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public record IngestRequest(
        @NotNull(message = "Le capteur est obligatoire") UUID sensorId,
        @NotNull(message = "L'horodatage est obligatoire") Instant timestamp,
        @NotNull(message = "La valeur est obligatoire") Double value) {}
