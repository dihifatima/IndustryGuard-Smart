package ma.emsi.industryguard.telemetry_service.entity;

import ma.emsi.industryguard.telemetry_service.enumeration.ValueType;
import jakarta.persistence.*;
import lombok.Getter;

import java.util.UUID;

@Getter
@Entity
@Table(name = "signals")
public class Signal {
    @Id
    private UUID id;
    private UUID equipmentId;
    private UUID sensorId;
    private String name;
    @Enumerated(EnumType.STRING)
    private ValueType valueType;
    private String unit;
}
