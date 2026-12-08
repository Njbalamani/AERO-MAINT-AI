package com.aeromaint.repository;

import com.aeromaint.domain.InventoryTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {
    List<InventoryTransaction> findByOrganizationIdOrderByCreatedAtDesc(Long organizationId);
    List<InventoryTransaction> findByOrganizationIdAndPartIdOrderByCreatedAtDesc(Long organizationId, Long partId);
    List<InventoryTransaction> findByWorkOrderId(Long workOrderId);
}
