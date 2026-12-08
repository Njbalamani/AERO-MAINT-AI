package com.aeromaint.domain;

import com.aeromaint.domain.Enums.InspectionStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "inspections", indexes = {
        @Index(name = "idx_insp_org", columnList = "organization_id"),
        @Index(name = "idx_insp_aircraft", columnList = "aircraft_id"),
        @Index(name = "idx_insp_status", columnList = "status"),
        @Index(name = "idx_insp_scheduled", columnList = "scheduled_date")
})
public class Inspection extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aircraft_id", nullable = false)
    private Aircraft aircraft;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "work_order_id")
    private WorkOrder workOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inspector_id")
    private User inspector;

    @Column(name = "inspection_type", nullable = false, length = 120)
    private String inspectionType;

    @Column(name = "scheduled_date", nullable = false)
    private LocalDate scheduledDate;

    @Column(name = "completed_date")
    private LocalDate completedDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InspectionStatus status = InspectionStatus.SCHEDULED;

    @Column(length = 2000)
    private String findings;

    @Column(length = 80)
    private String result;
}
