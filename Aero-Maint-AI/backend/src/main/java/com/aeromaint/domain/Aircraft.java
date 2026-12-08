package com.aeromaint.domain;

import com.aeromaint.domain.Enums.AircraftStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "aircraft", indexes = {
        @Index(name = "idx_aircraft_org", columnList = "organization_id"),
        @Index(name = "idx_aircraft_status", columnList = "status")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uq_aircraft_registration", columnNames = "registration")
})
public class Aircraft extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "model_id", nullable = false)
    private AircraftModel model;

    @Column(nullable = false, unique = true, length = 20)
    private String registration;

    @Column(name = "serial_number", nullable = false, length = 60)
    private String serialNumber;

    @Column(name = "fleet_name", length = 80)
    private String fleetName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AircraftStatus status = AircraftStatus.IN_SERVICE;

    @Column(name = "flight_hours", nullable = false)
    private Double flightHours = 0.0;

    @Column(name = "flight_cycles", nullable = false)
    private Long flightCycles = 0L;

    @Column(name = "year_manufactured")
    private Integer yearManufactured;

    @Column(name = "last_maintenance_date")
    private LocalDate lastMaintenanceDate;

    @Column(name = "next_due_date")
    private LocalDate nextDueDate;

    @Column(name = "base_location")
    private String baseLocation;
}
