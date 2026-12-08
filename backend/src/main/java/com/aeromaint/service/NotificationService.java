package com.aeromaint.service;

import com.aeromaint.domain.Notification;
import com.aeromaint.domain.User;
import com.aeromaint.repository.NotificationRepository;
import com.aeromaint.repository.UserRepository;
import com.aeromaint.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class NotificationService {
    private final NotificationRepository notifications;
    private final UserRepository users;

    public NotificationService(NotificationRepository notifications, UserRepository users) {
        this.notifications = notifications;
        this.users = users;
    }

    @Transactional
    public Notification notifyOrg(String kind, String title, String message, String entityType, Long entityId) {
        User actor = currentUser();
        Notification n = new Notification();
        n.setOrganization(actor.getOrganization());
        n.setUser(null);
        n.setKind(kind);
        n.setTitle(title);
        n.setMessage(message);
        n.setEntityType(entityType);
        n.setEntityId(entityId);
        n.setRead(false);
        return notifications.save(n);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> feed() {
        User me = currentUser();
        List<Notification> orgWide = notifications.findTop50ByOrganizationIdAndUserIsNullOrderByCreatedAtDesc(me.getOrganization().getId());
        List<Notification> mine = notifications.findTop50ByOrganizationIdAndUserIdOrderByCreatedAtDesc(me.getOrganization().getId(), me.getId());
        List<Notification> merged = new ArrayList<>(orgWide.size() + mine.size());
        merged.addAll(orgWide);
        merged.addAll(mine);
        merged.sort(Comparator.comparing(Notification::getCreatedAt).reversed());
        if (merged.size() > 50) merged = merged.subList(0, 50);
        long unread = notifications.countByOrganizationIdAndUserIsNullAndReadFalse(me.getOrganization().getId())
                + notifications.countByOrganizationIdAndUserIdAndReadFalse(me.getOrganization().getId(), me.getId());
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("unread", unread);
        out.put("items", merged.stream().map(this::toDto).toList());
        return out;
    }

    @Transactional
    public void markRead(Long id) {
        User me = currentUser();
        Notification n = notifications.findById(id).orElseThrow(() -> new NoSuchElementException("Notification not found"));
        if (!n.getOrganization().getId().equals(me.getOrganization().getId())) throw new NoSuchElementException("Notification not found");
        if (n.getUser() != null && !n.getUser().getId().equals(me.getId())) throw new NoSuchElementException("Notification not found");
        if (!n.isRead()) { n.setRead(true); n.setReadAt(LocalDateTime.now()); notifications.save(n); }
    }

    @Transactional
    public void markAllRead() {
        User me = currentUser();
        List<Notification> orgWide = notifications.findTop50ByOrganizationIdAndUserIsNullOrderByCreatedAtDesc(me.getOrganization().getId());
        List<Notification> mine = notifications.findTop50ByOrganizationIdAndUserIdOrderByCreatedAtDesc(me.getOrganization().getId(), me.getId());
        LocalDateTime now = LocalDateTime.now();
        for (Notification n : orgWide) { if (!n.isRead()) { n.setRead(true); n.setReadAt(now); } }
        for (Notification n : mine) { if (!n.isRead()) { n.setRead(true); n.setReadAt(now); } }
        notifications.saveAll(orgWide);
        notifications.saveAll(mine);
    }

    private Map<String, Object> toDto(Notification n) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", n.getId());
        m.put("kind", n.getKind());
        m.put("title", n.getTitle());
        m.put("message", n.getMessage());
        m.put("entityType", n.getEntityType());
        m.put("entityId", n.getEntityId());
        m.put("read", n.isRead());
        m.put("createdAt", n.getCreatedAt());
        return m;
    }

    private User currentUser() {
        return users.findByUsername(SecurityUtils.username()).orElseThrow(() -> new NoSuchElementException("User not found"));
    }
}
