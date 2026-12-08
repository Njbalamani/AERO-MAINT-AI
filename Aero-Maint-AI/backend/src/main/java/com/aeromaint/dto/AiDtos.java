package com.aeromaint.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.Map;

public final class AiDtos {
    private AiDtos() {}

    public record PredictionModelDto(
            Long id, String name, String version, String algorithm, String target,
            String metricsJson, String featureImportanceJson, String status,
            LocalDateTime trainedAt, String datasetSource, String notes) {}

    public record PredictionDto(
            Long id, Long componentId, String componentSerial, String componentName,
            Long aircraftId, String aircraftRegistration, Long modelId, String modelVersion,
            Double rulHours, Double failureProbability, Double anomalyScore, String severity,
            String recommendedAction, String explanationJson, String source, LocalDateTime createdAt) {}

    public record PredictionRequest(
            @NotNull Long componentId,
            Double operatingHours,
            Double operatingCycles,
            Double engineTempC,
            Double vibrationMmS,
            Double pressurePsi,
            Double fuelFlowKgH,
            Double n1Percent,
            Double n2Percent,
            Double oilPressurePsi) {}

    public record PredictionResult(
            Double rulHours, Double failureProbability, Double anomalyScore,
            String severity, String recommendedAction, Map<String, Object> explanation,
            String modelVersion) {}

    public record AlertDto(
            Long id, String type, String severity, String status, String message,
            Long aircraftId, String aircraftRegistration, Long componentId, Long workOrderId,
            LocalDateTime createdAt, LocalDateTime acknowledgedAt, LocalDateTime resolvedAt) {}

    public record MlServiceHealth(
            boolean reachable, String mlServiceVersion, String activeModelName,
            String activeModelVersion, String message) {}
}
