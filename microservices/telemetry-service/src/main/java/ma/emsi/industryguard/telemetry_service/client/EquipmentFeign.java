package ma.emsi.industryguard.telemetry_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.UUID;

/** Description des routes d'equipment-service : Feign génère l'appel HTTP. */
@FeignClient(name = "equipment", url = "${app.equipment-url}", path = "/api/equipment")
public interface EquipmentFeign {

    record Equipment(UUID id, List<SensorInfo> sensors) {}
    record Summary(UUID id) {}
    record SummaryPage(List<Summary> content) {}

    @GetMapping("/{id}")
    Equipment byId(@PathVariable("id") UUID id);

    @GetMapping
    SummaryPage list(@RequestParam("page") int page, @RequestParam("size") int size);
}
