package com.aeromaint.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "aircraft_models", uniqueConstraints = {
        @UniqueConstraint(name = "uq_aircraft_model", columnNames = {"manufacturer", "model_name", "variant"})
})
public class AircraftModel extends BaseEntity {
    @Column(nullable = false)
    private String manufacturer;

    @Column(name = "model_name", nullable = false)
    private String modelName;

    @Column(nullable = false)
    private String variant;

    @Column(name = "engine_type")
    private String engineType;

    @Column(name = "max_flight_hours")
    private Long maxFlightHours;

    @Column(name = "max_flight_cycles")
    private Long maxFlightCycles;

    @Column(name = "typical_seats")
    private Integer typicalSeats;
}
