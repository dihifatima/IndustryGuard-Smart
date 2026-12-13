package ma.emsi.industryguard.equipment_service.entity;

package ma.emsi.industryguard.equipment_service.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "characteristics")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class Characteristic {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(name = "characteristic_value")
    private String value;

    private String unit;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipment_id")
    private Equipment equipment;
}