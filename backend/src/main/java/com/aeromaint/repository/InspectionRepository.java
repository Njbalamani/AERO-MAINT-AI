package com.aeromaint.repository;

import com.aeromaint.domain.Inspection;
import com.aeromaint.domain.Enums.InspectionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface InspectionRepository extends JpaRepository<Inspection, Long> {
    List<Inspection> findByOrganizationIdOrderByScheduledDateAsc(Long organizationId);
    List<Inspection> findByOrganizationIdAndAircraftIdOrderByScheduledDateDesc(Long organizationId, Long aircraftId);
    Optional<Inspection> findByIdAndOrganizationId(Long id, Long organizationId);
    long countByOrganizationIdAndStatus(Long organizationId, InspectionStatus status);
    long countByOrganizationIdAndScheduledDateBeforeAndStatusIn(Long organizationId, LocalDate date, List<InspectionStatus> statuses);
    List<Inspection> findByOrganizationIdAndScheduledDateBeforeAndStatusInOrderByScheduledDateAsc(Long organizationId, LocalDate date, List<InspectionStatus> statuses);
}
