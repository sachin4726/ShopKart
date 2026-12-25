package com.shopkart.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import com.shopkart.entity.Category;
public interface CategoryRepository extends JpaRepository<Category, Long> {
 Optional<Category> findByNameIgnoreCase(String name);
}
