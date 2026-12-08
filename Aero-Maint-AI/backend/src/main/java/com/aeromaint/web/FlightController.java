package com.aeromaint.web;

import com.aeromaint.dto.FleetDtos.FlightRecordDto;
import com.aeromaint.dto.FleetDtos.FlightRecordRequest;
import com.aeromaint.service.FlightService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/flights")
public class FlightController {
    private final FlightService flightService;

    public FlightController(FlightService flightService) {
        this.flightService = flightService;
    }

    @GetMapping
    public List<FlightRecordDto> list(@RequestParam Long aircraftId) {
        return flightService.listForAircraft(aircraftId);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER','TECHNICIAN')")
    public FlightRecordDto add(@RequestParam Long aircraftId, @Valid @RequestBody FlightRecordRequest request) {
        return flightService.add(aircraftId, request);
    }
}
