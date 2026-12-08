package com.aeromaint.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "technicians", indexes = {
        @Index(name = "idx_tech_org", columnList = "organization_id")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uq_tech_employee", columnNames = {"organization_id", "employee_id"})
})
public class Technician extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "employee_id", nullable = false, length = 40)
    private String employeeId;

    @Column(nullable = false, length = 120)
    private String fullName;

    @Column(length = 120)
    private String specialty;

    @Column(length = 500)
    private String certifications;

    @Column(name = "hourly_rate", precision = 10, scale = 2)
    private BigDecimal hourlyRate;

    @Column(nullable = false)
    private boolean active = true;
}
