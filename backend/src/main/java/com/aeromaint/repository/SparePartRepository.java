package com.aeromaint.repository;

import com.aeromaint.domain.SparePart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SparePartRepository extends JpaRepository<SparePart, Long> {
    List<SparePart> findByOrganizationIdOrderByPartNumberAsc(Long organizationId);
    Optional<SparePart> findByIdAndOrganizationId(Long id, Long organizationId);
    Optional<SparePart> findByOrganizationIdAndPartNumber(Long organizationId, String partNumber);
    boolean existsByOrganizationIdAndPartNumber(Long organizationId, String partNumber);

    @Query("select count(p) from SparePart p where p.organization.id = :orgId and p.quantityOnHand - p.quantityReserved <= p.minimumStock")
    long countBelowMinimum(@Param("orgId") Long orgId);

    @Query("select p from SparePart p where p.organization.id = :orgId and p.quantityOnHand - p.quantityReserved <= p.minimumStock order by p.partNumber")
    List<SparePart> findBelowMinimum(@Param("orgId") Long orgId);
}
