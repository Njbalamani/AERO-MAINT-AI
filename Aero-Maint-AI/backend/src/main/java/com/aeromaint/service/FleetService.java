package com.aeromaint.service;

import com.aeromaint.domain.*;
import com.aeromaint.domain.Enums.AircraftStatus;
import com.aeromaint.domain.Enums.WorkOrderStatus;
import com.aeromaint.dto.FleetDtos.*;
import com.aeromaint.repository.*;
import com.aeromaint.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class FleetService {
    private static final EnumSet<WorkOrderStatus> OPEN_STATUSES = EnumSet.of(
            WorkOrderStatus.OPEN, WorkOrderStatus.ASSIGNED, WorkOrderStatus.IN_PROGRESS,
            WorkOrderStatus.ON_HOLD, WorkOrderStatus.AWAITING_APPROVAL);

    private final AircraftRepository aircraftRepository;
    private final AircraftModelRepository modelRepository;
    private final AircraftComponentRepository componentRepository;
    private final WorkOrderRepository workOrderRepository;
    private final OrganizationRepository organizationRepository;
    private final AuditService auditService;

    public FleetService(AircraftRepository aircraftRepository, AircraftModelRepository modelRepository,
                        AircraftComponentRepository componentRepository, WorkOrderRepository workOrderRepository,
                        OrganizationRepository organizationRepository, AuditService auditService) {
        this.aircraftRepository = aircraftRepository;
        this.modelRepository = modelRepository;
        this.componentRepository = componentRepository;
        this.workOrderRepository = workOrderRepository;
        this.organizationRepository = organizationRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<AircraftModelDto> listModels() {
        return modelRepository.findAllByOrderByManufacturerAscModelNameAsc().stream().map(this::mapModel).toList();
    }

    @Transactional
    public AircraftModelDto createModel(AircraftModelRequest request) {
        AircraftModel model = new AircraftModel();
        model.setManufacturer(request.manufacturer());
        model.setModelName(request.modelName());
        model.setVariant(request.variant());
        model.setEngineType(request.engineType());
        model.setMaxFlightHours(request.maxFlightHours());
        model.setMaxFlightCycles(request.maxFlightCycles());
        model.setTypicalSeats(request.typicalSeats());
        modelRepository.save(model);
        auditService.record("AIRCRAFT_MODEL_CREATE", "AircraftModel", model.getId(), model.getManufacturer() + " " + model.getModelName());
        return mapModel(model);
    }

    @Transactional(readOnly = true)
    public List<AircraftDto> listAircraft(String status, String search) {
        Long orgId = SecurityUtils.orgId();
        AircraftStatus statusFilter = status != null && !status.isBlank() ? AircraftStatus.valueOf(status) : null;
        String term = search == null ? "" : search.trim().toLowerCase();
        return aircraftRepository.findByOrganizationIdOrderByRegistrationAsc(orgId).stream()
                .filter(a -> statusFilter == null || a.getStatus() == statusFilter)
                .filter(a -> term.isEmpty()
                        || a.getRegistration().toLowerCase().contains(term)
                        || a.getSerialNumber().toLowerCase().contains(term)
                        || (a.getFleetName() != null && a.getFleetName().toLowerCase().contains(term)))
                .map(this::mapAircraft)
                .toList();
    }

    @Transactional(readOnly = true)
    public AircraftDto getAircraft(Long id) {
        return mapAircraft(loadAircraft(id));
    }

    @Transactional
    public AircraftDto createAircraft(AircraftRequest request) {
        Long orgId = SecurityUtils.orgId();
        if (aircraftRepository.findByRegistration(request.registration().trim().toUpperCase()).isPresent()) {
            throw new IllegalArgumentException("An aircraft with this registration already exists");
        }
        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new NoSuchElementException("Organization not found"));
        AircraftModel model = modelRepository.findById(request.modelId())
                .orElseThrow(() -> new NoSuchElementException("Aircraft model not found"));
        Aircraft aircraft = new Aircraft();
        aircraft.setOrganization(org);
        aircraft.setModel(model);
        aircraft.setRegistration(request.registration().trim().toUpperCase());
        aircraft.setSerialNumber(request.serialNumber());
        aircraft.setFleetName(request.fleetName());
        aircraft.setStatus(request.status() == null ? AircraftStatus.IN_SERVICE : AircraftStatus.valueOf(request.status()));
        aircraft.setFlightHours(request.flightHours() == null ? 0.0 : request.flightHours());
        aircraft.setFlightCycles(request.flightCycles() == null ? 0L : request.flightCycles());
        aircraft.setYearManufactured(request.yearManufactured());
        aircraft.setBaseLocation(request.baseLocation());
        aircraftRepository.save(aircraft);
        auditService.record("AIRCRAFT_CREATE", "Aircraft", aircraft.getId(), "Registered " + aircraft.getRegistration());
        return mapAircraft(aircraft);
    }

    @Transactional
    public AircraftDto updateAircraft(Long id, AircraftUpdateRequest request) {
        Aircraft aircraft = loadAircraft(id);
        if (request.fleetName() != null) aircraft.setFleetName(request.fleetName());
        if (request.status() != null) aircraft.setStatus(AircraftStatus.valueOf(request.status()));
        if (request.yearManufactured() != null) aircraft.setYearManufactured(request.yearManufactured());
        if (request.baseLocation() != null) aircraft.setBaseLocation(request.baseLocation());
        if (request.nextDueDate() != null) aircraft.setNextDueDate(request.nextDueDate());
        aircraftRepository.save(aircraft);
        auditService.record("AIRCRAFT_UPDATE", "Aircraft", id, "Updated " + aircraft.getRegistration());
        return mapAircraft(aircraft);
    }

    @Transactional
    public void deleteAircraft(Long id) {
        Aircraft aircraft = loadAircraft(id);
        long components = componentRepository.countByAircraftId(id);
        long workOrders = workOrderRepository.countByAircraftIdAndStatusIn(id, OPEN_STATUSES);
        if (components > 0 || workOrders > 0) {
            throw new IllegalStateException("Cannot delete aircraft with installed components or open work orders. Retire it instead.");
        }
        aircraftRepository.delete(aircraft);
        auditService.record("AIRCRAFT_DELETE", "Aircraft", id, "Deleted " + aircraft.getRegistration());
    }

    @Transactional(readOnly = true)
    public Aircraft loadAircraft(Long id) {
        return aircraftRepository.findByIdAndOrganizationId(id, SecurityUtils.orgId())
                .orElseThrow(() -> new NoSuchElementException("Aircraft not found"));
    }

    public AircraftModelDto mapModel(AircraftModel m) {
        return new AircraftModelDto(m.getId(), m.getManufacturer(), m.getModelName(), m.getVariant(),
                m.getEngineType(), m.getMaxFlightHours(), m.getMaxFlightCycles(), m.getTypicalSeats());
    }

    public AircraftDto mapAircraft(Aircraft a) {
        List<AircraftComponent> components = componentRepository.findByAircraftId(a.getId());
        java.util.OptionalDouble avg = components.stream().map(AircraftComponent::getHealthScore)
                .filter(java.util.Objects::nonNull)
                .mapToDouble(Double::doubleValue).average();
        Double health = avg.isPresent() ? avg.getAsDouble() : null;
        long open = workOrderRepository.countByAircraftIdAndStatusIn(a.getId(), OPEN_STATUSES);
        return new AircraftDto(a.getId(), a.getRegistration(), a.getSerialNumber(), a.getFleetName(),
                a.getStatus().name(), a.getFlightHours(), a.getFlightCycles(), a.getYearManufactured(),
                a.getLastMaintenanceDate(), a.getNextDueDate(), a.getBaseLocation(),
                mapModel(a.getModel()), open, components.size(), health);
    }
}
