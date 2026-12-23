package ma.emsi.industryguard.equipment_service.entity;


import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "sensors")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class Sensor {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String sensorType;          // vibration, temperature, bruit moteur...

    private Double samplingRateHz;
    private String unit;

    @Builder.Default
    private Boolean active = true;

    private Instant lastCalibratedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipment_id")
    private Equipment equipment;

    // Opérations du diagramme de classes
    public void activate()   { this.active = true; }
    public void deactivate() { this.active = false; }
    public void calibrate()  { this.lastCalibratedAt = Instant.now(); }
}
