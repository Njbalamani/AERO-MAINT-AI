package com.aeromaint.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "component_installations", indexes = {
        @Index(name = "idx_ci_component", columnList = "component_id"),
        @Index(name = "idx_ci_aircraft", columnList = "aircraft_id")
})
public class ComponentInstallation extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "component_id", nullable = false)
    private AircraftComponent component;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aircraft_id", nullable = false)
    private Aircraft aircraft;

    @Column(name = "position_label", length = 60)
    private String positionLabel;

    @Column(name = "installed_at", nullable = false)
    private LocalDateTime installedAt;

    @Column(name = "removed_at")
    private LocalDateTime removedAt;

    @Column(name = "hours_at_install")
    private Double hoursAtInstall;

    @Column(name = "hours_at_removal")
    private Double hoursAtRemoval;

    @Column(name = "removal_reason", length = 300)
    private String removalReason;

    @Column(name = "installed_by", length = 120)
    private String installedBy;
}
