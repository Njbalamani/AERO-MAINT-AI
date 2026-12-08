package com.aeromaint.domain;

public final class Enums {
    private Enums() {}

    public enum Role { ADMIN, MAINTENANCE_MANAGER, TECHNICIAN, INSPECTOR, VIEWER }
    public enum AircraftStatus { IN_SERVICE, MAINTENANCE, AOG, RETIRED, STORED }
    public enum ComponentCategory { ENGINE, LANDING_GEAR, HYDRAULIC, AVIONICS, AIRFRAME, FUEL_SYSTEM, APU, OTHER }
    public enum ComponentStatus { INSTALLED, REMOVED, IN_MAINTENANCE, SCRAPPED, IN_STOCK }
    public enum MaintenanceType { PREVENTIVE, CORRECTIVE, SCHEDULED_INSPECTION, UNSCHEDULED }
    public enum MaintenanceScheduleStatus { ACTIVE, DUE_SOON, OVERDUE, COMPLETED, SUSPENDED }
    public enum WorkOrderType { PREVENTIVE, CORRECTIVE, INSPECTION, UNSCHEDULED, MODIFICATION }
    public enum WorkOrderStatus { OPEN, ASSIGNED, IN_PROGRESS, ON_HOLD, AWAITING_APPROVAL, COMPLETED, CANCELLED }
    public enum WorkOrderPriority { LOW, MEDIUM, HIGH, CRITICAL, AOG }
    public enum InspectionStatus { SCHEDULED, IN_PROGRESS, PASSED, FAILED, DEFERRED, OVERDUE }
    public enum DocumentType { WORK_ORDER, INSPECTION, AIRWORTHINESS_DIRECTIVE, SERVICE_BULLETIN, CERTIFICATE, MANUAL, OTHER }
    public enum HealthSource { REAL, SIMULATED, IMPORTED }
    public enum AlertSeverity { INFO, WARNING, CRITICAL }
    public enum AlertStatus { OPEN, ACKNOWLEDGED, RESOLVED }
    public enum PredictionSeverity { LOW, MEDIUM, HIGH, CRITICAL }
    public enum InventoryTransactionType { RECEIPT, ISSUE, RESERVATION, RELEASE, ADJUSTMENT, SCRAP }
    public enum PartStatus { ACTIVE, OBSOLETE, QUARANTINED }
    public enum ModelStatus { TRAINING, ACTIVE, RETIRED }
    public enum PurchaseRequestStatus { REQUESTED, APPROVED, REJECTED, ORDERED, RECEIVED, CANCELLED }
}
