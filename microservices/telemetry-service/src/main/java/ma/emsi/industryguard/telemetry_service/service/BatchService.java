package ma.emsi.industryguard.telemetry_service.service;

import ma.emsi.industryguard.telemetry_service.entity.TelemetryBatch;
import ma.emsi.industryguard.telemetry_service.enumeration.BatchStatus;
import ma.emsi.industryguard.telemetry_service.exception.ApiException;
import ma.emsi.industryguard.telemetry_service.exception.ResourceNotFoundException;
import ma.emsi.industryguard.telemetry_service.repository.TelemetryBatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BatchService {

    private final TelemetryBatchRepository batches;
    private final BatchDeleteWorker worker;

    public Page<TelemetryBatch> search(BatchStatus status, UUID equipmentId, int page, int size) {
        return batches.search(status, equipmentId, PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, 200),
                Sort.by(Sort.Direction.DESC, "createdAt")));
    }

    public TelemetryBatch get(UUID id) {
        return batches.findById(id).orElseThrow(() -> ResourceNotFoundException.of("Lot", id));
    }

    public void delete(UUID id) {
        get(id);
        if (batches.markDeleting(id) == 0) {
            throw new ApiException(HttpStatus.CONFLICT, "Ce lot est en cours d'import.");
        }
        worker.run(id);
    }
}
