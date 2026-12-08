package com.aeromaint.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class FleetDtos {
    private FleetDtos() {}

    public record AircraftModelDto(
            Long id, String manufacturer, String modelName, String variant, String engineType,
            Long maxFlightHours, Long maxFlightCycles, Integer typicalSeats) {}

    public record AircraftModelRequest(
            @NotBlank String manufacturer,
            @NotBlank String modelName,
            @NotBlank String variant,
            String engineType,
            Long maxFlightHours,
            Long maxFlightCycles,
            Integer typicalSeats) {}

    public record AircraftDto(
            Long id, String registration, String serialNumber, String fleetName, String status,
            Double flightHours, Long flightCycles, Integer yearManufactured,
            LocalDate lastMaintenanceDate, LocalDate nextDueDate, String baseLocation,
            AircraftModelDto model, long openWorkOrders, long componentCount, Double healthScore) {}

    public record AircraftRequest(
            @NotBlank String registration,
            @NotBlank String serialNumber,
            @NotNull Long modelId,
            String fleetName,
            String status,
            @PositiveOrZero Double flightHours,
            @PositiveOrZero Long flightCycles,
            Integer yearManufactured,
            String baseLocation) {}

    public record AircraftUpdateRequest(
            String fleetName,
            String status,
            Integer yearManufactured,
            String baseLocation,
            LocalDate nextDueDate) {}

    public record ComponentDto(
            Long id, String partNumber, String serialNumber, String name, String category, String status,
            String positionLabel, Double lifeLimitHours, Long lifeLimitCycles,
            Double operatingHours, Long operatingCycles, Double healthScore,
            Long aircraftId, String aircraftRegistration, LocalDateTime installedAt, LocalDate lastInspectionDate) {}

    public record ComponentRequest(
            @NotBlank String partNumber,
            @NotBlank String serialNumber,
            @NotBlank String name,
            @NotBlank String category,
            Long aircraftId,
            String positionLabel,
            Double lifeLimitHours,
            Long lifeLimitCycles,
            @PositiveOrZero Double operatingHours,
            @PositiveOrZero Long operatingCycles) {}

    public record InstallComponentRequest(
            @NotNull Long aircraftId,
            String positionLabel,
            String installedBy) {}

    public record RemoveComponentRequest(@NotBlank String reason) {}

    public record InstallationDto(
            Long id, Long componentId, Long aircraftId, String positionLabel,
            LocalDateTime installedAt, LocalDateTime removedAt, Double hoursAtInstall,
            Double hoursAtRemoval, String removalReason, String installedBy) {}

    public record FlightRecordRequest(
            @NotNull LocalDate flightDate,
            @PositiveOrZero Double flightHours,
            @PositiveOrZero Long flightCycles,
            String departureAirport,
            String arrivalAirport,
            Double fuelUsedKg,
            String notes) {}

    public record FlightRecordDto(
            Long id, Long aircraftId, LocalDate flightDate, Double flightHours, Long flightCycles,
            String departureAirport, String arrivalAirport, Double fuelUsedKg, String notes) {}

    public record HealthReadingRequest(
            @NotNull Long aircraftId,
            Long componentId,
            LocalDateTime recordedAt,
            Double engineTempC,
            Double vibrationMmS,
            Double pressurePsi,
            Double fuelFlowKgH,
            Double n1Percent,
            Double n2Percent,
            Double oilPressurePsi,
            String source,
            Boolean anomaly,
            String anomalyNote) {}

    public record HealthReadingDto(
            Long id, Long aircraftId, String registration, Long componentId, LocalDateTime recordedAt,
            Double engineTempC, Double vibrationMmS, Double pressurePsi, Double fuelFlowKgH,
            Double n1Percent, Double n2Percent, Double oilPressurePsi, String source,
            boolean anomaly, String anomalyNote) {}

    public record HealthStatDto(String metric, double latest, double average, double min, double max, String unit) {}

    public record AircraftHealthDto(
            Long aircraftId, String registration, String status, String modelName, Double flightHours,
            Long flightCycles, List<HealthReadingDto> series, List<HealthStatDto> stats,
            long anomalyCount, Double componentHealthScore, String dataDisclaimer) {}
}
