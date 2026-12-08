package com.aeromaint.service;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class RealtimeService {
    private final SimpMessagingTemplate messagingTemplate;

    public RealtimeService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void alert(Map<String, Object> payload) {
        messagingTemplate.convertAndSend("/topic/alerts", payload);
    }

    public void workOrder(Map<String, Object> payload) {
        messagingTemplate.convertAndSend("/topic/workorders", payload);
    }

    public void health(Map<String, Object> payload) {
        messagingTemplate.convertAndSend("/topic/health", payload);
    }
}
