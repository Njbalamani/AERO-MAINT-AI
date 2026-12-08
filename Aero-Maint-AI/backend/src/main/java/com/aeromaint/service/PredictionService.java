package com.aeromaint.service;

import com.aeromaint.domain.*;
import com.aeromaint.domain.Enums.AlertSeverity;
import com.aeromaint.domain.Enums.ModelStatus;
import com.aeromaint.domain.Enums.PredictionSeverity;
import com.aeromaint.dto.AiDtos.*;
import com.aeromaint.repository.AircraftComponentRepository;
import com.aeromaint.repository.MaintenancePredictionRepository;
import com.aeromaint.repository.PredictiveMaintenanceModelRepository;
import com.aeromaint.security.SecurityUtils;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class PredictionService {
    private final MaintenancePredictionRepository predictionRepository;
    private final PredictiveMaintenanceModelRepository modelRepository;
    private final AircraftComponentRepository componentRepository;
    private final MlClient mlClient;
    private final AlertService alertService;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;

    public PredictionService(MaintenancePredictionRepository predictionRepository,
                             PredictiveMaintenanceModelRepository modelRepository,
                             AircraftComponentRepository componentRepository, MlClient mlClient,
                             AlertService alertService, AuditService auditService, ObjectMapper objectMapper) {
        this.predictionRepository = predictionRepository;
        this.modelRepository = modelRepository;
        this.componentRepository = componentRepository;
        this.mlClient = mlClient;
        this.alertService = alertService;
        this.auditService = auditService;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public List<PredictionModelDto> listModels() {
        return modelRepository.findAllByOrderByTrainedAtDesc().stream().map(this::mapModel).toList();
    }

    @Transactional(readOnly = true)
    public List<PredictionDto> listPredictions(String severity) {
        Long orgId = SecurityUtils.orgId();
        List<MaintenancePrediction> predictions = severity == null || severity.isBlank()
                ? predictionRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId)
                : predictionRepository.findByOrganizationIdAndSeverityInOrderByCreatedAtDesc(orgId,
                        List.of(PredictionSeverity.valueOf(severity)));
        return predictions.stream().map(this::mapPrediction).toList();
    }

    @Transactional
    public PredictionModelDto train(Map<String, Object> options) {
        JsonNode response = mlClient.train(options == null ? Map.of() : options);
        String name = text(response, "name", "aeromaint-rul");
        String version = text(response, "version", "1.0.0");
        PredictiveMaintenanceModel model = modelRepository.findByNameAndVersion(name, version)
                .orElseGet(PredictiveMaintenanceModel::new);
        model.setName(name);
        model.setVersion(version);
        model.setAlgorithm(text(response, "algorithm", "RandomForest"));
        model.setTarget(text(response, "target", "rul_hours"));
        model.setMetricsJson(json(response.get("metrics")));
        model.setFeatureImportanceJson(json(response.get("featureImportance")));
        model.setDatasetSource(text(response, "datasetSource", "synthetic"));
        model.setNotes(text(response, "notes", null));
        model.setTrainedAt(LocalDateTime.now());
        model.setStatus(ModelStatus.ACTIVE);
        modelRepository.findFirstByStatusOrderByTrainedAtDesc(ModelStatus.ACTIVE)
                .filter(existing -> !Objects.equals(existing.getId(), model.getId()))
                .ifPresent(existing -> {
                    existing.setStatus(ModelStatus.RETIRED);
                    modelRepository.save(existing);
                });
        modelRepository.save(model);
        auditService.record("ML_MODEL_TRAINED", "PredictiveMaintenanceModel", model.getId(),
                "Trained model " + name + " v" + version);
        return mapModel(model);
    }

    @Transactional
    public PredictionResult predict(PredictionRequest request) {
        AircraftComponent component = componentRepository.findByIdAndOrganizationId(request.componentId(), SecurityUtils.orgId())
                .orElseThrow(() -> new NoSuchElementException("Component not found"));
        Map<String, Object> features = new LinkedHashMap<>();
        features.put("operatingHours", request.operatingHours() != null ? request.operatingHours() : component.getOperatingHours());
        features.put("operatingCycles", request.operatingCycles() != null ? request.operatingCycles() : component.getOperatingCycles());
        if (request.engineTempC() != null) features.put("engineTempC", request.engineTempC());
        if (request.vibrationMmS() != null) features.put("vibrationMmS", request.vibrationMmS());
        if (request.pressurePsi() != null) features.put("pressurePsi", request.pressurePsi());
        if (request.fuelFlowKgH() != null) features.put("fuelFlowKgH", request.fuelFlowKgH());
        if (request.n1Percent() != null) features.put("n1Percent", request.n1Percent());
        if (request.n2Percent() != null) features.put("n2Percent", request.n2Percent());
        if (request.oilPressurePsi() != null) features.put("oilPressurePsi", request.oilPressurePsi());

        JsonNode response = mlClient.predict(features);
        Double rul = dbl(response.get("rulHours"));
        Double failureProbability = dbl(response.get("failureProbability"));
        Double anomalyScore = dbl(response.get("anomalyScore"));
        String severityText = text(response, "severity", severityFrom(failureProbability).name());
        PredictionSeverity severity = PredictionSeverity.valueOf(severityText.toUpperCase());
        String recommendedAction = text(response, "recommendedAction", "Review component at next scheduled maintenance.");
        String modelVersion = text(response, "modelVersion", null);
        JsonNode explanationNode = response.get("explanation");
        String explanationJson = json(explanationNode);
        Map<String, Object> explanation = explanationNode == null || explanationNode.isNull()
                ? Map.of() : objectMapper.convertValue(explanationNode, Map.class);

        MaintenancePrediction prediction = new MaintenancePrediction();
        prediction.setOrganization(component.getOrganization());
        prediction.setComponent(component);
        prediction.setAircraft(component.getAircraft());
        prediction.setModel(modelRepository.findFirstByStatusOrderByTrainedAtDesc(ModelStatus.ACTIVE).orElse(null));
        prediction.setRulHours(rul);
        prediction.setFailureProbability(failureProbability);
        prediction.setAnomalyScore(anomalyScore);
        prediction.setSeverity(severity);
        prediction.setRecommendedAction(recommendedAction);
        prediction.setExplanationJson(explanationJson);
        prediction.setModelVersion(modelVersion);
        prediction.setSource("ML_SERVICE");
        predictionRepository.save(prediction);

        if (failureProbability != null) {
            double health = Math.max(0, Math.min(100, Math.round((1 - failureProbability) * 1000) / 10.0));
            if (component.getHealthScore() == null || health < component.getHealthScore()) {
                component.setHealthScore(health);
                componentRepository.save(component);
            }
        }
        if (severity == PredictionSeverity.HIGH || severity == PredictionSeverity.CRITICAL) {
            alertService.create(component.getOrganization(), component.getAircraft(), component, null,
                    "PREDICTIVE_RISK", severity == PredictionSeverity.CRITICAL ? AlertSeverity.CRITICAL : AlertSeverity.WARNING,
                    "Predicted " + severity + " risk for " + component.getPartNumber() + " / " + component.getSerialNumber()
                            + (rul != null ? String.format(" (est. RUL %.1f h)", rul) : ""));
        }
        auditService.record("PREDICTION_CREATED", "MaintenancePrediction", prediction.getId(),
                "Prediction for component " + component.getSerialNumber());
        return new PredictionResult(rul, failureProbability, anomalyScore, severity.name(), recommendedAction,
                explanation, modelVersion);
    }

    @Transactional(readOnly = true)
    public MlServiceHealth mlHealth() {
        try {
            JsonNode node = mlClient.health();
            JsonNode active = node.get("activeModel");
            return new MlServiceHealth(true, text(node, "version", "unknown"),
                    active == null ? null : text(active, "name", null),
                    active == null ? null : text(active, "version", null),
                    text(node, "status", "ok"));
        } catch (IllegalStateException ex) {
            return new MlServiceHealth(false, null, null, null, ex.getMessage());
        }
    }

    private PredictionSeverity severityFrom(Double p) {
        if (p == null) return PredictionSeverity.LOW;
        if (p >= 0.75) return PredictionSeverity.CRITICAL;
        if (p >= 0.5) return PredictionSeverity.HIGH;
        if (p >= 0.25) return PredictionSeverity.MEDIUM;
        return PredictionSeverity.LOW;
    }

    private String json(JsonNode node) {
        if (node == null || node.isNull()) return null;
        try {
            return objectMapper.writeValueAsString(node);
        } catch (Exception ex) {
            return node.toString();
        }
    }

    private String text(JsonNode node, String field, String fallback) {
        if (node == null) return fallback;
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? fallback : value.asText(fallback);
    }

    private Double dbl(JsonNode node) {
        return node == null || node.isNull() || !node.isNumber() ? null : node.asDouble();
    }

    private PredictionModelDto mapModel(PredictiveMaintenanceModel m) {
        return new PredictionModelDto(m.getId(), m.getName(), m.getVersion(), m.getAlgorithm(), m.getTarget(),
                m.getMetricsJson(), m.getFeatureImportanceJson(), m.getStatus().name(), m.getTrainedAt(),
                m.getDatasetSource(), m.getNotes());
    }

    private PredictionDto mapPrediction(MaintenancePrediction p) {
        AircraftComponent c = p.getComponent();
        return new PredictionDto(p.getId(), c == null ? null : c.getId(),
                c == null ? null : c.getSerialNumber(), c == null ? null : c.getName(),
                p.getAircraft() == null ? null : p.getAircraft().getId(),
                p.getAircraft() == null ? null : p.getAircraft().getRegistration(),
                p.getModel() == null ? null : p.getModel().getId(), p.getModelVersion(),
                p.getRulHours(), p.getFailureProbability(), p.getAnomalyScore(), p.getSeverity().name(),
                p.getRecommendedAction(), p.getExplanationJson(), p.getSource(), p.getCreatedAt());
    }
}
