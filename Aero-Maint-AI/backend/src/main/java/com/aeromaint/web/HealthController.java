package com.aeromaint.web;

import com.aeromaint.dto.FleetDtos.AircraftHealthDto;
import com.aeromaint.dto.FleetDtos.HealthReadingDto;
import com.aeromaint.dto.FleetDtos.HealthReadingRequest;
import com.aeromaint.service.HealthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/health")
public class HealthController {
    private final HealthService healthService;

    public HealthController(HealthService healthService) {
        this.healthService = healthService;
    }

    @GetMapping("/aircraft/{aircraftId}")
    public List<HealthReadingDto> readings(@PathVariable Long aircraftId,
                                           @RequestParam(required = false) Integer limit) {
        return healthService.listForAircraft(aircraftId, limit);
    }

    @GetMapping("/aircraft/{aircraftId}/summary")
    public AircraftHealthDto summary(@PathVariable Long aircraftId) {
        return healthService.summary(aircraftId);
    }

    @GetMapping("/recent")
    public List<HealthReadingDto> recent() {
        return healthService.recent();
    }

    @PostMapping("/readings")
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER','TECHNICIAN','INSPECTOR')")
    public ResponseEntity<HealthReadingDto> add(@Valid @RequestBody HealthReadingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(healthService.add(request));
    }
}
