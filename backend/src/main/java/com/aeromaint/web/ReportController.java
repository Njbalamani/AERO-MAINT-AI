package com.aeromaint.web;

import com.aeromaint.security.SecurityUtils;
import com.aeromaint.repository.*;
import com.aeromaint.domain.*;
import com.aeromaint.domain.Enums.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final AircraftRepository aircraftRepository;
    private final WorkOrderRepository workOrderRepository;
    private final MaintenancePredictionRepository predictionRepository;
    private final SparePartRepository partRepository;

    public ReportController(AircraftRepository aircraftRepository, WorkOrderRepository workOrderRepository,
                            MaintenancePredictionRepository predictionRepository, SparePartRepository partRepository) {
        this.aircraftRepository = aircraftRepository;
        this.workOrderRepository = workOrderRepository;
        this.predictionRepository = predictionRepository;
        this.partRepository = partRepository;
    }

    @GetMapping(value = "/fleet.csv", produces = "text/csv")
    public ResponseEntity<byte[]> fleetCsv() {
        Long orgId = SecurityUtils.orgId();
        List<Aircraft> list = aircraftRepository.findByOrganizationIdOrderByRegistrationAsc(orgId);
        StringBuilder sb = new StringBuilder();
        sb.append("registration,serial,model,status,flight_hours,flight_cycles,base_location,next_due_date\n");
        for (Aircraft a : list) {
            sb.append(csv(a.getRegistration())).append(',')
              .append(csv(a.getSerialNumber())).append(',')
              .append(csv(a.getModel().getManufacturer() + " " + a.getModel().getModelName())).append(',')
              .append(csv(a.getStatus().name())).append(',')
              .append(a.getFlightHours()).append(',')
              .append(a.getFlightCycles()).append(',')
              .append(csv(a.getBaseLocation())).append(',')
              .append(a.getNextDueDate() == null ? "" : a.getNextDueDate()).append('\n');
        }
        return csvFile("fleet-report-" + LocalDate.now() + ".csv", sb.toString());
    }

    @GetMapping(value = "/work-orders.csv", produces = "text/csv")
    public ResponseEntity<byte[]> workOrdersCsv() {
        Long orgId = SecurityUtils.orgId();
        List<WorkOrder> list = workOrderRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId);
        StringBuilder sb = new StringBuilder();
        sb.append("work_order,aircraft,title,type,priority,status,due_date,created_at,completed_at,labor_cost,parts_cost\n");
        for (WorkOrder w : list) {
            sb.append(csv(w.getWorkOrderNumber())).append(',')
              .append(csv(w.getAircraft().getRegistration())).append(',')
              .append(csv(w.getTitle())).append(',')
              .append(csv(w.getType().name())).append(',')
              .append(csv(w.getPriority().name())).append(',')
              .append(csv(w.getStatus().name())).append(',')
              .append(w.getDueDate() == null ? "" : w.getDueDate()).append(',')
              .append(w.getCreatedAt() == null ? "" : w.getCreatedAt()).append(',')
              .append(w.getCompletedAt() == null ? "" : w.getCompletedAt()).append(',')
              .append(w.getLaborCost() == null ? "" : w.getLaborCost()).append(',')
              .append(w.getPartsCost() == null ? "" : w.getPartsCost()).append('\n');
        }
        return csvFile("work-orders-report-" + LocalDate.now() + ".csv", sb.toString());
    }

    @GetMapping(value = "/predictions.csv", produces = "text/csv")
    public ResponseEntity<byte[]> predictionsCsv() {
        Long orgId = SecurityUtils.orgId();
        List<MaintenancePrediction> list = predictionRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId);
        StringBuilder sb = new StringBuilder();
        sb.append("id,aircraft,component,rul_hours,severity,failure_probability,anomaly_score,source,model_version,created_at\n");
        for (MaintenancePrediction p : list) {
            sb.append(p.getId()).append(',')
              .append(csv(p.getAircraft() == null ? "" : p.getAircraft().getRegistration())).append(',')
              .append(csv(p.getComponent() == null ? "" : p.getComponent().getPartNumber())).append(',')
              .append(p.getRulHours() == null ? "" : p.getRulHours()).append(',')
              .append(csv(p.getSeverity().name())).append(',')
              .append(p.getFailureProbability() == null ? "" : p.getFailureProbability()).append(',')
              .append(p.getAnomalyScore() == null ? "" : p.getAnomalyScore()).append(',')
              .append(csv(p.getSource())).append(',')
              .append(csv(p.getModelVersion())).append(',')
              .append(p.getCreatedAt() == null ? "" : p.getCreatedAt()).append('\n');
        }
        return csvFile("predictions-report-" + LocalDate.now() + ".csv", sb.toString());
    }

    @GetMapping(value = "/inventory.csv", produces = "text/csv")
    public ResponseEntity<byte[]> inventoryCsv() {
        Long orgId = SecurityUtils.orgId();
        List<SparePart> list = partRepository.findByOrganizationIdOrderByPartNumberAsc(orgId);
        StringBuilder sb = new StringBuilder();
        sb.append("part_number,name,category,location,stock,min_stock,unit_cost,status,below_minimum\n");
        for (SparePart p : list) {
            boolean below = p.getMinimumStock() != null && p.getQuantityOnHand() <= p.getMinimumStock();
            sb.append(csv(p.getPartNumber())).append(',')
              .append(csv(p.getName())).append(',')
              .append(csv(p.getCategory().name())).append(',')
              .append(csv(p.getLocation())).append(',')
              .append(p.getQuantityOnHand()).append(',')
              .append(p.getMinimumStock() == null ? "" : p.getMinimumStock()).append(',')
              .append(p.getUnitCost() == null ? "" : p.getUnitCost()).append(',')
              .append(csv(p.getStatus().name())).append(',')
              .append(below).append('\n');
        }
        return csvFile("inventory-report-" + LocalDate.now() + ".csv", sb.toString());
    }

    private ResponseEntity<byte[]> csvFile(String name, String content) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + name + "\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(content.getBytes(StandardCharsets.UTF_8));
    }

    private String csv(String v) {
        if (v == null) return "";
        String s = v.replace("\"", "\"\"");
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) return "\"" + s + "\"";
        return s;
    }
}
