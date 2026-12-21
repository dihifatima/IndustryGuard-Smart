package ma.emsi.industryguard.equipment_service.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "equipment")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class Equipment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    private String type;

    @Column(unique = true)
    private String serialNumber;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "location_id")
    private Location location;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "machine_status_id")
    private MachineStatus machineStatus;

    @Builder.Default
    @OneToMany(mappedBy = "equipment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Sensor> sensors = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "equipment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Characteristic> characteristics = new ArrayList<>();

    // Méthodes d'aide : gardent les deux côtés de la relation cohérents
    public void addSensor(Sensor sensor) {
        sensors.add(sensor);
        sensor.setEquipment(this);
    }

    public void addCharacteristic(Characteristic c) {
        characteristics.add(c);
        c.setEquipment(this);
    }

    public void assignLocation(Location location) {
        this.location = location;
    }
}