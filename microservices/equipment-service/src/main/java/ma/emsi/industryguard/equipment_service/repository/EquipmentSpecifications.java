package ma.emsi.industryguard.equipment_service.repository;

import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import ma.emsi.industryguard.equipment_service.entity.Equipment;
import ma.emsi.industryguard.equipment_service.entity.Location;
import ma.emsi.industryguard.equipment_service.entity.MachineStatus;
import ma.emsi.industryguard.equipment_service.enumeration.MachineState;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/**
 * Filtres dynamiques de recherche (tous optionnels) : q, type, state, site.
 * On utilise les Specifications plutôt qu'une requête JPQL avec "(:p is null or ...)"
 * qui pose problème avec PostgreSQL pour les paramètres null.
 */
public final class EquipmentSpecifications {

    private EquipmentSpecifications() {
    }

    public static Specification<Equipment> search(String q, String type, MachineState state, String site) {
        return (root, query, cb) -> {
            boolean countQuery = query != null
                    && (Long.class.equals(query.getResultType()) || long.class.equals(query.getResultType()));

            // fetch pour la liste (évite le N+1), simple join pour la requête de comptage
            Join<Equipment, Location> location = join(root, "location", countQuery);
            Join<Equipment, MachineStatus> status = join(root, "machineStatus", countQuery);

            List<Predicate> predicates = new ArrayList<>();

            if (hasText(q)) {
                String like = "%" + q.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.<String>get("name")), like),
                        cb.like(cb.lower(root.<String>get("code")), like),
                        cb.like(cb.lower(root.<String>get("serialNumber")), like)));
            }
            if (hasText(type)) {
                predicates.add(cb.equal(cb.lower(root.<String>get("type")), type.trim().toLowerCase()));
            }
            if (state != null) {
                predicates.add(cb.equal(status.get("state"), state));
            }
            if (hasText(site)) {
                predicates.add(cb.equal(cb.lower(location.<String>get("site")), site.trim().toLowerCase()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    @SuppressWarnings("unchecked")
    private static <T> Join<Equipment, T> join(From<?, Equipment> root, String attribute, boolean countQuery) {
        if (countQuery) {
            return root.join(attribute, JoinType.LEFT);
        }
        return (Join<Equipment, T>) (Join<?, ?>) root.fetch(attribute, JoinType.LEFT);
    }

    private static boolean hasText(String s) {
        return s != null && !s.isBlank();
    }
}
