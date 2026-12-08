package com.aeromaint.dto;

import java.time.LocalDateTime;
import java.util.List;

public final class CommonDtos {
    private CommonDtos() {}

    public record TrendPoint(String label, double value) {}

    public record KpiCard(String key, String label, double value, String unit, String trend) {}

    public record AuditLogDto(
            Long id, Long organizationId, Long userId, String username, String action,
            String entityType, String entityId, String details, String ipAddress, LocalDateTime createdAt) {}

    public record DashboardDto(
            long totalAircraft,
            long operationalAircraft,
            long aircraftInMaintenance,
            long openWorkOrders,
            long overdueInspections,
            long overdueSchedules,
            long lowStockParts,
            long openAlerts,
            long criticalAlerts,
            long highSeverityPredictions,
            double fleetAverageHealth,
            double totalMaintenanceCost,
            double monthlyFlightHours,
            String dataDisclaimer,
            List<TrendPoint> flightHoursTrend,
            List<TrendPoint> workOrderTrend,
            List<TrendPoint> costTrend,
            List<AiDtos.AlertDto> recentAlerts,
            List<WorkOrderLite> recentWorkOrders,
            List<AircraftLite> fleetSnapshot,
            List<PredictionLite> predictiveAlerts) {}

    public record WorkOrderLite(Long id, String workOrderNumber, String registration, String title, String status, String priority, LocalDateTime createdAt) {}

    public record AircraftLite(Long id, String registration, String modelName, String status, double flightHours, Long flightCycles, Double healthScore) {}

    public record PredictionLite(Long id, String registration, String component, Double rulHours, String severity, Double failureProbability) {}
}
