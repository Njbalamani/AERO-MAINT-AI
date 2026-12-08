package com.aeromaint.web;

import com.aeromaint.dto.AiDtos.*;
import com.aeromaint.service.PredictionService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/predictions")
public class PredictionController {
    private final PredictionService predictionService;

    public PredictionController(PredictionService predictionService) {
        this.predictionService = predictionService;
    }

    @GetMapping
    public List<PredictionDto> list(@RequestParam(required = false) String severity) {
        return predictionService.listPredictions(severity);
    }

    @PostMapping("/predict")
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER','TECHNICIAN','INSPECTOR')")
    public PredictionResult predict(@Valid @RequestBody PredictionRequest request) {
        return predictionService.predict(request);
    }

    @GetMapping("/models")
    public List<PredictionModelDto> models() {
        return predictionService.listModels();
    }

    @PostMapping("/train")
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER')")
    public PredictionModelDto train(@RequestBody(required = false) Map<String, Object> options) {
        return predictionService.train(options);
    }

    @GetMapping("/ml-health")
    public MlServiceHealth mlHealth() {
        return predictionService.mlHealth();
    }
}
