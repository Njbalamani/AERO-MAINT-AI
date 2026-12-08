package com.aeromaint.repository;

import com.aeromaint.domain.PredictiveMaintenanceModel;
import com.aeromaint.domain.Enums.ModelStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PredictiveMaintenanceModelRepository extends JpaRepository<PredictiveMaintenanceModel, Long> {
    List<PredictiveMaintenanceModel> findAllByOrderByTrainedAtDesc();
    Optional<PredictiveMaintenanceModel> findFirstByStatusOrderByTrainedAtDesc(ModelStatus status);
    Optional<PredictiveMaintenanceModel> findByNameAndVersion(String name, String version);
}
