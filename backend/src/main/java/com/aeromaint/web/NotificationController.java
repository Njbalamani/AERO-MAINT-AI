package com.aeromaint.web;

import com.aeromaint.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public Map<String, Object> feed() { return notificationService.feed(); }

    @PostMapping("/{id}/read")
    public ResponseEntity<Map<String, String>> read(@PathVariable Long id) {
        notificationService.markRead(id);
        return ResponseEntity.ok(Map.of("status", "ok"));
    }

    @PostMapping("/read-all")
    public ResponseEntity<Map<String, String>> readAll() {
        notificationService.markAllRead();
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}
