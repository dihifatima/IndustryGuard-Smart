package ma.emsi.industryguard.telemetry_service.client;

import ma.emsi.industryguard.telemetry_service.exception.ApiException;
import ma.emsi.industryguard.telemetry_service.exception.ResourceNotFoundException;
import feign.FeignException;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class EquipmentClient {

    private final EquipmentFeign feign;
    private final Cache cache;

    public EquipmentClient(EquipmentFeign feign, CacheManager cacheManager) {
        this.feign = feign;
        this.cache = cacheManager.getCache("sensors");
    }

    /** Capteurs d'un équipement ; 404 si l'équipement est inconnu, 503 si le service est injoignable. */
    public List<SensorInfo> sensorsOf(UUID equipmentId) {
        try {
            EquipmentFeign.Equipment equipment = feign.byId(equipmentId);
            if (equipment == null || equipment.sensors() == null) {
                return List.of();
            }
            equipment.sensors().forEach(s -> cache.put(s.id(), s));
            return equipment.sensors();
        } catch (FeignException.NotFound e) {
            throw ResourceNotFoundException.of("Équipement", equipmentId);
        } catch (FeignException e) {
            throw unavailable();
        }
    }

    /**
     * equipment-service n'a pas de route « capteur par id » : on parcourt les équipements
     * et on met les capteurs rencontrés en cache pendant 5 minutes.
     */
    public SensorInfo sensor(UUID sensorId) {
        SensorInfo cached = cache.get(sensorId, SensorInfo.class);
        if (cached != null) {
            return cached;
        }
        try {
            for (int page = 0; ; page++) {
                EquipmentFeign.SummaryPage result = feign.list(page, 100);
                for (EquipmentFeign.Summary summary : result.content()) {
                    for (SensorInfo s : sensorsOf(summary.id())) {
                        if (s.id().equals(sensorId)) {
                            return s;
                        }
                    }
                }
                if (result.content().size() < 100) {
                    throw ResourceNotFoundException.of("Capteur", sensorId);
                }
            }
        } catch (FeignException e) {
            throw unavailable();
        }
    }

    private ApiException unavailable() {
        return new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Le service des équipements est injoignable.");
    }
}
