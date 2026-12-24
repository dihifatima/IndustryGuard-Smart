package ma.emsi.industryguard.anomaly_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@FeignClient(name = "telemetry", url = "${app.services.telemetry-url}")
public interface TelemetryFeign {

    record Value(Instant t, Double v) {}
    record Sequence(List<Value> values) {}

    @GetMapping("/api/telemetry/sequence")
    Sequence sequence(@RequestParam("sensorId") UUID sensorId,
                      @RequestParam("window") int window,
                      @RequestParam("batchId") UUID batchId);
}
