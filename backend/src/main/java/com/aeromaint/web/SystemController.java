package com.aeromaint.web;

import com.aeromaint.dto.AiDtos.MlServiceHealth;
import com.aeromaint.security.SecurityUtils;
import com.aeromaint.service.PredictionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/system")
public class SystemController {
    private final PredictionService predictionService;

    public SystemController(PredictionService predictionService) {
        this.predictionService = predictionService;
    }

    @GetMapping("/info")
    public Map<String, Object> info() {
        MlServiceHealth ml = predictionService.mlHealth();
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("application", "AeroMaint AI");
        info.put("version", "1.0.0");
        info.put("serverTime", LocalDateTime.now());
        info.put("signedInAs", SecurityUtils.username());
        info.put("role", SecurityUtils.requirePrincipal().getRole().name());
        info.put("organizationId", SecurityUtils.orgId());
        info.put("mlService", ml);
        info.put("disclaimer",
                "AeroMaint AI is a maintenance decision-support platform. It does not authorize airworthiness, "
                + "does not replace certified maintenance personnel, and does not issue regulatory certification.");
        info.put("dataDisclaimer",
                "Development data is clearly labelled SIMULATED or IMPORTED. Real sensor integration requires a "
                + "certified data source and is not part of this build.");
        return info;
    }
}
