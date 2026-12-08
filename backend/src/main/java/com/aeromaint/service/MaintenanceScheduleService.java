package com.aeromaint.service;

import com.aeromaint.domain.*;
import com.aeromaint.domain.Enums.MaintenanceScheduleStatus;
import com.aeromaint.domain.Enums.MaintenanceType;
import com.aeromaint.dto.MaintenanceDtos.*;
import com.aeromaint.repository.*;
import com.aeromaint.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class MaintenanceScheduleService {
    private final MaintenanceScheduleRepository scheduleRepository;
    private final MaintenanceTaskRepository taskRepository;
    private final AircraftRepository aircraftRepository;
    private final OrganizationRepository organizationRepository;
    private final AuditService auditService;

    public MaintenanceScheduleService(MaintenanceScheduleRepository scheduleRepository,
                                      MaintenanceTaskRepository taskRepository,
                                      AircraftRepository aircraftRepository,
                                      OrganizationRepository organizationRepository,
                                      AuditService auditService) {
        this.scheduleRepository = scheduleRepository;
        this.taskRepository = taskRepository;
        this.aircraftRepository = aircraftRepository;
        this.organizationRepository = organizationRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<ScheduleDto> list(Long aircraftId, String status) {
        Long orgId = SecurityUtils.orgId();
        List<MaintenanceSchedule> schedules = aircraftId != null
                ? scheduleRepository.findByOrganizationIdAndAircraftId(orgId, aircraftId)
                : scheduleRepository.findByOrganizationIdOrderByNextDueDateAsc(orgId);
        MaintenanceScheduleStatus filter = status != null && !status.isBlank()
                ? MaintenanceScheduleStatus.valueOf(status) : null;
        return schedules.stream()
                .filter(s -> filter == null || resolveStatus(s) == filter)
                .map(this::map)
                .toList();
    }

    @Transactional(readOnly = true)
    public ScheduleDto get(Long id) {
        return map(load(id));
    }

    @Transactional
    public ScheduleDto create(ScheduleRequest request) {
        Organization org = organizationRepository.findById(SecurityUtils.orgId())
                .orElseThrow(() -> new NoSuchElementException("Organization not found"));
        Aircraft aircraft = aircraftRepository.findByIdAndOrganizationId(request.aircraftId(), SecurityUtils.orgId())
                .orElseThrow(() -> new NoSuchElementException("Aircraft not found"));
        MaintenanceSchedule schedule = new MaintenanceSchedule();
        schedule.setOrganization(org);
        schedule.setAircraft(aircraft);
        apply(schedule, request);
        scheduleRepository.save(schedule);
        saveTasks(schedule, request.tasks());
        schedule.setStatus(resolveStatus(schedule));
        scheduleRepository.save(schedule);
        auditService.record("SCHEDULE_CREATE", "MaintenanceSchedule", schedule.getId(), schedule.getTitle());
        return map(schedule);
    }

    @Transactional
    public ScheduleDto update(Long id, ScheduleRequest request) {
        MaintenanceSchedule schedule = load(id);
        apply(schedule, request);
        schedule.setStatus(resolveStatus(schedule));
        scheduleRepository.save(schedule);
        if (request.tasks() != null) {
            taskRepository.deleteByScheduleId(id);
            saveTasks(schedule, request.tasks());
        }
        auditService.record("SCHEDULE_UPDATE", "MaintenanceSchedule", id, schedule.getTitle());
        return map(schedule);
    }

    @Transactional
    public ScheduleDto complete(Long id) {
        MaintenanceSchedule schedule = load(id);
        Aircraft aircraft = schedule.getAircraft();
        LocalDate today = LocalDate.now();
        schedule.setLastCompletedAt(today);
        if (schedule.getIntervalDays() != null) schedule.setNextDueDate(today.plusDays(schedule.getIntervalDays()));
        if (schedule.getIntervalHours() != null) schedule.setNextDueHours(aircraft.getFlightHours() + schedule.getIntervalHours());
        if (schedule.getIntervalCycles() != null) schedule.setNextDueCycles(aircraft.getFlightCycles() + schedule.getIntervalCycles());
        schedule.setStatus(resolveStatus(schedule));
        scheduleRepository.save(schedule);
        aircraft.setLastMaintenanceDate(today);
        aircraftRepository.save(aircraft);
        auditService.record("SCHEDULE_COMPLETE", "MaintenanceSchedule", id, "Completed " + schedule.getTitle());
        return map(schedule);
    }

    @Transactional
    public void delete(Long id) {
        MaintenanceSchedule schedule = load(id);
        taskRepository.deleteByScheduleId(id);
        scheduleRepository.delete(schedule);
        auditService.record("SCHEDULE_DELETE", "MaintenanceSchedule", id, schedule.getTitle());
    }

    private void apply(MaintenanceSchedule schedule, ScheduleRequest request) {
        if (!schedule.getAircraft().getId().equals(request.aircraftId())) {
            Aircraft aircraft = aircraftRepository.findByIdAndOrganizationId(request.aircraftId(), SecurityUtils.orgId())
                    .orElseThrow(() -> new NoSuchElementException("Aircraft not found"));
            schedule.setAircraft(aircraft);
        }
        schedule.setTitle(request.title());
        schedule.setDescription(request.description());
        schedule.setMaintenanceType(MaintenanceType.valueOf(request.maintenanceType()));
        schedule.setIntervalHours(request.intervalHours());
        schedule.setIntervalCycles(request.intervalCycles());
        schedule.setIntervalDays(request.intervalDays());
        schedule.setNextDueDate(request.nextDueDate());
        schedule.setNextDueHours(request.nextDueHours());
        schedule.setNextDueCycles(request.nextDueCycles());
        if (schedule.getNextDueHours() == null && schedule.getIntervalHours() != null) {
            schedule.setNextDueHours(schedule.getAircraft().getFlightHours() + schedule.getIntervalHours());
        }
        if (schedule.getNextDueCycles() == null && schedule.getIntervalCycles() != null) {
            schedule.setNextDueCycles(schedule.getAircraft().getFlightCycles() + schedule.getIntervalCycles());
        }
        if (schedule.getNextDueDate() == null && schedule.getIntervalDays() != null) {
            LocalDate base = schedule.getLastCompletedAt() != null ? schedule.getLastCompletedAt() : LocalDate.now();
            schedule.setNextDueDate(base.plusDays(schedule.getIntervalDays()));
        }
    }

    private void saveTasks(MaintenanceSchedule schedule, List<ScheduleTaskRequest> tasks) {
        if (tasks == null) return;
        int seq = 0;
        for (ScheduleTaskRequest t : tasks) {
            MaintenanceTask task = new MaintenanceTask();
            task.setSchedule(schedule);
            task.setDescription(t.description());
            task.setEstimatedHours(t.estimatedHours());
            task.setRequiredCertification(t.requiredCertification());
            task.setSequence(seq++);
            taskRepository.save(task);
        }
    }

    public MaintenanceScheduleStatus resolveStatus(MaintenanceSchedule s) {
        if (s.getStatus() == MaintenanceScheduleStatus.SUSPENDED || s.getStatus() == MaintenanceScheduleStatus.COMPLETED) {
            return s.getStatus();
        }
        LocalDate today = LocalDate.now();
        if (s.getNextDueDate() != null && s.getNextDueDate().isBefore(today)) return MaintenanceScheduleStatus.OVERDUE;
        if (s.getNextDueHours() != null && s.getAircraft().getFlightHours() >= s.getNextDueHours()) return MaintenanceScheduleStatus.OVERDUE;
        if (s.getNextDueCycles() != null && s.getAircraft().getFlightCycles() >= s.getNextDueCycles()) return MaintenanceScheduleStatus.OVERDUE;
        if (s.getNextDueDate() != null && !s.getNextDueDate().isAfter(today.plusDays(30))) return MaintenanceScheduleStatus.DUE_SOON;
        return MaintenanceScheduleStatus.ACTIVE;
    }

    private MaintenanceSchedule load(Long id) {
        return scheduleRepository.findByIdAndOrganizationId(id, SecurityUtils.orgId())
                .orElseThrow(() -> new NoSuchElementException("Maintenance schedule not found"));
    }

    public ScheduleDto map(MaintenanceSchedule s) {
        List<MaintenanceTaskDto> tasks = taskRepository.findByScheduleIdOrderBySequenceAsc(s.getId()).stream()
                .map(t -> new MaintenanceTaskDto(t.getId(), t.getDescription(), t.getEstimatedHours(),
                        t.getRequiredCertification(), t.getSequence(), t.isActive()))
                .toList();
        return new ScheduleDto(s.getId(), s.getAircraft().getId(), s.getAircraft().getRegistration(), s.getTitle(),
                s.getDescription(), s.getMaintenanceType().name(), s.getIntervalHours(), s.getIntervalCycles(),
                s.getIntervalDays(), s.getLastCompletedAt(), s.getNextDueDate(), s.getNextDueHours(),
                s.getNextDueCycles(), resolveStatus(s).name(), tasks);
    }
}
