package com.aeromaint.repository;

import com.aeromaint.domain.AircraftComponent;
import com.aeromaint.domain.Enums.ComponentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AircraftComponentRepository extends JpaRepository<AircraftComponent, Long> {
    List<AircraftComponent> findByOrganizationIdOrderBySerialNumberAsc(Long organizationId);
    List<AircraftComponent> findByOrganizationIdAndAircraftId(Long organizationId, Long aircraftId);
    Optional<AircraftComponent> findByIdAndOrganizationId(Long id, Long organizationId);
    long countByOrganizationId(Long organizationId);
    long countByOrganizationIdAndStatus(Long organizationId, ComponentStatus status);
    long countByAircraftId(Long aircraftId);
    List<AircraftComponent> findByAircraftId(Long aircraftId);
    boolean existsBySerialNumberAndPartNumber(String serialNumber, String partNumber);

    @Query("select c from AircraftComponent c where c.organization.id = :orgId and c.aircraft is not null and (c.healthScore is null or c.healthScore < :threshold) order by c.healthScore asc")
    List<AircraftComponent> findUnhealthy(@Param("orgId") Long orgId, @Param("threshold") double threshold);
}
