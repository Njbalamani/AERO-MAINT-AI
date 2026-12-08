package com.aeromaint.repository;

import com.aeromaint.domain.MaintenanceDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MaintenanceDocumentRepository extends JpaRepository<MaintenanceDocument, Long> {
    List<MaintenanceDocument> findByOrganizationIdOrderByCreatedAtDesc(Long organizationId);
    List<MaintenanceDocument> findByOrganizationIdAndAircraftIdOrderByCreatedAtDesc(Long organizationId, Long aircraftId);
    Optional<MaintenanceDocument> findByIdAndOrganizationId(Long id, Long organizationId);
    long countByOrganizationIdAndExpiryDateBefore(Long organizationId, LocalDate date);
    List<MaintenanceDocument> findByOrganizationIdAndExpiryDateBetween(Long organizationId, LocalDate from, LocalDate to);
}
