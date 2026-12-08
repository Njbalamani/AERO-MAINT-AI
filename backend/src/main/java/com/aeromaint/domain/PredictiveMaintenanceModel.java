package com.aeromaint.domain;

import com.aeromaint.domain.Enums.ModelStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "predictive_maintenance_models", uniqueConstraints = {
        @UniqueConstraint(name = "uq_model_name_version", columnNames = {"name", "version"})
})
public class PredictiveMaintenanceModel extends BaseEntity {
    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 40)
    private String version;

    @Column(nullable = false, length = 80)
    private String algorithm;

    @Column(nullable = false, length = 80)
    private String target;

    @Column(name = "metrics_json", columnDefinition = "TEXT")
    private String metricsJson;

    @Column(name = "feature_importance_json", columnDefinition = "TEXT")
    private String featureImportanceJson;

    @Column(name = "artifact_path", length = 500)
    private String artifactPath;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ModelStatus status = ModelStatus.TRAINING;

    @Column(name = "trained_at")
    private LocalDateTime trainedAt;

    @Column(name = "dataset_source", length = 200)
    private String datasetSource;

    @Column(length = 800)
    private String notes;
}
