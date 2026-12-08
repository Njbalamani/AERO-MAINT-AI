package com.aeromaint.repository;

import com.aeromaint.domain.FlightRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface FlightRecordRepository extends JpaRepository<FlightRecord, Long> {
    List<FlightRecord> findByAircraftIdOrderByFlightDateDesc(Long aircraftId);
    List<FlightRecord> findByAircraftIdAndFlightDateBetweenOrderByFlightDateAsc(Long aircraftId, LocalDate from, LocalDate to);
    List<FlightRecord> findByAircraftOrganizationIdAndFlightDateBetweenOrderByFlightDateAsc(Long organizationId, LocalDate from, LocalDate to);

    @Query("select coalesce(sum(f.flightHours),0) from FlightRecord f where f.aircraft.organization.id = :orgId and f.flightDate >= :from")
    Double sumHoursSince(@Param("orgId") Long orgId, @Param("from") LocalDate from);
}
