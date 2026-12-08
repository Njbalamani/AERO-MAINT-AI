package com.aeromaint.web;

import com.aeromaint.dto.AiDtos.AlertDto;
import com.aeromaint.service.AlertService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {
    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping
    public List<AlertDto> list(@RequestParam(required = false) String status,
                               @RequestParam(required = false) String severity) {
        return alertService.list(status, severity);
    }

    @PostMapping("/{id}/acknowledge")
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER','TECHNICIAN','INSPECTOR')")
    public AlertDto acknowledge(@PathVariable Long id) {
        return alertService.acknowledge(id);
    }

    @PostMapping("/{id}/resolve")
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER','INSPECTOR')")
    public AlertDto resolve(@PathVariable Long id) {
        return alertService.resolve(id);
    }
}
