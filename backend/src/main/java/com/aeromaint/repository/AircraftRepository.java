package com.aeromaint.repository;

import com.aeromaint.domain.Aircraft;
import com.aeromaint.domain.Enums.AircraftStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AircraftRepository extends JpaRepository<Aircraft, Long> {
    List<Aircraft> findByOrganizationIdOrderByRegistrationAsc(Long organizationId);
    Optional<Aircraft> findByIdAndOrganizationId(Long id, Long organizationId);
    Optional<Aircraft> findByRegistration(String registration);
    long countByOrganizationId(Long organizationId);
    long countByOrganizationIdAndStatus(Long organizationId, AircraftStatus status);
    List<Aircraft> findByOrganizationIdAndStatus(Long organizationId, AircraftStatus status);
}
