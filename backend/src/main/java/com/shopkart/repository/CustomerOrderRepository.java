package com.shopkart.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import com.shopkart.entity.CustomerOrder;
public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {
 List<CustomerOrder> findByUserIdOrderByCreatedAtDesc(Long userId);
 List<CustomerOrder> findAllByOrderByCreatedAtDesc();
 Optional<CustomerOrder> findByTrackingNumberIgnoreCase(String trackingNumber);
 long countByUserId(Long userId);
}
