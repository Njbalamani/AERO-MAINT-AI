package com.aeromaint.domain;

import com.aeromaint.domain.Enums.PredictionSeverity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "maintenance_predictions", indexes = {
        @Index(name = "idx_pred_org", columnList = "organization_id"),
        @Index(name = "idx_pred_component", columnList = "component_id"),
        @Index(name = "idx_pred_created", columnList = "created_at"),
        @Index(name = "idx_pred_severity", columnList = "severity")
})
public class MaintenancePrediction extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "component_id")
    private AircraftComponent component;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aircraft_id")
    private Aircraft aircraft;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "model_id")
    private PredictiveMaintenanceModel model;

    @Column(name = "rul_hours")
    private Double rulHours;

    @Column(name = "failure_probability")
    private Double failureProbability;

    @Column(name = "anomaly_score")
    private Double anomalyScore;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private PredictionSeverity severity = PredictionSeverity.LOW;

    @Column(name = "explanation_json", columnDefinition = "TEXT")
    private String explanationJson;

    @Column(name = "recommended_action", length = 500)
    private String recommendedAction;

    @Column(length = 40)
    private String source = "ML_SERVICE";

    @Column(name = "model_version", length = 40)
    private String modelVersion;
}
