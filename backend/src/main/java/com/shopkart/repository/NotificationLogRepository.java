package com.shopkart.repository;

import com.shopkart.entity.NotificationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationLogRepository extends JpaRepository<NotificationLog, Long> {
    List<NotificationLog> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<NotificationLog> findByOrderIdOrderByCreatedAtDesc(Long orderId);
    List<NotificationLog> findAllByOrderByCreatedAtDesc();
}
