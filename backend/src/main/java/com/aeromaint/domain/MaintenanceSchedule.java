package com.aeromaint.domain;

import com.aeromaint.domain.Enums.MaintenanceScheduleStatus;
import com.aeromaint.domain.Enums.MaintenanceType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "maintenance_schedules", indexes = {
        @Index(name = "idx_schedule_org", columnList = "organization_id"),
        @Index(name = "idx_schedule_aircraft", columnList = "aircraft_id"),
        @Index(name = "idx_schedule_status", columnList = "status"),
        @Index(name = "idx_schedule_due", columnList = "next_due_date")
})
public class MaintenanceSchedule extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aircraft_id", nullable = false)
    private Aircraft aircraft;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "maintenance_type", nullable = false, length = 30)
    private MaintenanceType maintenanceType = MaintenanceType.PREVENTIVE;

    @Column(name = "interval_hours")
    private Double intervalHours;

    @Column(name = "interval_cycles")
    private Long intervalCycles;

    @Column(name = "interval_days")
    private Integer intervalDays;

    @Column(name = "last_completed_at")
    private LocalDate lastCompletedAt;

    @Column(name = "next_due_date")
    private LocalDate nextDueDate;

    @Column(name = "next_due_hours")
    private Double nextDueHours;

    @Column(name = "next_due_cycles")
    private Long nextDueCycles;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MaintenanceScheduleStatus status = MaintenanceScheduleStatus.ACTIVE;
}
