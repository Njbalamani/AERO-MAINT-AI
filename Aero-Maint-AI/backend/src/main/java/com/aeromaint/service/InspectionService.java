package com.aeromaint.service;

import com.aeromaint.domain.*;
import com.aeromaint.domain.Enums.AlertSeverity;
import com.aeromaint.domain.Enums.InspectionStatus;
import com.aeromaint.dto.MaintenanceDtos.InspectionCompleteRequest;
import com.aeromaint.dto.MaintenanceDtos.InspectionDto;
import com.aeromaint.dto.MaintenanceDtos.InspectionRequest;
import com.aeromaint.repository.*;
import com.aeromaint.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class InspectionService {
    private final InspectionRepository inspectionRepository;
    private final AircraftRepository aircraftRepository;
    private final WorkOrderRepository workOrderRepository;
    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final AlertService alertService;
    private final AuditService auditService;

    public InspectionService(InspectionRepository inspectionRepository, AircraftRepository aircraftRepository,
                             WorkOrderRepository workOrderRepository, UserRepository userRepository,
                             OrganizationRepository organizationRepository, AlertService alertService,
                             AuditService auditService) {
        this.inspectionRepository = inspectionRepository;
        this.aircraftRepository = aircraftRepository;
        this.workOrderRepository = workOrderRepository;
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.alertService = alertService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<InspectionDto> list(Long aircraftId, String status) {
        Long orgId = SecurityUtils.orgId();
        List<Inspection> inspections = aircraftId != null
                ? inspectionRepository.findByOrganizationIdAndAircraftIdOrderByScheduledDateDesc(orgId, aircraftId)
                : inspectionRepository.findByOrganizationIdOrderByScheduledDateAsc(orgId);
        InspectionStatus filter = status != null && !status.isBlank() ? InspectionStatus.valueOf(status) : null;
        return inspections.stream()
                .filter(i -> filter == null || resolvedStatus(i) == filter)
                .map(this::map).toList();
    }

    @Transactional
    public InspectionDto create(InspectionRequest request) {
        Organization org = organizationRepository.findById(SecurityUtils.orgId())
                .orElseThrow(() -> new NoSuchElementException("Organization not found"));
        Aircraft aircraft = aircraftRepository.findByIdAndOrganizationId(request.aircraftId(), SecurityUtils.orgId())
                .orElseThrow(() -> new NoSuchElementException("Aircraft not found"));
        Inspection inspection = new Inspection();
        inspection.setOrganization(org);
        inspection.setAircraft(aircraft);
        if (request.workOrderId() != null) {
            inspection.setWorkOrder(workOrderRepository.findByIdAndOrganizationId(request.workOrderId(), SecurityUtils.orgId())
                    .orElseThrow(() -> new NoSuchElementException("Work order not found")));
        }
        if (request.inspectorId() != null) {
            inspection.setInspector(userRepository.findById(request.inspectorId())
                    .filter(u -> u.getOrganization().getId().equals(SecurityUtils.orgId()))
                    .orElseThrow(() -> new NoSuchElementException("Inspector not found")));
        }
        inspection.setInspectionType(request.inspectionType());
        inspection.setScheduledDate(request.scheduledDate());
        inspection.setStatus(request.scheduledDate().isBefore(LocalDate.now()) ? InspectionStatus.OVERDUE : InspectionStatus.SCHEDULED);
        inspectionRepository.save(inspection);
        auditService.record("INSPECTION_CREATE", "Inspection", inspection.getId(), inspection.getInspectionType());
        return map(inspection);
    }

    @Transactional
    public InspectionDto complete(Long id, InspectionCompleteRequest request) {
        Inspection inspection = load(id);
        inspection.setCompletedDate(LocalDate.now());
        inspection.setResult(request.result().toUpperCase());
        inspection.setFindings(request.findings());
        inspection.setStatus("FAILED".equalsIgnoreCase(request.result()) ? InspectionStatus.FAILED : InspectionStatus.PASSED);
        inspectionRepository.save(inspection);
        if (inspection.getStatus() == InspectionStatus.FAILED) {
            alertService.create(inspection.getOrganization(), inspection.getAircraft(), null, inspection.getWorkOrder(),
                    "INSPECTION_FAILED", AlertSeverity.CRITICAL,
                    "Inspection failed on " + inspection.getAircraft().getRegistration() + ": " + inspection.getInspectionType());
        }
        auditService.record("INSPECTION_COMPLETE", "Inspection", id, inspection.getInspectionType() + " -> " + inspection.getStatus());
        return map(inspection);
    }

    @Transactional
    public InspectionDto defer(Long id) {
        Inspection inspection = load(id);
        inspection.setStatus(InspectionStatus.DEFERRED);
        inspectionRepository.save(inspection);
        auditService.record("INSPECTION_DEFER", "Inspection", id, inspection.getInspectionType());
        return map(inspection);
    }

    private Inspection load(Long id) {
        return inspectionRepository.findByIdAndOrganizationId(id, SecurityUtils.orgId())
                .orElseThrow(() -> new NoSuchElementException("Inspection not found"));
    }

    private InspectionStatus resolvedStatus(Inspection i) {
        if ((i.getStatus() == InspectionStatus.SCHEDULED || i.getStatus() == InspectionStatus.IN_PROGRESS)
                && i.getScheduledDate().isBefore(LocalDate.now())) {
            return InspectionStatus.OVERDUE;
        }
        return i.getStatus();
    }

    private InspectionDto map(Inspection i) {
        return new InspectionDto(i.getId(), i.getAircraft().getId(), i.getAircraft().getRegistration(),
                i.getWorkOrder() == null ? null : i.getWorkOrder().getId(), i.getInspectionType(),
                i.getInspector() == null ? null : i.getInspector().getId(),
                i.getInspector() == null ? null : i.getInspector().getFullName(),
                i.getScheduledDate(), i.getCompletedDate(), resolvedStatus(i).name(), i.getFindings(), i.getResult());
    }
}
