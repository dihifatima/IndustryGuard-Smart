package ma.emsi.industryguard.telemetry_service.entity;

import ma.emsi.industryguard.telemetry_service.enumeration.BatchStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "telemetry_batches")
public class TelemetryBatch {
    @Id
    private UUID id;
    private UUID equipmentId;
    private String fileName;
    private String importedBy;
    private String importedByName;
    @Enumerated(EnumType.STRING)
    private BatchStatus status;
    private long rowCount;
    private long rejectedRows;
    private String errorMessage;
    private Instant createdAt = Instant.now();
    private Instant finishedAt;
}
