package com.aeromaint.service;

import com.aeromaint.domain.*;
import com.aeromaint.domain.Enums.AlertSeverity;
import com.aeromaint.domain.Enums.AlertStatus;
import com.aeromaint.dto.AiDtos.AlertDto;
import com.aeromaint.repository.AlertRepository;
import com.aeromaint.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class AlertService {
    private final AlertRepository alertRepository;
    private final AuditService auditService;
    private final RealtimeService realtimeService;
    private final NotificationService notificationService;

    public AlertService(AlertRepository alertRepository, AuditService auditService, RealtimeService realtimeService,
                        NotificationService notificationService) {
        this.alertRepository = alertRepository;
        this.auditService = auditService;
        this.realtimeService = realtimeService;
        this.notificationService = notificationService;
    }

    @Transactional
    public Alert create(Organization organization, Aircraft aircraft, AircraftComponent component, WorkOrder workOrder,
                        String type, AlertSeverity severity, String message) {
        Alert alert = new Alert();
        alert.setOrganization(organization);
        alert.setAircraft(aircraft);
        alert.setComponent(component);
        alert.setWorkOrder(workOrder);
        alert.setType(type);
        alert.setSeverity(severity);
        alert.setMessage(message);
        alert.setStatus(AlertStatus.OPEN);
        alertRepository.save(alert);
        realtimeService.alert(Map.of(
                "event", "ALERT_CREATED",
                "id", alert.getId(),
                "severity", alert.getSeverity().name(),
                "type", alert.getType(),
                "message", alert.getMessage(),
                "aircraft", aircraft == null ? "" : aircraft.getRegistration()
        ));
        try {
            String title = severity.name() + " alert" + (aircraft != null ? " - " + aircraft.getRegistration() : "");
            notificationService.notifyOrg(severity == AlertSeverity.CRITICAL || severity == AlertSeverity.HIGH ? "ALERT" : "WARNING",
                    title, message, "Alert", alert.getId());
        } catch (Exception ignored) { /* notification is best-effort */ }
        return alert;
    }

    @Transactional(readOnly = true)
    public List<AlertDto> list(String status, String severity) {
        Long orgId = SecurityUtils.orgId();
        AlertStatus statusFilter = status != null && !status.isBlank() ? AlertStatus.valueOf(status) : null;
        AlertSeverity sevFilter = severity != null && !severity.isBlank() ? AlertSeverity.valueOf(severity) : null;
        return alertRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId).stream()
                .filter(a -> statusFilter == null || a.getStatus() == statusFilter)
                .filter(a -> sevFilter == null || a.getSeverity() == sevFilter)
                .map(this::map)
                .toList();
    }

    @Transactional
    public AlertDto acknowledge(Long id) {
        Alert alert = load(id);
        if (alert.getStatus() == AlertStatus.OPEN) {
            alert.setStatus(AlertStatus.ACKNOWLEDGED);
            alert.setAcknowledgedAt(LocalDateTime.now());
            alertRepository.save(alert);
            auditService.record("ALERT_ACKNOWLEDGE", "Alert", id, alert.getMessage());
        }
        return map(alert);
    }

    @Transactional
    public AlertDto resolve(Long id) {
        Alert alert = load(id);
        alert.setStatus(AlertStatus.RESOLVED);
        alert.setResolvedAt(LocalDateTime.now());
        alertRepository.save(alert);
        auditService.record("ALERT_RESOLVE", "Alert", id, alert.getMessage());
        return map(alert);
    }

    private Alert load(Long id) {
        return alertRepository.findByIdAndOrganizationId(id, SecurityUtils.orgId())
                .orElseThrow(() -> new NoSuchElementException("Alert not found"));
    }

    public AlertDto map(Alert a) {
        return new AlertDto(a.getId(), a.getType(), a.getSeverity().name(), a.getStatus().name(), a.getMessage(),
                a.getAircraft() == null ? null : a.getAircraft().getId(),
                a.getAircraft() == null ? null : a.getAircraft().getRegistration(),
                a.getComponent() == null ? null : a.getComponent().getId(),
                a.getWorkOrder() == null ? null : a.getWorkOrder().getId(),
                a.getCreatedAt(), a.getAcknowledgedAt(), a.getResolvedAt());
    }
}
