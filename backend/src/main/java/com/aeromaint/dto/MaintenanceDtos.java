package com.aeromaint.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class MaintenanceDtos {
    private MaintenanceDtos() {}

    public record MaintenanceTaskDto(
            Long id, String description, Double estimatedHours, String requiredCertification,
            Integer sequence, boolean active) {}

    public record ScheduleTaskRequest(
            @NotBlank String description,
            Double estimatedHours,
            String requiredCertification) {}

    public record ScheduleDto(
            Long id, Long aircraftId, String aircraftRegistration, String title, String description,
            String maintenanceType, Double intervalHours, Long intervalCycles, Integer intervalDays,
            LocalDate lastCompletedAt, LocalDate nextDueDate, Double nextDueHours, Long nextDueCycles,
            String status, List<MaintenanceTaskDto> tasks) {}

    public record ScheduleRequest(
            @NotNull Long aircraftId,
            @NotBlank String title,
            String description,
            @NotBlank String maintenanceType,
            Double intervalHours,
            Long intervalCycles,
            Integer intervalDays,
            LocalDate nextDueDate,
            Double nextDueHours,
            Long nextDueCycles,
            List<ScheduleTaskRequest> tasks) {}

    public record WorkOrderTaskDto(
            Long id, String description, boolean completed, LocalDateTime completedAt,
            String completedBy, Integer sequence) {}

    public record WorkOrderDto(
            Long id, String workOrderNumber, Long aircraftId, String aircraftRegistration,
            String type, String priority, String status, String title, String instructions,
            Long assignedTechnicianId, String assignedTechnicianName,
            String createdByName, String approvedByName, String notes,
            LocalDate dueDate, LocalDateTime createdAt, LocalDateTime startedAt,
            LocalDateTime completedAt, LocalDateTime approvedAt,
            Double estimatedHours, Double actualHours, BigDecimal laborCost, BigDecimal partsCost,
            int taskProgressPercent, List<WorkOrderTaskDto> tasks) {}

    public record WorkOrderTaskRequest(
            @NotBlank String description) {}

    public record WorkOrderRequest(
            @NotNull Long aircraftId,
            @NotBlank String type,
            @NotBlank String priority,
            @NotBlank String title,
            String instructions,
            Long assignedTechnicianId,
            LocalDate dueDate,
            Double estimatedHours,
            List<WorkOrderTaskRequest> tasks) {}

    public record WorkOrderUpdateRequest(
            String type,
            String priority,
            String title,
            String instructions,
            Long assignedTechnicianId,
            LocalDate dueDate,
            Double estimatedHours,
            String notes) {}

    public record WorkOrderStatusRequest(
            @NotBlank String status,
            Double actualHours,
            BigDecimal laborCost,
            BigDecimal partsCost,
            String notes) {}

    public record TechnicianDto(
            Long id, String employeeId, String fullName, String specialty, String certifications,
            BigDecimal hourlyRate, boolean active, Long userId, String username) {}

    public record TechnicianRequest(
            @NotBlank String employeeId,
            @NotBlank String fullName,
            String specialty,
            String certifications,
            BigDecimal hourlyRate,
            Long userId) {}

    public record InspectionDto(
            Long id, Long aircraftId, String aircraftRegistration, Long workOrderId,
            String inspectionType, Long inspectorId, String inspectorName,
            LocalDate scheduledDate, LocalDate completedDate, String status, String findings, String result) {}

    public record InspectionRequest(
            @NotNull Long aircraftId,
            Long workOrderId,
            @NotBlank String inspectionType,
            Long inspectorId,
            @NotNull LocalDate scheduledDate) {}

    public record InspectionCompleteRequest(
            @NotBlank String result,
            String findings) {}

    public record DocumentDto(
            Long id, Long aircraftId, String aircraftRegistration, Long workOrderId, Long inspectionId,
            String documentType, String title, String fileName, String contentType,
            LocalDate expiryDate, String uploadedByName, LocalDateTime uploadedAt, boolean verified) {}

    public record DocumentRequest(
            Long aircraftId,
            Long workOrderId,
            Long inspectionId,
            @NotBlank String documentType,
            @NotBlank String title,
            LocalDate expiryDate) {}
}
