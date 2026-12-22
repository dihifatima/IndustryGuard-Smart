package ma.emsi.industryguard.telemetry_service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record HistoryPoint(Instant measuredAt, Double valueNum, String valueText,
                           Double avg, Double min, Double max) {}
