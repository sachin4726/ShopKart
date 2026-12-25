package com.shopkart.repository;

import com.shopkart.entity.OrderTrackingEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderTrackingEventRepository extends JpaRepository<OrderTrackingEvent, Long> {
    List<OrderTrackingEvent> findByOrderIdOrderByTimestampAsc(Long orderId);
}
