package com.aeromaint.repository;

import com.aeromaint.domain.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findTop500ByOrganizationIdOrderByCreatedAtDesc(Long organizationId);
    List<AuditLog> findTop500ByOrderByCreatedAtDesc();
}
