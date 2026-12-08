package com.aeromaint.repository;

import com.aeromaint.domain.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {
    List<Supplier> findByOrganizationIdOrderByNameAsc(Long organizationId);
    Optional<Supplier> findByIdAndOrganizationId(Long id, Long organizationId);
}
