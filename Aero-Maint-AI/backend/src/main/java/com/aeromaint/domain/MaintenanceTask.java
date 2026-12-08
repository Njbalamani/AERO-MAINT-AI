package com.aeromaint.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "maintenance_tasks", indexes = {
        @Index(name = "idx_mtask_schedule", columnList = "schedule_id")
})
public class MaintenanceTask extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "schedule_id", nullable = false)
    private MaintenanceSchedule schedule;

    @Column(nullable = false, length = 300)
    private String description;

    @Column(name = "estimated_hours")
    private Double estimatedHours;

    @Column(name = "required_certification", length = 120)
    private String requiredCertification;

    @Column(name = "sequence_no", nullable = false)
    private Integer sequence = 0;

    @Column(nullable = false)
    private boolean active = true;
}
