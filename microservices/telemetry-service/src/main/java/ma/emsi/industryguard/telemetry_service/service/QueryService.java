package ma.emsi.industryguard.telemetry_service.service;

import ma.emsi.industryguard.telemetry_service.dto.HistoryPoint;
import ma.emsi.industryguard.telemetry_service.dto.MeasurementResponse;
import ma.emsi.industryguard.telemetry_service.dto.SequenceResponse;
import ma.emsi.industryguard.telemetry_service.entity.Measurement;
import ma.emsi.industryguard.telemetry_service.entity.Signal;
import ma.emsi.industryguard.telemetry_service.enumeration.ValueType;
import ma.emsi.industryguard.telemetry_service.exception.ApiException;
import ma.emsi.industryguard.telemetry_service.exception.ResourceNotFoundException;
import ma.emsi.industryguard.telemetry_service.repository.MeasurementRepository;
import ma.emsi.industryguard.telemetry_service.repository.SignalRepository;
import ma.emsi.industryguard.telemetry_service.repository.TelemetryJdbcRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class QueryService {

    private static final int MAX_POINTS = 10_000;
    private static final Map<String, String> BUCKETS =
            Map.of("1m", "1 minute", "5m", "5 minutes", "1h", "1 hour", "1d", "1 day");

    private final MeasurementRepository measurements;
    private final SignalRepository signals;
    private final TelemetryJdbcRepository jdbc;

    public Page<MeasurementResponse> search(UUID equipmentId, UUID signalId, UUID sensorId, UUID batchId,
                                            Instant from, Instant to, int page, int size) {
        Specification<Measurement> spec = (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            if (equipmentId != null) p.add(cb.equal(root.get("signal").get("equipmentId"), equipmentId));
            if (signalId != null) p.add(cb.equal(root.get("signal").get("id"), signalId));
            if (sensorId != null) p.add(cb.equal(root.get("signal").get("sensorId"), sensorId));
            if (batchId != null) p.add(cb.equal(root.get("batchId"), batchId));
            if (from != null) p.add(cb.greaterThanOrEqualTo(root.<Instant>get("measuredAt"), from));
            if (to != null) p.add(cb.lessThanOrEqualTo(root.<Instant>get("measuredAt"), to));
            return cb.and(p.toArray(Predicate[]::new));
        };
        var pageable = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, 200),
                Sort.by(Sort.Direction.DESC, "measuredAt"));
        return measurements.findAll(spec, pageable).map(MeasurementResponse::of);
    }

    public MeasurementResponse one(Long id) {
        return measurements.findWithSignalById(id).map(MeasurementResponse::of)
                .orElseThrow(() -> ResourceNotFoundException.of("Mesure", id));
    }

    public List<Signal> signals(UUID equipmentId) {
        return equipmentId == null ? signals.findAll(Sort.by("name"))
                : signals.findByEquipmentIdOrderByNameAsc(equipmentId);
    }

    public Signal signal(UUID id) {
        return signals.findById(id).orElseThrow(() -> ResourceNotFoundException.of("Signal", id));
    }

    public List<HistoryPoint> history(UUID signalId, UUID sensorId, Instant from, Instant to, String bucket) {
        if ((signalId == null) == (sensorId == null)) {
            throw bad("Indiquez soit signalId, soit sensorId.");
        }
        if (!from.isBefore(to)) {
            throw bad("La date 'from' doit précéder la date 'to'.");
        }
        if (bucket != null && !BUCKETS.containsKey(bucket)) {
            throw bad("Bucket invalide (1m, 5m, 1h ou 1d).");
        }
        Signal signal = signalId != null ? signal(signalId) : bySensor(sensorId);
        List<HistoryPoint> points = bucket != null && signal.getValueType() == ValueType.NUMERIC
                ? jdbc.aggregated(signal.getId(), from, to, BUCKETS.get(bucket), MAX_POINTS + 1)
                : jdbc.raw(signal.getId(), from, to, MAX_POINTS + 1);
        if (points.size() > MAX_POINTS) {
            throw bad("Plus de 10 000 points : indiquez un bucket plus large ou réduisez la période.");
        }
        return points;
    }

    public SequenceResponse sequence(UUID sensorId, int window, UUID batchId) {
        if (window < 1 || window > MAX_POINTS) {
            throw bad("window doit être compris entre 1 et 10000.");
        }
        Signal signal = bySensor(sensorId);
        if (signal.getValueType() == ValueType.TEXT) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_CONTENT, "Le signal de ce capteur est de type texte.");
        }
        List<HistoryPoint> points = jdbc.lastValues(signal.getId(), window, batchId);
        if (points.isEmpty()) {
            throw ResourceNotFoundException.of("Données du capteur", sensorId);
        }
        return new SequenceResponse(sensorId, window, points.size(),
                points.getFirst().measuredAt(), points.getLast().measuredAt(),
                points.stream().map(p -> new SequenceResponse.Value(p.measuredAt(), p.valueNum())).toList());
    }

    private Signal bySensor(UUID sensorId) {
        return signals.findBySensorId(sensorId)
                .orElseThrow(() -> ResourceNotFoundException.of("Données du capteur", sensorId));
    }

    private ApiException bad(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, message);
    }
}
