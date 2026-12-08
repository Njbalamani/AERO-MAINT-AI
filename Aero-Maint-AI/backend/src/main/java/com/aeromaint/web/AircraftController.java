package com.aeromaint.web;

import com.aeromaint.dto.FleetDtos.*;
import com.aeromaint.service.FleetService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Aircraft Fleet")
@RestController
@RequestMapping("/api/aircraft")
public class AircraftController {
    private final FleetService fleetService;

    public AircraftController(FleetService fleetService) {
        this.fleetService = fleetService;
    }

    @GetMapping
    public List<AircraftDto> list(@RequestParam(required = false) String status,
                                  @RequestParam(required = false) String search) {
        return fleetService.listAircraft(status, search);
    }

    @GetMapping("/models")
    public List<AircraftModelDto> models() {
        return fleetService.listModels();
    }

    @PostMapping("/models")
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER')")
    public AircraftModelDto createModel(@Valid @RequestBody AircraftModelRequest request) {
        return fleetService.createModel(request);
    }

    @GetMapping("/{id}")
    public AircraftDto get(@PathVariable Long id) {
        return fleetService.getAircraft(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER')")
    public ResponseEntity<AircraftDto> create(@Valid @RequestBody AircraftRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(fleetService.createAircraft(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER','TECHNICIAN')")
    public AircraftDto update(@PathVariable Long id, @Valid @RequestBody AircraftUpdateRequest request) {
        return fleetService.updateAircraft(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        fleetService.deleteAircraft(id);
        return ResponseEntity.noContent().build();
    }
}
