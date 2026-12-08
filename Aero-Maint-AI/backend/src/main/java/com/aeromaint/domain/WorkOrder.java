package com.aeromaint.domain;

import com.aeromaint.domain.Enums.WorkOrderPriority;
import com.aeromaint.domain.Enums.WorkOrderStatus;
import com.aeromaint.domain.Enums.WorkOrderType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "work_orders", indexes = {
        @Index(name = "idx_wo_org", columnList = "organization_id"),
        @Index(name = "idx_wo_aircraft", columnList = "aircraft_id"),
        @Index(name = "idx_wo_status", columnList = "status"),
        @Index(name = "idx_wo_priority", columnList = "priority")
})
public class WorkOrder extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aircraft_id", nullable = false)
    private Aircraft aircraft;

    @Column(name = "work_order_number", nullable = false, unique = true, length = 40)
    private String workOrderNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private WorkOrderType type = WorkOrderType.PREVENTIVE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private WorkOrderPriority priority = WorkOrderPriority.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private WorkOrderStatus status = WorkOrderStatus.OPEN;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(length = 4000)
    private String instructions;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_technician_id")
    private Technician assignedTechnician;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id")
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by_id")
    private User approvedBy;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "estimated_hours")
    private Double estimatedHours;

    @Column(name = "actual_hours")
    private Double actualHours;

    @Column(name = "labor_cost", precision = 12, scale = 2)
    private BigDecimal laborCost;

    @Column(name = "parts_cost", precision = 12, scale = 2)
    private BigDecimal partsCost;

    @Column(name = "maintenance_schedule_id")
    private Long maintenanceScheduleId;
}
