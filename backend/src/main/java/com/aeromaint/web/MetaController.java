package com.aeromaint.web;

import com.aeromaint.domain.Enums.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/meta")
public class MetaController {

    @GetMapping("/enums")
    public Map<String, Object> enums() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("roles", names(Role.values()));
        m.put("aircraftStatuses", names(AircraftStatus.values()));
        m.put("workOrderStatuses", names(WorkOrderStatus.values()));
        m.put("workOrderTypes", names(WorkOrderType.values()));
        m.put("workOrderPriorities", names(WorkOrderPriority.values()));
        m.put("inspectionStatuses", names(InspectionStatus.values()));
        m.put("inspectionResults", names(InspectionResult.values()));
        m.put("alertSeverities", names(AlertSeverity.values()));
        m.put("alertStatuses", names(AlertStatus.values()));
        m.put("predictionSeverities", names(PredictionSeverity.values()));
        m.put("componentStatuses", names(ComponentStatus.values()));
        m.put("componentCategories", names(ComponentCategory.values()));
        m.put("partCategories", names(PartCategory.values()));
        return m;
    }

    private Object names(Enum<?>[] values) {
        return Arrays.stream(values).map(Enum::name).toList();
    }
}
