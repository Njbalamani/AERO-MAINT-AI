package com.aeromaint.web;

import com.aeromaint.domain.AuditLog;
import com.aeromaint.dto.CommonDtos.AuditLogDto;
import com.aeromaint.repository.AuditLogRepository;
import com.aeromaint.security.SecurityUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/audit-logs")
public class AuditController {
    private final AuditLogRepository auditLogRepository;

    public AuditController(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MAINTENANCE_MANAGER','INSPECTOR')")
    public List<AuditLogDto> list() {
        return auditLogRepository.findTop500ByOrganizationIdOrderByCreatedAtDesc(SecurityUtils.orgId()).stream()
                .map(this::map).toList();
    }

    private AuditLogDto map(AuditLog a) {
        return new AuditLogDto(a.getId(), a.getOrganizationId(), a.getUserId(), a.getUsername(), a.getAction(),
                a.getEntityType(), a.getEntityId(), a.getDetails(), a.getIpAddress(), a.getCreatedAt());
    }
}
