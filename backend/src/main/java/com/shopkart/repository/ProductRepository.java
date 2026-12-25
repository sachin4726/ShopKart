package com.shopkart.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import com.shopkart.entity.Product;
public interface ProductRepository extends JpaRepository<Product, Long> {
 List<Product> findByActiveTrueAndNameContainingIgnoreCase(String q);
 List<Product> findByActiveTrue();
 Optional<Product> findByNameIgnoreCase(String name);
}
