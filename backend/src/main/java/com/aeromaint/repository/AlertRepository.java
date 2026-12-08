package com.aeromaint.repository;

import com.aeromaint.domain.Alert;
import com.aeromaint.domain.Enums.AlertStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findByOrganizationIdOrderByCreatedAtDesc(Long organizationId);
    List<Alert> findByOrganizationIdAndStatusOrderByCreatedAtDesc(Long organizationId, AlertStatus status);
    Optional<Alert> findByIdAndOrganizationId(Long id, Long organizationId);
    long countByOrganizationIdAndStatus(Long organizationId, AlertStatus status);
    long countByOrganizationIdAndStatusAndSeverity(Long organizationId, AlertStatus status, com.aeromaint.domain.Enums.AlertSeverity severity);
}
