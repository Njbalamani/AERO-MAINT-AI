package com.aeromaint.repository;

import com.aeromaint.domain.Technician;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TechnicianRepository extends JpaRepository<Technician, Long> {
    List<Technician> findByOrganizationIdOrderByFullNameAsc(Long organizationId);
    List<Technician> findByOrganizationIdAndActiveTrue(Long organizationId);
    Optional<Technician> findByIdAndOrganizationId(Long id, Long organizationId);
}
