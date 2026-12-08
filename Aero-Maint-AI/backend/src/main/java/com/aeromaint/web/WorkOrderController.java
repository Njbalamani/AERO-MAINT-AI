package com.aeromaint.web;

import com.aeromaint.dto.MaintenanceDtos.*;
import com.aeromaint.service.WorkOrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/work-orders")
public class WorkOrderController {
    private final WorkOrderService workOrderService;

    public WorkOrderController(WorkOrderService workOrderService) {
        this.workOrderService = workOrderService;
    }

    @GetMapping
    public List<WorkOrderDto> list(@RequestParam(required = false) Long aircraftId,
                                   @RequestParam(required = false) String status,
                                   @RequestParam(required = false) String priority,
                                   @RequestParam(required = false) String search) {
        return workOrderService.list(aircraftId, status, priority, search);
    }

    @GetMapping("/{id}")
    public WorkOrderDto get(@PathVariable Long id) {
        return workOrderService.get(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER','TECHNICIAN','INSPECTOR')")
    public ResponseEntity<WorkOrderDto> create(@Valid @RequestBody WorkOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workOrderService.create(request, false));
    }

    @PostMapping("/from-schedule/{scheduleId}")
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER','TECHNICIAN')")
    public ResponseEntity<WorkOrderDto> fromSchedule(@PathVariable Long scheduleId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workOrderService.createFromSchedule(scheduleId));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER','TECHNICIAN','INSPECTOR')")
    public WorkOrderDto update(@PathVariable Long id, @Valid @RequestBody WorkOrderUpdateRequest request) {
        return workOrderService.update(id, request);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER','TECHNICIAN','INSPECTOR')")
    public WorkOrderDto updateStatus(@PathVariable Long id, @Valid @RequestBody WorkOrderStatusRequest request) {
        return workOrderService.updateStatus(id, request);
    }

    @PatchMapping("/{id}/tasks/{taskId}")
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER','TECHNICIAN','INSPECTOR')")
    public WorkOrderTaskDto toggleTask(@PathVariable Long id, @PathVariable Long taskId,
                                       @RequestParam boolean completed) {
        return workOrderService.toggleTask(id, taskId, completed);
    }
}
