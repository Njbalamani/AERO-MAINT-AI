package com.aeromaint.service;

import com.aeromaint.domain.*;
import com.aeromaint.domain.Enums.ComponentCategory;
import com.aeromaint.domain.Enums.ComponentStatus;
import com.aeromaint.dto.FleetDtos.*;
import com.aeromaint.repository.*;
import com.aeromaint.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ComponentService {
    private final AircraftComponentRepository componentRepository;
    private final ComponentInstallationRepository installationRepository;
    private final AircraftRepository aircraftRepository;
    private final OrganizationRepository organizationRepository;
    private final AuditService auditService;

    public ComponentService(AircraftComponentRepository componentRepository,
                            ComponentInstallationRepository installationRepository,
                            AircraftRepository aircraftRepository,
                            OrganizationRepository organizationRepository,
                            AuditService auditService) {
        this.componentRepository = componentRepository;
        this.installationRepository = installationRepository;
        this.aircraftRepository = aircraftRepository;
        this.organizationRepository = organizationRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<ComponentDto> list(Long aircraftId, String category, String search) {
        Long orgId = SecurityUtils.orgId();
        ComponentCategory cat = category != null && !category.isBlank() ? ComponentCategory.valueOf(category) : null;
        String term = search == null ? "" : search.trim().toLowerCase();
        List<AircraftComponent> components = aircraftId != null
                ? componentRepository.findByOrganizationIdAndAircraftId(orgId, aircraftId)
                : componentRepository.findByOrganizationIdOrderBySerialNumberAsc(orgId);
        return components.stream()
                .filter(c -> cat == null || c.getCategory() == cat)
                .filter(c -> term.isEmpty()
                        || c.getPartNumber().toLowerCase().contains(term)
                        || c.getSerialNumber().toLowerCase().contains(term)
                        || c.getName().toLowerCase().contains(term))
                .map(this::map)
                .toList();
    }

    @Transactional(readOnly = true)
    public ComponentDto get(Long id) {
        return map(load(id));
    }

    @Transactional
    public ComponentDto create(ComponentRequest request) {
        Long orgId = SecurityUtils.orgId();
        if (componentRepository.existsBySerialNumberAndPartNumber(request.serialNumber(), request.partNumber())) {
            throw new IllegalArgumentException("A component with this part/serial combination already exists");
        }
        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new NoSuchElementException("Organization not found"));
        AircraftComponent component = new AircraftComponent();
        component.setOrganization(org);
        component.setPartNumber(request.partNumber());
        component.setSerialNumber(request.serialNumber());
        component.setName(request.name());
        component.setCategory(ComponentCategory.valueOf(request.category()));
        component.setLifeLimitHours(request.lifeLimitHours());
        component.setLifeLimitCycles(request.lifeLimitCycles());
        component.setOperatingHours(request.operatingHours() == null ? 0.0 : request.operatingHours());
        component.setOperatingCycles(request.operatingCycles() == null ? 0L : request.operatingCycles());
        component.setStatus(ComponentStatus.IN_STOCK);
        if (request.aircraftId() != null) {
            Aircraft aircraft = aircraftRepository.findByIdAndOrganizationId(request.aircraftId(), orgId)
                    .orElseThrow(() -> new NoSuchElementException("Aircraft not found"));
            component.setAircraft(aircraft);
            component.setPositionLabel(request.positionLabel());
            component.setStatus(ComponentStatus.INSTALLED);
            component.setInstalledAt(LocalDateTime.now());
        }
        component.setHealthScore(computeHealth(component));
        componentRepository.save(component);
        if (component.getAircraft() != null) {
            recordInstallation(component, component.getAircraft(), request.positionLabel(), null);
        }
        auditService.record("COMPONENT_CREATE", "AircraftComponent", component.getId(),
                "Created component " + component.getPartNumber() + " / " + component.getSerialNumber());
        return map(component);
    }

    @Transactional
    public ComponentDto update(Long id, ComponentRequest request) {
        AircraftComponent component = load(id);
        component.setName(request.name());
        component.setCategory(ComponentCategory.valueOf(request.category()));
        if (request.lifeLimitHours() != null) component.setLifeLimitHours(request.lifeLimitHours());
        if (request.lifeLimitCycles() != null) component.setLifeLimitCycles(request.lifeLimitCycles());
        if (request.operatingHours() != null) component.setOperatingHours(request.operatingHours());
        if (request.operatingCycles() != null) component.setOperatingCycles(request.operatingCycles());
        component.setHealthScore(computeHealth(component));
        componentRepository.save(component);
        auditService.record("COMPONENT_UPDATE", "AircraftComponent", id, "Updated component " + component.getSerialNumber());
        return map(component);
    }

    @Transactional
    public ComponentDto install(Long id, InstallComponentRequest request) {
        AircraftComponent component = load(id);
        if (component.getAircraft() != null) {
            throw new IllegalStateException("Component is already installed; remove it before reinstalling");
        }
        Aircraft aircraft = aircraftRepository.findByIdAndOrganizationId(request.aircraftId(), SecurityUtils.orgId())
                .orElseThrow(() -> new NoSuchElementException("Aircraft not found"));
        component.setAircraft(aircraft);
        component.setPositionLabel(request.positionLabel());
        component.setStatus(ComponentStatus.INSTALLED);
        component.setInstalledAt(LocalDateTime.now());
        componentRepository.save(component);
        recordInstallation(component, aircraft, request.positionLabel(), request.installedBy());
        auditService.record("COMPONENT_INSTALL", "AircraftComponent", id,
                "Installed on " + aircraft.getRegistration());
        return map(component);
    }

    @Transactional
    public ComponentDto remove(Long id, RemoveComponentRequest request) {
        AircraftComponent component = load(id);
        if (component.getAircraft() == null) {
            throw new IllegalStateException("Component is not currently installed");
        }
        Aircraft aircraft = component.getAircraft();
        installationRepository.findFirstByComponentIdAndRemovedAtIsNullOrderByInstalledAtDesc(id)
                .ifPresent(ci -> {
                    ci.setRemovedAt(LocalDateTime.now());
                    ci.setHoursAtRemoval(component.getOperatingHours());
                    ci.setRemovalReason(request.reason());
                    installationRepository.save(ci);
                });
        component.setAircraft(null);
        component.setStatus(ComponentStatus.REMOVED);
        component.setInstalledAt(null);
        componentRepository.save(component);
        auditService.record("COMPONENT_REMOVE", "AircraftComponent", id,
                "Removed from " + aircraft.getRegistration() + ": " + request.reason());
        return map(component);
    }

    @Transactional(readOnly = true)
    public List<InstallationDto> history(Long componentId) {
        load(componentId);
        return installationRepository.findByComponentIdOrderByInstalledAtDesc(componentId).stream()
                .map(ci -> new InstallationDto(ci.getId(), ci.getComponent().getId(), ci.getAircraft().getId(),
                        ci.getPositionLabel(), ci.getInstalledAt(), ci.getRemovedAt(), ci.getHoursAtInstall(),
                        ci.getHoursAtRemoval(), ci.getRemovalReason(), ci.getInstalledBy()))
                .toList();
    }

    @Transactional
    public void delete(Long id) {
        AircraftComponent component = load(id);
        if (component.getAircraft() != null) {
            throw new IllegalStateException("Remove the component from its aircraft before deleting it");
        }
        componentRepository.delete(component);
        auditService.record("COMPONENT_DELETE", "AircraftComponent", id, "Deleted component " + component.getSerialNumber());
    }

    private void recordInstallation(AircraftComponent component, Aircraft aircraft, String position, String installedBy) {
        ComponentInstallation ci = new ComponentInstallation();
        ci.setComponent(component);
        ci.setAircraft(aircraft);
        ci.setPositionLabel(position);
        ci.setInstalledAt(LocalDateTime.now());
        ci.setHoursAtInstall(component.getOperatingHours());
        ci.setInstalledBy(installedBy);
        installationRepository.save(ci);
    }

    public Double computeHealth(AircraftComponent component) {
        Double hoursPct = null;
        if (component.getLifeLimitHours() != null && component.getLifeLimitHours() > 0) {
            hoursPct = (1 - component.getOperatingHours() / component.getLifeLimitHours()) * 100;
        }
        Double cyclesPct = null;
        if (component.getLifeLimitCycles() != null && component.getLifeLimitCycles() > 0) {
            cyclesPct = (1 - component.getOperatingCycles() / (double) component.getLifeLimitCycles()) * 100;
        }
        if (hoursPct == null && cyclesPct == null) return 100.0;
        double value = Math.min(hoursPct == null ? 100 : hoursPct, cyclesPct == null ? 100 : cyclesPct);
        return Math.max(0, Math.min(100, Math.round(value * 10) / 10.0));
    }

    @Transactional(readOnly = true)
    public AircraftComponent load(Long id) {
        return componentRepository.findByIdAndOrganizationId(id, SecurityUtils.orgId())
                .orElseThrow(() -> new NoSuchElementException("Component not found"));
    }

    public ComponentDto map(AircraftComponent c) {
        return new ComponentDto(c.getId(), c.getPartNumber(), c.getSerialNumber(), c.getName(),
                c.getCategory().name(), c.getStatus().name(), c.getPositionLabel(),
                c.getLifeLimitHours(), c.getLifeLimitCycles(), c.getOperatingHours(), c.getOperatingCycles(),
                c.getHealthScore(), c.getAircraft() == null ? null : c.getAircraft().getId(),
                c.getAircraft() == null ? null : c.getAircraft().getRegistration(),
                c.getInstalledAt(), c.getLastInspectionDate());
    }
}
