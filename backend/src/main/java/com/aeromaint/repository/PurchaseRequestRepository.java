package com.aeromaint.repository;

import com.aeromaint.domain.PurchaseRequest;
import com.aeromaint.domain.Enums.PurchaseRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PurchaseRequestRepository extends JpaRepository<PurchaseRequest, Long> {
    List<PurchaseRequest> findByOrganizationIdOrderByCreatedAtDesc(Long organizationId);
    Optional<PurchaseRequest> findByIdAndOrganizationId(Long id, Long organizationId);
    long countByOrganizationIdAndStatus(Long organizationId, PurchaseRequestStatus status);
}
