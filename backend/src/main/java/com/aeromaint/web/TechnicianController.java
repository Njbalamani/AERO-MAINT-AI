package com.aeromaint.web;

import com.aeromaint.dto.MaintenanceDtos.TechnicianDto;
import com.aeromaint.dto.MaintenanceDtos.TechnicianRequest;
import com.aeromaint.service.TechnicianService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/technicians")
public class TechnicianController {
    private final TechnicianService technicianService;

    public TechnicianController(TechnicianService technicianService) {
        this.technicianService = technicianService;
    }

    @GetMapping
    public List<TechnicianDto> list() {
        return technicianService.list();
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER')")
    public ResponseEntity<TechnicianDto> create(@Valid @RequestBody TechnicianRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(technicianService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER')")
    public TechnicianDto update(@PathVariable Long id, @Valid @RequestBody TechnicianRequest request) {
        return technicianService.update(id, request);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER')")
    public TechnicianDto setStatus(@PathVariable Long id, @RequestParam boolean active) {
        return technicianService.setActive(id, active);
    }
}
