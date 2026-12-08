package com.aeromaint.service;

import com.aeromaint.domain.AuditLog;
import com.aeromaint.repository.AuditLogRepository;
import com.aeromaint.security.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Optional;

@Service
public class AuditService {
    private static final Logger log = LoggerFactory.getLogger(AuditService.class);
    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(String action, String entityType, Object entityId, String details) {
        try {
            AuditLog entry = new AuditLog();
            SecurityUtils.principal().ifPresent(p -> {
                entry.setOrganizationId(p.getOrganizationId());
                entry.setUserId(p.getId());
                entry.setUsername(p.getUsername());
            });
            entry.setAction(action);
            entry.setEntityType(entityType);
            entry.setEntityId(entityId == null ? null : String.valueOf(entityId));
            entry.setDetails(details);
            entry.setIpAddress(clientIp());
            auditLogRepository.save(entry);
        } catch (RuntimeException ex) {
            log.warn("Failed to write audit log for action {}: {}", action, ex.getMessage());
        }
    }

    private String clientIp() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs == null) return null;
            HttpServletRequest request = attrs.getRequest();
            String forwarded = request.getHeader("X-Forwarded-For");
            if (forwarded != null && !forwarded.isBlank()) return forwarded.split(",")[0].trim();
            return request.getRemoteAddr();
        } catch (RuntimeException ex) {
            return null;
        }
    }
}
