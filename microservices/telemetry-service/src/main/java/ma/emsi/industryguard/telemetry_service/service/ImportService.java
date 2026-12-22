package ma.emsi.industryguard.telemetry_service.service;

import ma.emsi.industryguard.telemetry_service.client.EquipmentClient;
import ma.emsi.industryguard.telemetry_service.client.SensorInfo;
import ma.emsi.industryguard.telemetry_service.dto.ImportResponse;
import ma.emsi.industryguard.telemetry_service.entity.TelemetryBatch;
import ma.emsi.industryguard.telemetry_service.enumeration.BatchStatus;
import ma.emsi.industryguard.telemetry_service.exception.ApiException;
import ma.emsi.industryguard.telemetry_service.repository.TelemetryBatchRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVParser;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ImportService {

    private final EquipmentClient equipmentClient;
    private final TelemetryBatchRepository batches;
    private final ImportWorker worker;

    public ImportResponse start(MultipartFile file, UUID equipmentId, Jwt jwt) {
        String fileName = file.getOriginalFilename();
        if (file.isEmpty()) {
            throw bad("Le fichier est vide.");
        }
        if (fileName == null || !fileName.toLowerCase().endsWith(".csv") || fileName.length() > 255) {
            throw bad("Le fichier doit avoir l'extension .csv (255 caractères au maximum).");
        }
        List<SensorInfo> sensors = equipmentClient.sensorsOf(equipmentId);

        Path temp = null;
        boolean handedOver = false;
        try {
            // Copie : le fichier multipart est effacé à la fin de la requête
            temp = Files.createTempFile("telemetry-", ".csv");
            file.transferTo(temp);
            checkHeader(temp);

            TelemetryBatch batch = new TelemetryBatch();
            batch.setId(UUID.randomUUID());
            batch.setEquipmentId(equipmentId);
            batch.setFileName(fileName);
            batch.setImportedBy(jwt.getSubject());
            batch.setImportedByName(jwt.getClaimAsString("preferred_username"));
            batch.setStatus(BatchStatus.IN_PROGRESS);
            batches.save(batch);

            try {
                worker.run(batch.getId(), temp, sensors);
                handedOver = true;
            } catch (TaskRejectedException e) {
                batches.deleteById(batch.getId());
                throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Trop d'imports en cours, réessayez plus tard.");
            }
            return new ImportResponse(batch.getId(), BatchStatus.IN_PROGRESS);
        } catch (IOException e) {
            throw bad("Le fichier est illisible.");
        } finally {
            if (!handedOver && temp != null) {
                temp.toFile().delete();
            }
        }
    }

    private void checkHeader(Path file) throws IOException {
        try (CSVParser parser = CsvSupport.open(file)) {
            var records = parser.iterator();
            if (!records.hasNext()) {
                throw bad("Le fichier est vide.");
            }
            List<String> headers = records.next().toList().stream().map(h -> h.replace("\uFEFF", "")).toList();
            if (CsvSupport.timeColumn(headers) < 0) {
                throw bad("Aucune colonne d'horodatage (timestamp, time, date ou datetime).");
            }
            if (headers.stream().anyMatch(h -> h.isBlank() || h.length() > 100)
                    || headers.stream().distinct().count() != headers.size()) {
                throw bad("Les en-têtes doivent être uniques, non vides et de 100 caractères au maximum.");
            }
        }
    }

    private ApiException bad(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, message);
    }
}
