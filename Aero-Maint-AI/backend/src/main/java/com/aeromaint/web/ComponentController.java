package com.aeromaint.web;

import com.aeromaint.dto.FleetDtos.*;
import com.aeromaint.service.ComponentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/components")
public class ComponentController {
    private final ComponentService componentService;

    public ComponentController(ComponentService componentService) {
        this.componentService = componentService;
    }

    @GetMapping
    public List<ComponentDto> list(@RequestParam(required = false) Long aircraftId,
                                   @RequestParam(required = false) String category,
                                   @RequestParam(required = false) String search) {
        return componentService.list(aircraftId, category, search);
    }

    @GetMapping("/{id}")
    public ComponentDto get(@PathVariable Long id) {
        return componentService.get(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER','TECHNICIAN')")
    public ResponseEntity<ComponentDto> create(@Valid @RequestBody ComponentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(componentService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER','TECHNICIAN')")
    public ComponentDto update(@PathVariable Long id, @Valid @RequestBody ComponentRequest request) {
        return componentService.update(id, request);
    }

    @PostMapping("/{id}/install")
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER','TECHNICIAN')")
    public ComponentDto install(@PathVariable Long id, @Valid @RequestBody InstallComponentRequest request) {
        return componentService.install(id, request);
    }

    @PostMapping("/{id}/remove")
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER','TECHNICIAN')")
    public ComponentDto remove(@PathVariable Long id, @Valid @RequestBody RemoveComponentRequest request) {
        return componentService.remove(id, request);
    }

    @GetMapping("/{id}/installations")
    public List<InstallationDto> history(@PathVariable Long id) {
        return componentService.history(id);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        componentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
