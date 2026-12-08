package com.aeromaint.domain;

import com.aeromaint.domain.Enums.ComponentCategory;
import com.aeromaint.domain.Enums.ComponentStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "aircraft_components", indexes = {
        @Index(name = "idx_component_org", columnList = "organization_id"),
        @Index(name = "idx_component_aircraft", columnList = "aircraft_id"),
        @Index(name = "idx_component_status", columnList = "status")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uq_component_serial_part", columnNames = {"serial_number", "part_number"})
})
public class AircraftComponent extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aircraft_id")
    private Aircraft aircraft;

    @Column(name = "part_number", nullable = false, length = 80)
    private String partNumber;

    @Column(name = "serial_number", nullable = false, length = 80)
    private String serialNumber;

    @Column(nullable = false, length = 140)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ComponentCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ComponentStatus status = ComponentStatus.IN_STOCK;

    @Column(name = "position_label", length = 60)
    private String positionLabel;

    @Column(name = "life_limit_hours")
    private Double lifeLimitHours;

    @Column(name = "life_limit_cycles")
    private Long lifeLimitCycles;

    @Column(name = "operating_hours", nullable = false)
    private Double operatingHours = 0.0;

    @Column(name = "operating_cycles", nullable = false)
    private Long operatingCycles = 0L;

    @Column(name = "health_score")
    private Double healthScore;

    @Column(name = "installed_at")
    private LocalDateTime installedAt;

    @Column(name = "last_inspection_date")
    private LocalDate lastInspectionDate;
}
