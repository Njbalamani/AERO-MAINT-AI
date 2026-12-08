package com.aeromaint.web;

import com.aeromaint.dto.MaintenanceDtos.InspectionCompleteRequest;
import com.aeromaint.dto.MaintenanceDtos.InspectionDto;
import com.aeromaint.dto.MaintenanceDtos.InspectionRequest;
import com.aeromaint.service.InspectionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inspections")
public class InspectionController {
    private final InspectionService inspectionService;

    public InspectionController(InspectionService inspectionService) {
        this.inspectionService = inspectionService;
    }

    @GetMapping
    public List<InspectionDto> list(@RequestParam(required = false) Long aircraftId,
                                    @RequestParam(required = false) String status) {
        return inspectionService.list(aircraftId, status);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER','INSPECTOR','TECHNICIAN')")
    public ResponseEntity<InspectionDto> create(@Valid @RequestBody InspectionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inspectionService.create(request));
    }

    @PostMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER','INSPECTOR')")
    public InspectionDto complete(@PathVariable Long id, @Valid @RequestBody InspectionCompleteRequest request) {
        return inspectionService.complete(id, request);
    }

    @PostMapping("/{id}/defer")
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER','INSPECTOR')")
    public InspectionDto defer(@PathVariable Long id) {
        return inspectionService.defer(id);
    }
}
