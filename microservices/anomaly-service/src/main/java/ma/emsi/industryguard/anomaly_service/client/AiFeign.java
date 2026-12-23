package ma.emsi.industryguard.anomaly_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "ai", url = "${app.services.ai-inference-url}")
public interface AiFeign {

    record Request(String dataset, String model, List<Double> sequence) {}
    record Response(String label, int classe, double score, List<Double> probabilities) {}

    @PostMapping("/ai/predict")
    Response predict(@RequestBody Request request);
}
