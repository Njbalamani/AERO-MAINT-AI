package com.aeromaint.repository;

import com.aeromaint.domain.WorkOrder;
import com.aeromaint.domain.Enums.WorkOrderPriority;
import com.aeromaint.domain.Enums.WorkOrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface WorkOrderRepository extends JpaRepository<WorkOrder, Long> {
    List<WorkOrder> findByOrganizationIdOrderByCreatedAtDesc(Long organizationId);
    List<WorkOrder> findByOrganizationIdAndAircraftIdOrderByCreatedAtDesc(Long organizationId, Long aircraftId);
    Optional<WorkOrder> findByIdAndOrganizationId(Long id, Long organizationId);
    boolean existsByWorkOrderNumber(String workOrderNumber);
    long countByOrganizationIdAndStatusIn(Long organizationId, Collection<WorkOrderStatus> statuses);
    long countByAircraftIdAndStatusIn(Long aircraftId, Collection<WorkOrderStatus> statuses);
    long countByOrganizationIdAndStatus(Long organizationId, WorkOrderStatus status);
    long countByOrganizationIdAndPriority(Long organizationId, WorkOrderPriority priority);
    List<WorkOrder> findByOrganizationIdAndStatusIn(Long organizationId, Collection<WorkOrderStatus> statuses);
    List<WorkOrder> findTop10ByOrganizationIdOrderByCreatedAtDesc(Long organizationId);
    long countByOrganizationIdAndStatusAndCreatedAtAfter(Long organizationId, WorkOrderStatus status, java.time.LocalDateTime after);
}
