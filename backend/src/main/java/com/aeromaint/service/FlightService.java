package com.aeromaint.service;

import com.aeromaint.domain.Aircraft;
import com.aeromaint.domain.AircraftComponent;
import com.aeromaint.domain.FlightRecord;
import com.aeromaint.dto.FleetDtos.FlightRecordDto;
import com.aeromaint.dto.FleetDtos.FlightRecordRequest;
import com.aeromaint.repository.AircraftComponentRepository;
import com.aeromaint.repository.AircraftRepository;
import com.aeromaint.repository.FlightRecordRepository;
import com.aeromaint.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class FlightService {
    private final FlightRecordRepository flightRecordRepository;
    private final AircraftRepository aircraftRepository;
    private final AircraftComponentRepository componentRepository;
    private final ComponentService componentService;
    private final AuditService auditService;

    public FlightService(FlightRecordRepository flightRecordRepository, AircraftRepository aircraftRepository,
                         AircraftComponentRepository componentRepository, ComponentService componentService,
                         AuditService auditService) {
        this.flightRecordRepository = flightRecordRepository;
        this.aircraftRepository = aircraftRepository;
        this.componentRepository = componentRepository;
        this.componentService = componentService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<FlightRecordDto> listForAircraft(Long aircraftId) {
        Aircraft aircraft = loadAircraft(aircraftId);
        return flightRecordRepository.findByAircraftIdOrderByFlightDateDesc(aircraft.getId()).stream()
                .map(this::map).toList();
    }

    @Transactional
    public FlightRecordDto add(Long aircraftId, FlightRecordRequest request) {
        Aircraft aircraft = loadAircraft(aircraftId);
        double hours = request.flightHours() == null ? 0.0 : request.flightHours();
        long cycles = request.flightCycles() == null ? 0L : request.flightCycles();
        FlightRecord record = new FlightRecord();
        record.setAircraft(aircraft);
        record.setFlightDate(request.flightDate());
        record.setFlightHours(hours);
        record.setFlightCycles(cycles);
        record.setDepartureAirport(request.departureAirport());
        record.setArrivalAirport(request.arrivalAirport());
        record.setFuelUsedKg(request.fuelUsedKg());
        record.setNotes(request.notes());
        flightRecordRepository.save(record);

        aircraft.setFlightHours(aircraft.getFlightHours() + hours);
        aircraft.setFlightCycles(aircraft.getFlightCycles() + cycles);
        aircraftRepository.save(aircraft);

        for (AircraftComponent component : componentRepository.findByAircraftId(aircraft.getId())) {
            component.setOperatingHours(component.getOperatingHours() + hours);
            component.setOperatingCycles(component.getOperatingCycles() + cycles);
            component.setHealthScore(componentService.computeHealth(component));
            componentRepository.save(component);
        }
        auditService.record("FLIGHT_RECORD_ADD", "Aircraft", aircraft.getId(),
                "Logged " + hours + "h / " + cycles + " cycles for " + aircraft.getRegistration());
        return map(record);
    }

    private Aircraft loadAircraft(Long aircraftId) {
        return aircraftRepository.findByIdAndOrganizationId(aircraftId, SecurityUtils.orgId())
                .orElseThrow(() -> new NoSuchElementException("Aircraft not found"));
    }

    private FlightRecordDto map(FlightRecord f) {
        return new FlightRecordDto(f.getId(), f.getAircraft().getId(), f.getFlightDate(), f.getFlightHours(),
                f.getFlightCycles(), f.getDepartureAirport(), f.getArrivalAirport(), f.getFuelUsedKg(), f.getNotes());
    }
}
