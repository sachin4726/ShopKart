package com.shopkart.controller;
import com.shopkart.entity.OrderStatus;
import com.shopkart.repository.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.*;

@RestController @RequestMapping("/api/admin") @PreAuthorize("hasRole('ADMIN')")
public class AdminController {
 private final UserRepository users;
 private final ProductRepository products;
 private final CustomerOrderRepository orders;
 private final CategoryRepository categories;
 private final CouponRepository coupons;

 public AdminController(UserRepository u, ProductRepository p, CustomerOrderRepository o, CategoryRepository c, CouponRepository cp) {
  this.users = u; this.products = p; this.orders = o; this.categories = c; this.coupons = cp;
 }

 @GetMapping("/dashboard")
 public Map<String,Object> dashboard(){
  BigDecimal revenue = orders.findAll().stream()
   .filter(o -> o.getStatus() != OrderStatus.CANCELLED)
   .map(o -> o.getTotal())
   .reduce(BigDecimal.ZERO, BigDecimal::add);
  return Map.of(
   "users", users.count(),
   "products", products.count(),
   "categories", categories.count(),
   "orders", orders.count(),
   "coupons", coupons.findByActiveTrueOrderByIdDesc().size(),
   "revenue", revenue
  );
 }
}
