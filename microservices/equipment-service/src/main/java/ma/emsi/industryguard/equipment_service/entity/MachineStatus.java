package ma.emsi.industryguard.equipment_service.entity;


import jakarta.persistence.*;
import lombok.*;
import ma.emsi.industryguard.equipment_service.enumeration.MachineState;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "machine_status")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class MachineStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MachineState state;

    private String reason;

    private Instant updatedAt;

    @PrePersist
    @PreUpdate
    void touch() {
        this.updatedAt = Instant.now();
    }
}