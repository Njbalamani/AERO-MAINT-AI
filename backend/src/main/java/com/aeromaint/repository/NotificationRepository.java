package com.aeromaint.repository;

import com.aeromaint.domain.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findTop50ByOrganizationIdAndUserIdOrderByCreatedAtDesc(Long organizationId, Long userId);
    List<Notification> findTop50ByOrganizationIdAndUserIsNullOrderByCreatedAtDesc(Long organizationId);
    long countByOrganizationIdAndUserIdAndReadFalse(Long organizationId, Long userId);
    long countByOrganizationIdAndUserIsNullAndReadFalse(Long organizationId);
}
