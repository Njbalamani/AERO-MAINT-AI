package com.aeromaint.domain;

import com.aeromaint.domain.Enums.HealthSource;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "aircraft_health_readings", indexes = {
        @Index(name = "idx_health_aircraft", columnList = "aircraft_id"),
        @Index(name = "idx_health_recorded", columnList = "recorded_at"),
        @Index(name = "idx_health_source", columnList = "source")
})
public class AircraftHealthReading extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aircraft_id", nullable = false)
    private Aircraft aircraft;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "component_id")
    private AircraftComponent component;

    @Column(name = "recorded_at", nullable = false)
    private LocalDateTime recordedAt;

    @Column(name = "engine_temp_c")
    private Double engineTempC;

    @Column(name = "vibration_mm_s")
    private Double vibrationMmS;

    @Column(name = "pressure_psi")
    private Double pressurePsi;

    @Column(name = "fuel_flow_kg_h")
    private Double fuelFlowKgH;

    @Column(name = "n1_percent")
    private Double n1Percent;

    @Column(name = "n2_percent")
    private Double n2Percent;

    @Column(name = "oil_pressure_psi")
    private Double oilPressurePsi;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private HealthSource source = HealthSource.SIMULATED;

    @Column(name = "is_anomaly", nullable = false)
    private boolean anomaly = false;

    @Column(name = "anomaly_note", length = 300)
    private String anomalyNote;
}
