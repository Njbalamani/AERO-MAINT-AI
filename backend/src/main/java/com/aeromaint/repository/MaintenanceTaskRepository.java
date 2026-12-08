package com.aeromaint.repository;

import com.aeromaint.domain.MaintenanceTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MaintenanceTaskRepository extends JpaRepository<MaintenanceTask, Long> {
    List<MaintenanceTask> findByScheduleIdOrderBySequenceAsc(Long scheduleId);
    void deleteByScheduleId(Long scheduleId);
}
