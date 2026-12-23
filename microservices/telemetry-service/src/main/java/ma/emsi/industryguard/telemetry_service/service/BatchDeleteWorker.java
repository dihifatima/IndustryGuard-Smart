package ma.emsi.industryguard.telemetry_service.service;

import ma.emsi.industryguard.telemetry_service.repository.TelemetryBatchRepository;
import ma.emsi.industryguard.telemetry_service.repository.TelemetryJdbcRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class BatchDeleteWorker {

    private final TelemetryJdbcRepository jdbc;
    private final TelemetryBatchRepository batches;

    @Async("telemetryExecutor")
    public void run(UUID batchId) {
        while (jdbc.deleteChunk(batchId) > 0) {
            // paquet suivant
        }
        batches.deleteById(batchId);
    }
}
