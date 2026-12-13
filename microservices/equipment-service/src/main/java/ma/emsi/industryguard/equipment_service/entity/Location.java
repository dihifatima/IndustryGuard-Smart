package ma.emsi.industryguard.equipment_service.entity;

package ma.emsi.industryguard.equipment_service.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "locations")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class Location {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String site;
    private String workshop;
    private String line;
    private String zone;
}