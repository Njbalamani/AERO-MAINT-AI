package com.aeromaint.service;

import com.aeromaint.domain.*;
import com.aeromaint.domain.Enums.*;
import com.aeromaint.dto.AiDtos.AlertDto;
import com.aeromaint.dto.CommonDtos.*;
import com.aeromaint.repository.*;
import com.aeromaint.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {
    private static final EnumSet<WorkOrderStatus> OPEN_WO = EnumSet.of(
            WorkOrderStatus.OPEN, WorkOrderStatus.ASSIGNED, WorkOrderStatus.IN_PROGRESS,
            WorkOrderStatus.ON_HOLD, WorkOrderStatus.AWAITING_APPROVAL);

    private final AircraftRepository aircraftRepository;
    private final AircraftComponentRepository componentRepository;
    private final WorkOrderRepository workOrderRepository;
    private final InspectionRepository inspectionRepository;
    private final MaintenanceScheduleRepository scheduleRepository;
    private final SparePartRepository partRepository;
    private final AlertRepository alertRepository;
    private final MaintenancePredictionRepository predictionRepository;
    private final FlightRecordRepository flightRecordRepository;
    private final AlertService alertService;

    public DashboardService(AircraftRepository aircraftRepository, AircraftComponentRepository componentRepository,
                            WorkOrderRepository workOrderRepository, InspectionRepository inspectionRepository,
                            MaintenanceScheduleRepository scheduleRepository, SparePartRepository partRepository,
                            AlertRepository alertRepository, MaintenancePredictionRepository predictionRepository,
                            FlightRecordRepository flightRecordRepository, AlertService alertService) {
        this.aircraftRepository = aircraftRepository;
        this.componentRepository = componentRepository;
        this.workOrderRepository = workOrderRepository;
        this.inspectionRepository = inspectionRepository;
        this.scheduleRepository = scheduleRepository;
        this.partRepository = partRepository;
        this.alertRepository = alertRepository;
        this.predictionRepository = predictionRepository;
        this.flightRecordRepository = flightRecordRepository;
        this.alertService = alertService;
    }

    @Transactional(readOnly = true)
    public DashboardDto build() {
        Long orgId = SecurityUtils.orgId();
        LocalDate today = LocalDate.now();
        LocalDateTime startOfMonth = LocalDate.now().withDayOfMonth(1).atStartOfDay();

        long totalAircraft = aircraftRepository.countByOrganizationId(orgId);
        long operational = aircraftRepository.countByOrganizationIdAndStatus(orgId, AircraftStatus.IN_SERVICE);
        long inMaintenance = aircraftRepository.countByOrganizationIdAndStatus(orgId, AircraftStatus.MAINTENANCE)
                + aircraftRepository.countByOrganizationIdAndStatus(orgId, AircraftStatus.AOG);
        long openWorkOrders = workOrderRepository.countByOrganizationIdAndStatusIn(orgId, OPEN_WO);
        long overdueInspections = inspectionRepository.countByOrganizationIdAndScheduledDateBeforeAndStatusIn(
                orgId, today, List.of(InspectionStatus.SCHEDULED, InspectionStatus.IN_PROGRESS, InspectionStatus.OVERDUE));
        List<MaintenanceSchedule> schedules = scheduleRepository.findByOrganizationIdOrderByNextDueDateAsc(orgId);
        long overdueSchedules = schedules.stream()
                .filter(s -> s.getStatus() != MaintenanceScheduleStatus.COMPLETED && s.getStatus() != MaintenanceScheduleStatus.SUSPENDED)
                .filter(s -> s.getNextDueDate() != null && s.getNextDueDate().isBefore(today))
                .count();
        long lowStock = partRepository.countBelowMinimum(orgId);
        long openAlerts = alertRepository.countByOrganizationIdAndStatus(orgId, AlertStatus.OPEN);
        long criticalAlerts = alertRepository.countByOrganizationIdAndStatusAndSeverity(orgId, AlertStatus.OPEN, AlertSeverity.CRITICAL);
        long highSeverity = predictionRepository.countByOrganizationIdAndSeverityIn(orgId,
                List.of(PredictionSeverity.HIGH, PredictionSeverity.CRITICAL));

        List<AircraftComponent> components = componentRepository.findByOrganizationIdOrderBySerialNumberAsc(orgId);
        java.util.OptionalDouble avgHealth = components.stream().map(AircraftComponent::getHealthScore)
                .filter(Objects::nonNull).mapToDouble(Double::doubleValue).average();

        Double monthlyHours = flightRecordRepository.sumHoursSince(orgId, today.withDayOfMonth(1));

        LocalDate sixMonthsAgo = today.minusMonths(5).withDayOfMonth(1);
        List<FlightRecord> flights = flightRecordRepository
                .findByAircraftOrganizationIdAndFlightDateBetweenOrderByFlightDateAsc(orgId, sixMonthsAgo, today);
        List<WorkOrder> workOrders = workOrderRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId);
        double totalCost = workOrders.stream()
                .filter(w -> w.getStatus() == WorkOrderStatus.COMPLETED)
                .mapToDouble(w -> (w.getLaborCost() == null ? 0 : w.getLaborCost().doubleValue())
                        + (w.getPartsCost() == null ? 0 : w.getPartsCost().doubleValue()))
                .sum();

        Map<YearMonth, Double> hoursByMonth = new HashMap<>();
        Map<YearMonth, Integer> woByMonth = new HashMap<>();
        Map<YearMonth, Double> costByMonth = new HashMap<>();
        for (FlightRecord f : flights) {
            YearMonth ym = YearMonth.from(f.getFlightDate());
            hoursByMonth.merge(ym, f.getFlightHours(), Double::sum);
        }
        for (WorkOrder w : workOrders) {
            if (w.getCreatedAt() != null) {
                YearMonth ym = YearMonth.from(w.getCreatedAt());
                if (!ym.isBefore(YearMonth.from(sixMonthsAgo))) woByMonth.merge(ym, 1, Integer::sum);
            }
            if (w.getStatus() == WorkOrderStatus.COMPLETED && w.getCompletedAt() != null) {
                YearMonth ym = YearMonth.from(w.getCompletedAt());
                if (!ym.isBefore(YearMonth.from(sixMonthsAgo))) {
                    double cost = (w.getLaborCost() == null ? 0 : w.getLaborCost().doubleValue())
                            + (w.getPartsCost() == null ? 0 : w.getPartsCost().doubleValue());
                    costByMonth.merge(ym, cost, Double::sum);
                }
            }
        }
        DateTimeFormatter labelFmt = DateTimeFormatter.ofPattern("MMM yyyy");
        List<TrendPoint> flightTrend = new ArrayList<>();
        List<TrendPoint> woTrend = new ArrayList<>();
        List<TrendPoint> costTrend = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            YearMonth ym = YearMonth.from(today).minusMonths(i);
            String label = ym.atDay(1).format(labelFmt);
            flightTrend.add(new TrendPoint(label, round(hoursByMonth.getOrDefault(ym, 0.0))));
            woTrend.add(new TrendPoint(label, woByMonth.getOrDefault(ym, 0)));
            costTrend.add(new TrendPoint(label, round(costByMonth.getOrDefault(ym, 0.0))));
        }

        List<AlertDto> recentAlerts = alertRepository.findByOrganizationIdAndStatusOrderByCreatedAtDesc(orgId, AlertStatus.OPEN)
                .stream().limit(5).map(alertService::map).toList();

        List<WorkOrderLite> recentWo = workOrders.stream().limit(8)
                .map(w -> new WorkOrderLite(w.getId(), w.getWorkOrderNumber(), w.getAircraft().getRegistration(),
                        w.getTitle(), w.getStatus().name(), w.getPriority().name(), w.getCreatedAt()))
                .toList();

        Map<Long, List<AircraftComponent>> byAircraft = components.stream()
                .filter(c -> c.getAircraft() != null)
                .collect(Collectors.groupingBy(c -> c.getAircraft().getId()));
        List<AircraftLite> fleet = aircraftRepository.findByOrganizationIdOrderByRegistrationAsc(orgId).stream()
                .map(a -> {
                    List<AircraftComponent> ac = byAircraft.getOrDefault(a.getId(), List.of());
                    java.util.OptionalDouble h = ac.stream().map(AircraftComponent::getHealthScore)
                            .filter(Objects::nonNull).mapToDouble(Double::doubleValue).average();
                    return new AircraftLite(a.getId(), a.getRegistration(),
                            a.getModel().getManufacturer() + " " + a.getModel().getModelName(),
                            a.getStatus().name(), a.getFlightHours(), a.getFlightCycles(),
                            h.isPresent() ? round(h.getAsDouble()) : null);
                })
                .toList();

        List<PredictionLite> predictive = predictionRepository
                .findByOrganizationIdAndSeverityInOrderByCreatedAtDesc(orgId,
                        List.of(PredictionSeverity.HIGH, PredictionSeverity.CRITICAL))
                .stream().limit(5)
                .map(p -> new PredictionLite(p.getId(),
                        p.getAircraft() == null ? null : p.getAircraft().getRegistration(),
                        p.getComponent() == null ? null : p.getComponent().getPartNumber(),
                        p.getRulHours(), p.getSeverity().name(), p.getFailureProbability()))
                .toList();

        String disclaimer = "All values are computed from database records. Health and predictive indicators are "
                + "maintenance decision support only and are not certified airworthiness determinations.";

        return new DashboardDto(totalAircraft, operational, inMaintenance, openWorkOrders, overdueInspections,
                overdueSchedules, lowStock, openAlerts, criticalAlerts, highSeverity,
                avgHealth.isPresent() ? round(avgHealth.getAsDouble()) : 0.0, round(totalCost),
                round(monthlyHours == null ? 0.0 : monthlyHours), disclaimer,
                flightTrend, woTrend, costTrend, recentAlerts, recentWo, fleet, predictive);
    }

    private double round(double v) { return Math.round(v * 100) / 100.0; }
}
