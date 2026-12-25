package com.shopkart.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import com.shopkart.entity.CartItem;
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
 List<CartItem> findByUserId(Long userId); Optional<CartItem> findByUserIdAndProductId(Long userId, Long productId); void deleteByUserId(Long userId);
}
