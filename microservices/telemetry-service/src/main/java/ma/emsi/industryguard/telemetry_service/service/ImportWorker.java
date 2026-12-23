package ma.emsi.industryguard.telemetry_service.service;

import ma.emsi.industryguard.telemetry_service.client.SensorInfo;
import ma.emsi.industryguard.telemetry_service.entity.Signal;
import ma.emsi.industryguard.telemetry_service.entity.TelemetryBatch;
import ma.emsi.industryguard.telemetry_service.enumeration.BatchStatus;
import ma.emsi.industryguard.telemetry_service.enumeration.ValueType;
import ma.emsi.industryguard.telemetry_service.repository.TelemetryBatchRepository;
import ma.emsi.industryguard.telemetry_service.repository.TelemetryJdbcRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.time.Instant;
import java.util.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class ImportWorker {

    private final SignalService signalService;
    private final TelemetryJdbcRepository jdbc;
    private final TelemetryBatchRepository batches;

    @Async("telemetryExecutor")
    public void run(UUID batchId, Path file, List<SensorInfo> sensors) {
        TelemetryBatch batch = batches.findById(batchId).orElseThrow();
        try {
            Signal[] signals = prepareSignals(file, batch.getEquipmentId(), sensors);
            load(file, batch, signals);
            if (batch.getRowCount() == 0) {
                batch.setStatus(BatchStatus.FAILED);
                batch.setErrorMessage("Aucune ligne exploitable dans le fichier.");
            } else {
                batch.setStatus(batch.getRejectedRows() > 0
                        ? BatchStatus.COMPLETED_WITH_ERRORS : BatchStatus.COMPLETED);
            }
        } catch (Exception e) {
            log.error("Import {} en échec", batchId, e);
            batch.setStatus(BatchStatus.FAILED);
            batch.setErrorMessage("Fichier inutilisable ou erreur pendant l'import.");
        } finally {
            batch.setFinishedAt(Instant.now());
            batches.save(batch);
            try {
                Files.deleteIfExists(file);
            } catch (IOException e) {
                log.warn("Fichier temporaire non supprimé : {}", file);
            }
        }
    }

    /** 1re passe : détecte le type de chaque colonne sur 100 lignes, puis crée les signaux. */
    private Signal[] prepareSignals(Path file, UUID equipmentId, List<SensorInfo> sensors) throws IOException {
        try (CSVParser parser = CsvSupport.open(file)) {
            var records = parser.iterator();
            List<String> headers = records.next().toList().stream().map(h -> h.replace("\uFEFF", "")).toList();
            boolean[] text = new boolean[headers.size()];
            for (int line = 0; line < 100 && records.hasNext(); line++) {
                CSVRecord record = records.next();
                for (int i = 0; i < Math.min(record.size(), headers.size()); i++) {
                    String value = record.get(i);
                    if (!value.isEmpty()) {
                        try {
                            CsvSupport.parseNumber(value);
                        } catch (NumberFormatException e) {
                            text[i] = true;
                        }
                    }
                }
            }
            int time = CsvSupport.timeColumn(headers);
            Signal[] signals = new Signal[headers.size()];
            for (int i = 0; i < headers.size(); i++) {
                if (i == time) {
                    continue;
                }
                String name = headers.get(i);
                SensorInfo sensor = sensors.stream()
                        .filter(s -> s.code().equalsIgnoreCase(name)).findFirst().orElse(null);
                signals[i] = signalService.resolve(equipmentId, sensor, name,
                        text[i] ? ValueType.TEXT : ValueType.NUMERIC);
            }
            return signals;
        }
    }

    /** 2e passe : lecture en flux et insertion par paquets d'environ 5000. */
    private void load(Path file, TelemetryBatch batch, Signal[] signals) throws IOException {
        List<TelemetryJdbcRepository.Row> buffer = new ArrayList<>(5000);
        try (CSVParser parser = CsvSupport.open(file)) {
            var records = parser.iterator();
            List<String> headers = records.next().toList().stream().map(h -> h.replace("\uFEFF", "")).toList();
            int time = CsvSupport.timeColumn(headers);
            while (records.hasNext()) {
                CSVRecord record = records.next();
                try {
                    buffer.addAll(toRows(record, time, signals, batch.getId()));
                    batch.setRowCount(batch.getRowCount() + 1);
                } catch (IllegalArgumentException | DateTimeException e) {
                    batch.setRejectedRows(batch.getRejectedRows() + 1);
                }
                if (buffer.size() >= 5000) {
                    jdbc.insertMeasurements(buffer);
                    buffer.clear();
                    batches.save(batch); // suivi de progression
                }
            }
        }
        if (!buffer.isEmpty()) {
            jdbc.insertMeasurements(buffer);
        }
    }

    /** Une ligne est acceptée en entier ou rejetée en entier. */
    private List<TelemetryJdbcRepository.Row> toRows(CSVRecord record, int time, Signal[] signals, UUID batchId) {
        if (record.size() != signals.length) {
            throw new IllegalArgumentException("Nombre de colonnes incorrect");
        }
        Instant at = CsvSupport.parseTime(record.get(time));
        List<TelemetryJdbcRepository.Row> rows = new ArrayList<>();
        for (int i = 0; i < signals.length; i++) {
            String value = record.get(i);
            if (signals[i] == null || value.isEmpty()) {
                continue;
            }
            boolean numeric = signals[i].getValueType() == ValueType.NUMERIC;
            if (!numeric && value.length() > 255) {
                throw new IllegalArgumentException("Texte trop long");
            }
            rows.add(new TelemetryJdbcRepository.Row(signals[i].getId(), at,
                    numeric ? CsvSupport.parseNumber(value) : null, numeric ? null : value, batchId));
        }
        return rows;
    }
}
