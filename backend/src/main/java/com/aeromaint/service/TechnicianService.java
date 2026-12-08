package com.aeromaint.service;

import com.aeromaint.domain.Organization;
import com.aeromaint.domain.Technician;
import com.aeromaint.domain.User;
import com.aeromaint.dto.MaintenanceDtos.TechnicianDto;
import com.aeromaint.dto.MaintenanceDtos.TechnicianRequest;
import com.aeromaint.repository.OrganizationRepository;
import com.aeromaint.repository.TechnicianRepository;
import com.aeromaint.repository.UserRepository;
import com.aeromaint.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class TechnicianService {
    private final TechnicianRepository technicianRepository;
    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    public TechnicianService(TechnicianRepository technicianRepository, OrganizationRepository organizationRepository,
                             UserRepository userRepository, AuditService auditService) {
        this.technicianRepository = technicianRepository;
        this.organizationRepository = organizationRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<TechnicianDto> list() {
        return technicianRepository.findByOrganizationIdOrderByFullNameAsc(SecurityUtils.orgId())
                .stream().map(this::map).toList();
    }

    @Transactional
    public TechnicianDto create(TechnicianRequest request) {
        Organization org = organizationRepository.findById(SecurityUtils.orgId())
                .orElseThrow(() -> new NoSuchElementException("Organization not found"));
        Technician tech = new Technician();
        tech.setOrganization(org);
        tech.setEmployeeId(request.employeeId());
        tech.setFullName(request.fullName());
        tech.setSpecialty(request.specialty());
        tech.setCertifications(request.certifications());
        tech.setHourlyRate(request.hourlyRate());
        if (request.userId() != null) tech.setUser(loadUser(request.userId()));
        technicianRepository.save(tech);
        auditService.record("TECHNICIAN_CREATE", "Technician", tech.getId(), tech.getFullName());
        return map(tech);
    }

    @Transactional
    public TechnicianDto update(Long id, TechnicianRequest request) {
        Technician tech = technicianRepository.findByIdAndOrganizationId(id, SecurityUtils.orgId())
                .orElseThrow(() -> new NoSuchElementException("Technician not found"));
        tech.setEmployeeId(request.employeeId());
        tech.setFullName(request.fullName());
        tech.setSpecialty(request.specialty());
        tech.setCertifications(request.certifications());
        tech.setHourlyRate(request.hourlyRate());
        if (request.userId() != null) tech.setUser(loadUser(request.userId()));
        technicianRepository.save(tech);
        auditService.record("TECHNICIAN_UPDATE", "Technician", id, tech.getFullName());
        return map(tech);
    }

    @Transactional
    public TechnicianDto setActive(Long id, boolean active) {
        Technician tech = technicianRepository.findByIdAndOrganizationId(id, SecurityUtils.orgId())
                .orElseThrow(() -> new NoSuchElementException("Technician not found"));
        tech.setActive(active);
        technicianRepository.save(tech);
        auditService.record("TECHNICIAN_STATUS", "Technician", id, (active ? "Activated " : "Deactivated ") + tech.getFullName());
        return map(tech);
    }

    private User loadUser(Long userId) {
        return userRepository.findById(userId)
                .filter(u -> u.getOrganization().getId().equals(SecurityUtils.orgId()))
                .orElseThrow(() -> new NoSuchElementException("User not found"));
    }

    private TechnicianDto map(Technician t) {
        return new TechnicianDto(t.getId(), t.getEmployeeId(), t.getFullName(), t.getSpecialty(),
                t.getCertifications(), t.getHourlyRate(), t.isActive(),
                t.getUser() == null ? null : t.getUser().getId(),
                t.getUser() == null ? null : t.getUser().getUsername());
    }
}
