package com.aeromaint.repository;

import com.aeromaint.domain.MaintenancePrediction;
import com.aeromaint.domain.Enums.PredictionSeverity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MaintenancePredictionRepository extends JpaRepository<MaintenancePrediction, Long> {
    List<MaintenancePrediction> findByOrganizationIdOrderByCreatedAtDesc(Long organizationId);
    List<MaintenancePrediction> findByOrganizationIdAndSeverityInOrderByCreatedAtDesc(Long organizationId, List<PredictionSeverity> severities);
    List<MaintenancePrediction> findByComponentIdOrderByCreatedAtDesc(Long componentId);
    long countByOrganizationIdAndSeverityIn(Long organizationId, List<PredictionSeverity> severities);
}
