package com.aeromaint.repository;

import com.aeromaint.domain.AircraftHealthReading;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AircraftHealthReadingRepository extends JpaRepository<AircraftHealthReading, Long> {
    List<AircraftHealthReading> findTop200ByAircraftIdOrderByRecordedAtDesc(Long aircraftId);
    List<AircraftHealthReading> findByAircraftIdAndRecordedAtBetweenOrderByRecordedAtAsc(Long aircraftId, LocalDateTime from, LocalDateTime to);
    List<AircraftHealthReading> findTop50ByAircraftOrganizationIdOrderByRecordedAtDesc(Long organizationId);
    long countByAircraftOrganizationIdAndAnomalyTrue(Long organizationId);
}
