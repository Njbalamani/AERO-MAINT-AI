package com.aeromaint.repository;

import com.aeromaint.domain.MaintenanceSchedule;
import com.aeromaint.domain.Enums.MaintenanceScheduleStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MaintenanceScheduleRepository extends JpaRepository<MaintenanceSchedule, Long> {
    List<MaintenanceSchedule> findByOrganizationIdOrderByNextDueDateAsc(Long organizationId);
    List<MaintenanceSchedule> findByOrganizationIdAndAircraftId(Long organizationId, Long aircraftId);
    Optional<MaintenanceSchedule> findByIdAndOrganizationId(Long id, Long organizationId);
    long countByOrganizationIdAndStatus(Long organizationId, MaintenanceScheduleStatus status);
    long countByOrganizationIdAndNextDueDateBeforeAndStatusNot(Long organizationId, LocalDate date, MaintenanceScheduleStatus status);
    List<MaintenanceSchedule> findByOrganizationIdAndNextDueDateBeforeAndStatusNot(Long organizationId, LocalDate date, MaintenanceScheduleStatus status);
}
