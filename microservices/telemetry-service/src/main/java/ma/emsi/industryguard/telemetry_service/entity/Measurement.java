package ma.emsi.industryguard.telemetry_service.entity;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

/** Lecture seule : les insertions passent par JdbcTemplate. */
@Getter
@Entity
@Table(name = "measurements")
public class Measurement {
    @Id
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "signal_id")
    private Signal signal;
    private Instant measuredAt;
    private Double valueNum;
    private String valueText;
    private UUID batchId;
}
