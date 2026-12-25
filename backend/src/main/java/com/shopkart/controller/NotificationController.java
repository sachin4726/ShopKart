package com.shopkart.controller;

import com.shopkart.entity.NotificationLog;
import com.shopkart.repository.NotificationLogRepository;
import com.shopkart.util.CurrentUser;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class NotificationController {
    private final NotificationLogRepository notifications;
    private final CurrentUser current;

    public NotificationController(NotificationLogRepository notifications, CurrentUser current) {
        this.notifications = notifications;
        this.current = current;
    }

    @GetMapping("/notifications/my")
    public List<NotificationLog> myNotifications() {
        return notifications.findByUserIdOrderByCreatedAtDesc(current.get().getId());
    }

    @GetMapping("/admin/notifications")
    @PreAuthorize("hasRole('ADMIN')")
    public List<NotificationLog> allNotifications() {
        return notifications.findAllByOrderByCreatedAtDesc();
    }
}
