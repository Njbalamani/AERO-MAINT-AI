package com.aeromaint.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "flight_records", indexes = {
        @Index(name = "idx_flight_aircraft", columnList = "aircraft_id"),
        @Index(name = "idx_flight_date", columnList = "flight_date")
})
public class FlightRecord extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aircraft_id", nullable = false)
    private Aircraft aircraft;

    @Column(name = "flight_date", nullable = false)
    private LocalDate flightDate;

    @Column(name = "flight_hours", nullable = false)
    private Double flightHours = 0.0;

    @Column(name = "flight_cycles", nullable = false)
    private Long flightCycles = 0L;

    @Column(name = "departure_airport", length = 8)
    private String departureAirport;

    @Column(name = "arrival_airport", length = 8)
    private String arrivalAirport;

    @Column(name = "fuel_used_kg")
    private Double fuelUsedKg;

    @Column(length = 300)
    private String notes;
}
