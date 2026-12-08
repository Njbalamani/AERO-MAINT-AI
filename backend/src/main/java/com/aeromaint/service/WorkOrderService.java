package com.aeromaint.service;

import com.aeromaint.domain.*;
import com.aeromaint.domain.Enums.*;
import com.aeromaint.dto.MaintenanceDtos.*;
import com.aeromaint.repository.*;
import com.aeromaint.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class WorkOrderService {
    private static final Map<WorkOrderStatus, EnumSet<WorkOrderStatus>> ALLOWED = new EnumMap<>(WorkOrderStatus.class);
    static {
        ALLOWED.put(WorkOrderStatus.OPEN, EnumSet.of(WorkOrderStatus.ASSIGNED, WorkOrderStatus.IN_PROGRESS, WorkOrderStatus.CANCELLED));
        ALLOWED.put(WorkOrderStatus.ASSIGNED, EnumSet.of(WorkOrderStatus.IN_PROGRESS, WorkOrderStatus.ON_HOLD, WorkOrderStatus.CANCELLED));
        ALLOWED.put(WorkOrderStatus.IN_PROGRESS, EnumSet.of(WorkOrderStatus.ON_HOLD, WorkOrderStatus.AWAITING_APPROVAL, WorkOrderStatus.CANCELLED));
        ALLOWED.put(WorkOrderStatus.ON_HOLD, EnumSet.of(WorkOrderStatus.IN_PROGRESS, WorkOrderStatus.CANCELLED));
        ALLOWED.put(WorkOrderStatus.AWAITING_APPROVAL, EnumSet.of(WorkOrderStatus.COMPLETED, WorkOrderStatus.IN_PROGRESS));
        ALLOWED.put(WorkOrderStatus.COMPLETED, EnumSet.noneOf(WorkOrderStatus.class));
        ALLOWED.put(WorkOrderStatus.CANCELLED, EnumSet.noneOf(WorkOrderStatus.class));
    }

    private final WorkOrderRepository workOrderRepository;
    private final WorkOrderTaskRepository workOrderTaskRepository;
    private final AircraftRepository aircraftRepository;
    private final TechnicianRepository technicianRepository;
    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final MaintenanceScheduleRepository scheduleRepository;
    private final MaintenanceTaskRepository maintenanceTaskRepository;
    private final AuditService auditService;
    private final RealtimeService realtimeService;
    private final NotificationService notificationService;

    public WorkOrderService(WorkOrderRepository workOrderRepository, WorkOrderTaskRepository workOrderTaskRepository,
                            AircraftRepository aircraftRepository, TechnicianRepository technicianRepository,
                            OrganizationRepository organizationRepository, UserRepository userRepository,
                            MaintenanceScheduleRepository scheduleRepository, MaintenanceTaskRepository maintenanceTaskRepository,
                            AuditService auditService, RealtimeService realtimeService,
                            NotificationService notificationService) {
        this.workOrderRepository = workOrderRepository;
        this.workOrderTaskRepository = workOrderTaskRepository;
        this.aircraftRepository = aircraftRepository;
        this.technicianRepository = technicianRepository;
        this.organizationRepository = organizationRepository;
        this.userRepository = userRepository;
        this.scheduleRepository = scheduleRepository;
        this.maintenanceTaskRepository = maintenanceTaskRepository;
        this.auditService = auditService;
        this.realtimeService = realtimeService;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public List<WorkOrderDto> list(Long aircraftId, String status, String priority, String search) {
        Long orgId = SecurityUtils.orgId();
        List<WorkOrder> workOrders = aircraftId != null
                ? workOrderRepository.findByOrganizationIdAndAircraftIdOrderByCreatedAtDesc(orgId, aircraftId)
                : workOrderRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId);
        WorkOrderStatus statusFilter = status != null && !status.isBlank() ? WorkOrderStatus.valueOf(status) : null;
        WorkOrderPriority priorityFilter = priority != null && !priority.isBlank() ? WorkOrderPriority.valueOf(priority) : null;
        String term = search == null ? "" : search.trim().toLowerCase();
        return workOrders.stream()
                .filter(w -> statusFilter == null || w.getStatus() == statusFilter)
                .filter(w -> priorityFilter == null || w.getPriority() == priorityFilter)
                .filter(w -> term.isEmpty()
                        || w.getWorkOrderNumber().toLowerCase().contains(term)
                        || w.getTitle().toLowerCase().contains(term)
                        || w.getAircraft().getRegistration().toLowerCase().contains(term))
                .map(this::map)
                .toList();
    }

    @Transactional(readOnly = true)
    public WorkOrderDto get(Long id) {
        return map(load(id));
    }

    @Transactional
    public WorkOrderDto create(WorkOrderRequest request, boolean fromSchedule) {
        Organization org = organizationRepository.findById(SecurityUtils.orgId())
                .orElseThrow(() -> new NoSuchElementException("Organization not found"));
        Aircraft aircraft = aircraftRepository.findByIdAndOrganizationId(request.aircraftId(), SecurityUtils.orgId())
                .orElseThrow(() -> new NoSuchElementException("Aircraft not found"));
        WorkOrder wo = new WorkOrder();
        wo.setOrganization(org);
        wo.setAircraft(aircraft);
        wo.setWorkOrderNumber(nextNumber(SecurityUtils.orgId()));
        wo.setType(WorkOrderType.valueOf(request.type()));
        wo.setPriority(WorkOrderPriority.valueOf(request.priority()));
        wo.setStatus(request.assignedTechnicianId() != null ? WorkOrderStatus.ASSIGNED : WorkOrderStatus.OPEN);
        wo.setTitle(request.title());
        wo.setInstructions(request.instructions());
        wo.setDueDate(request.dueDate());
        wo.setEstimatedHours(request.estimatedHours());
        wo.setCreatedBy(currentUser());
        if (request.assignedTechnicianId() != null) {
            wo.setAssignedTechnician(technician(request.assignedTechnicianId()));
        }
        workOrderRepository.save(wo);
        if (request.tasks() != null) {
            int seq = 0;
            for (WorkOrderTaskRequest t : request.tasks()) {
                WorkOrderTask task = new WorkOrderTask();
                task.setWorkOrder(wo);
                task.setDescription(t.description());
                task.setSequence(seq++);
                workOrderTaskRepository.save(task);
            }
        }
        auditService.record("WORK_ORDER_CREATE", "WorkOrder", wo.getId(), wo.getWorkOrderNumber() + " - " + wo.getTitle());
        try { notificationService.notifyOrg("INFO", "Work order created: " + wo.getWorkOrderNumber(),
                wo.getAircraft().getRegistration() + " — " + wo.getTitle(), "WorkOrder", wo.getId()); } catch (Exception ignored) {}
        broadcast(wo);
        return map(wo);
    }

    @Transactional
    public WorkOrderDto createFromSchedule(Long scheduleId) {
        MaintenanceSchedule schedule = scheduleRepository.findByIdAndOrganizationId(scheduleId, SecurityUtils.orgId())
                .orElseThrow(() -> new NoSuchElementException("Maintenance schedule not found"));
        WorkOrderRequest request = new WorkOrderRequest(schedule.getAircraft().getId(),
                schedule.getMaintenanceType() == MaintenanceType.SCHEDULED_INSPECTION ? "INSPECTION" : "PREVENTIVE",
                "MEDIUM", "Scheduled: " + schedule.getTitle(), schedule.getDescription(), null,
                schedule.getNextDueDate(), null,
                maintenanceTaskRepository.findByScheduleIdOrderBySequenceAsc(scheduleId).stream()
                        .map(t -> new WorkOrderTaskRequest(t.getDescription())).toList());
        WorkOrderDto dto = create(request, true);
        WorkOrder wo = load(dto.id());
        wo.setMaintenanceScheduleId(scheduleId);
        workOrderRepository.save(wo);
        return map(wo);
    }

    @Transactional
    public WorkOrderDto update(Long id, WorkOrderUpdateRequest request) {
        WorkOrder wo = load(id);
        if (wo.getStatus() == WorkOrderStatus.COMPLETED || wo.getStatus() == WorkOrderStatus.CANCELLED) {
            throw new IllegalStateException("Cannot edit a completed or cancelled work order");
        }
        if (request.type() != null) wo.setType(WorkOrderType.valueOf(request.type()));
        if (request.priority() != null) wo.setPriority(WorkOrderPriority.valueOf(request.priority()));
        if (request.title() != null) wo.setTitle(request.title());
        if (request.instructions() != null) wo.setInstructions(request.instructions());
        if (request.dueDate() != null) wo.setDueDate(request.dueDate());
        if (request.estimatedHours() != null) wo.setEstimatedHours(request.estimatedHours());
        if (request.notes() != null) wo.setNotes(request.notes());
        if (request.assignedTechnicianId() != null) {
            wo.setAssignedTechnician(technician(request.assignedTechnicianId()));
            if (wo.getStatus() == WorkOrderStatus.OPEN) wo.setStatus(WorkOrderStatus.ASSIGNED);
        }
        workOrderRepository.save(wo);
        auditService.record("WORK_ORDER_UPDATE", "WorkOrder", id, "Updated " + wo.getWorkOrderNumber());
        broadcast(wo);
        return map(wo);
    }

    @Transactional
    public WorkOrderDto updateStatus(Long id, WorkOrderStatusRequest request) {
        WorkOrder wo = load(id);
        WorkOrderStatus target = WorkOrderStatus.valueOf(request.status());
        if (target == wo.getStatus()) return map(wo);
        EnumSet<WorkOrderStatus> allowed = ALLOWED.getOrDefault(wo.getStatus(), EnumSet.noneOf(WorkOrderStatus.class));
        if (!allowed.contains(target)) {
            throw new IllegalStateException("Invalid transition from " + wo.getStatus() + " to " + target);
        }
        if ((target == WorkOrderStatus.AWAITING_APPROVAL || target == WorkOrderStatus.COMPLETED) && !allTasksComplete(id)) {
            throw new IllegalStateException("All work order tasks must be completed first");
        }
        if (target == WorkOrderStatus.COMPLETED) {
            Role role = SecurityUtils.requirePrincipal().getRole();
            if (role != Role.ADMIN && role != Role.MAINTENANCE_MANAGER && role != Role.INSPECTOR) {
                throw new org.springframework.security.access.AccessDeniedException("Only managers or inspectors may approve completion");
            }
            wo.setApprovedBy(currentUser());
            wo.setApprovedAt(LocalDateTime.now());
            wo.setCompletedAt(LocalDateTime.now());
            wo.getAircraft().setLastMaintenanceDate(LocalDate.now());
            aircraftRepository.save(wo.getAircraft());
        }
        if (target == WorkOrderStatus.IN_PROGRESS && wo.getStartedAt() == null) {
            wo.setStartedAt(LocalDateTime.now());
        }
        wo.setStatus(target);
        if (request.actualHours() != null) wo.setActualHours(request.actualHours());
        if (request.laborCost() != null) wo.setLaborCost(request.laborCost());
        if (request.partsCost() != null) wo.setPartsCost(request.partsCost());
        if (request.notes() != null) wo.setNotes(request.notes());
        workOrderRepository.save(wo);
        auditService.record("WORK_ORDER_STATUS", "WorkOrder", id, wo.getWorkOrderNumber() + " -> " + target);
        try { notificationService.notifyOrg("INFO", "Work order " + wo.getWorkOrderNumber() + " → " + target.name(),
                wo.getAircraft().getRegistration() + " — " + wo.getTitle(), "WorkOrder", wo.getId()); } catch (Exception ignored) {}
        broadcast(wo);
        return map(wo);
    }

    @Transactional
    public WorkOrderTaskDto toggleTask(Long workOrderId, Long taskId, boolean completed) {
        WorkOrder wo = load(workOrderId);
        if (wo.getStatus() == WorkOrderStatus.COMPLETED || wo.getStatus() == WorkOrderStatus.CANCELLED) {
            throw new IllegalStateException("Cannot modify tasks on a closed work order");
        }
        WorkOrderTask task = workOrderTaskRepository.findById(taskId)
                .filter(t -> t.getWorkOrder().getId().equals(workOrderId))
                .orElseThrow(() -> new NoSuchElementException("Work order task not found"));
        task.setCompleted(completed);
        task.setCompletedAt(completed ? LocalDateTime.now() : null);
        task.setCompletedBy(completed ? SecurityUtils.username() : null);
        workOrderTaskRepository.save(task);
        auditService.record("WORK_ORDER_TASK", "WorkOrderTask", taskId, (completed ? "Completed: " : "Reopened: ") + task.getDescription());
        return new WorkOrderTaskDto(task.getId(), task.getDescription(), task.isCompleted(),
                task.getCompletedAt(), task.getCompletedBy(), task.getSequence());
    }

    private boolean allTasksComplete(Long workOrderId) {
        long total = workOrderTaskRepository.countByWorkOrderId(workOrderId);
        long done = workOrderTaskRepository.countByWorkOrderIdAndCompletedTrue(workOrderId);
        return total == 0 || total == done;
    }

    private User currentUser() {
        return userRepository.findByUsername(SecurityUtils.username()).orElse(null);
    }

    private Technician technician(Long id) {
        return technicianRepository.findByIdAndOrganizationId(id, SecurityUtils.orgId())
                .orElseThrow(() -> new NoSuchElementException("Technician not found"));
    }

    private String nextNumber(Long orgId) {
        long count = workOrderRepository.countByOrganizationIdAndStatusIn(orgId,
                EnumSet.allOf(WorkOrderStatus.class)) + 1;
        int year = LocalDate.now().getYear();
        for (int i = 0; i < 5000; i++) {
            String candidate = String.format("WO-%d-%04d", year, count + i);
            if (!workOrderRepository.existsByWorkOrderNumber(candidate)) return candidate;
        }
        throw new IllegalStateException("Unable to allocate work order number");
    }

    private void broadcast(WorkOrder wo) {
        realtimeService.workOrder(Map.of(
                "event", "WORK_ORDER_UPDATED",
                "id", wo.getId(),
                "number", wo.getWorkOrderNumber(),
                "status", wo.getStatus().name(),
                "priority", wo.getPriority().name(),
                "aircraft", wo.getAircraft().getRegistration()
        ));
    }

    @Transactional(readOnly = true)
    public WorkOrder load(Long id) {
        return workOrderRepository.findByIdAndOrganizationId(id, SecurityUtils.orgId())
                .orElseThrow(() -> new NoSuchElementException("Work order not found"));
    }

    public WorkOrderDto map(WorkOrder w) {
        List<WorkOrderTaskDto> tasks = workOrderTaskRepository.findByWorkOrderIdOrderBySequenceAsc(w.getId()).stream()
                .map(t -> new WorkOrderTaskDto(t.getId(), t.getDescription(), t.isCompleted(), t.getCompletedAt(),
                        t.getCompletedBy(), t.getSequence()))
                .toList();
        long total = tasks.size();
        long done = tasks.stream().filter(WorkOrderTaskDto::completed).count();
        int progress = total == 0 ? 100 : (int) Math.round(done * 100.0 / total);
        return new WorkOrderDto(w.getId(), w.getWorkOrderNumber(), w.getAircraft().getId(), w.getAircraft().getRegistration(),
                w.getType().name(), w.getPriority().name(), w.getStatus().name(), w.getTitle(), w.getInstructions(),
                w.getAssignedTechnician() == null ? null : w.getAssignedTechnician().getId(),
                w.getAssignedTechnician() == null ? null : w.getAssignedTechnician().getFullName(),
                w.getCreatedBy() == null ? null : w.getCreatedBy().getFullName(),
                w.getApprovedBy() == null ? null : w.getApprovedBy().getFullName(),
                w.getNotes(), w.getDueDate(), w.getCreatedAt(), w.getStartedAt(), w.getCompletedAt(), w.getApprovedAt(),
                w.getEstimatedHours(), w.getActualHours(), w.getLaborCost(), w.getPartsCost(), progress, tasks);
    }
}
