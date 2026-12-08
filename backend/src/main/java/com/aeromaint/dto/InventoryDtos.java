package com.aeromaint.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class InventoryDtos {
    private InventoryDtos() {}

    public record SupplierDto(
            Long id, String name, String contactName, String email, String phone, String country, boolean active) {}

    public record SupplierRequest(
            @NotBlank String name,
            String contactName,
            String email,
            String phone,
            String country) {}

    public record SparePartDto(
            Long id, String partNumber, String name, String description, String category,
            String compatibleModel, Long supplierId, String supplierName,
            Integer quantityOnHand, Integer quantityReserved, Integer quantityAvailable,
            Integer minimumStock, BigDecimal unitCost, String location, String status,
            boolean belowMinimum) {}

    public record SparePartRequest(
            @NotBlank String partNumber,
            @NotBlank String name,
            String description,
            @NotBlank String category,
            String compatibleModel,
            Long supplierId,
            Integer minimumStock,
            BigDecimal unitCost,
            String location) {}

    public record InventoryTransactionDto(
            Long id, Long partId, String partNumber, String type, Integer quantity,
            BigDecimal unitCost, String reference, Long workOrderId, String performedByName,
            String notes, LocalDateTime createdAt) {}

    public record InventoryTransactionRequest(
            @NotNull Long partId,
            @NotBlank String type,
            @NotNull @Positive Integer quantity,
            BigDecimal unitCost,
            String reference,
            Long workOrderId,
            String notes) {}

    public record PurchaseRequestDto(
            Long id, Long partId, String partNumber, String partName, Integer quantity,
            String status, String reason, String requestedByName, String approvedByName,
            LocalDateTime createdAt, LocalDateTime approvedAt) {}

    public record PurchaseRequestCreate(
            @NotNull Long partId,
            @NotNull @Positive Integer quantity,
            String reason) {}

    public record PurchaseRequestDecision(
            @NotBlank String status) {}
}
