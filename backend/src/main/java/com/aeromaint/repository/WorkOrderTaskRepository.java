package com.aeromaint.repository;

import com.aeromaint.domain.WorkOrderTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkOrderTaskRepository extends JpaRepository<WorkOrderTask, Long> {
    List<WorkOrderTask> findByWorkOrderIdOrderBySequenceAsc(Long workOrderId);
    long countByWorkOrderIdAndCompletedTrue(Long workOrderId);
    long countByWorkOrderId(Long workOrderId);
}
