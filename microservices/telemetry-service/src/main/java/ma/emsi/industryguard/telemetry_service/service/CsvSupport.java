package ma.emsi.industryguard.telemetry_service.service;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;

final class CsvSupport {

    private static final Set<String> TIME_HEADERS = Set.of("timestamp", "time", "date", "datetime");

    private CsvSupport() {}

    /** Ouvre le fichier en flux, avec détection du séparateur. */
    static CSVParser open(Path file) throws IOException {
        char delimiter;
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String first = reader.readLine();
            if (first == null) {
                throw new IOException("Fichier vide");
            }
            delimiter = first.chars().filter(c -> c == ';').count() > first.chars().filter(c -> c == ',').count()
                    ? ';' : ',';
        }
        CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter(delimiter).setTrim(true).build();
        return CSVParser.parse(Files.newBufferedReader(file, StandardCharsets.UTF_8), format);
    }

    static int timeColumn(List<String> headers) {
        for (int i = 0; i < headers.size(); i++) {
            if (TIME_HEADERS.contains(headers.get(i).toLowerCase())) {
                return i;
            }
        }
        return -1;
    }

    /** ISO-8601 ; sans fuseau, l'heure est considérée en UTC. */
    static Instant parseTime(String value) {
        String iso = value.replace(' ', 'T');
        if (iso.length() == 10) {
            return LocalDate.parse(iso).atStartOfDay(ZoneOffset.UTC).toInstant();
        }
        var parsed = DateTimeFormatter.ISO_DATE_TIME.parseBest(iso, OffsetDateTime::from, LocalDateTime::from);
        return parsed instanceof OffsetDateTime o ? o.toInstant()
                : ((LocalDateTime) parsed).toInstant(ZoneOffset.UTC);
    }

    static double parseNumber(String value) {
        double number = Double.parseDouble(value);
        if (!Double.isFinite(number)) {
            throw new NumberFormatException(value);
        }
        return number;
    }
}
