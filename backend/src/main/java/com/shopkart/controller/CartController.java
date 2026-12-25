package com.shopkart.controller;
import com.shopkart.dto.CartRequest;
import com.shopkart.entity.*;
import com.shopkart.repository.*;
import com.shopkart.util.CurrentUser;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController @RequestMapping("/api/cart")
public class CartController {
 private final CartItemRepository carts; private final ProductRepository products; private final CurrentUser current;
 public CartController(CartItemRepository c,ProductRepository p,CurrentUser u){carts=c;products=p;current=u;}

 @GetMapping public List<CartItem> get(){return carts.findByUserId(current.get().getId());}

 @PostMapping("/items")
 public CartItem add(@Valid @RequestBody CartRequest r){
  User u=current.get();
  Product p=products.findById(r.productId()).filter(Product::isActive).orElseThrow();
  CartItem i=carts.findByUserIdAndProductId(u.getId(),p.getId()).orElseGet(CartItem::new);
  int nextQty = i.getQuantity() + r.quantity();
  if(p.getStock() < nextQty) throw new IllegalArgumentException("Insufficient stock");
  i.setUser(u);
  i.setProduct(p);
  i.setQuantity(nextQty);
  if(r.selectedSize() != null && !r.selectedSize().isBlank()){
   i.setSelectedSize(r.selectedSize().trim());
  }
  return carts.save(i);
 }

 @PutMapping("/items/{productId}")
 public CartItem update(@PathVariable Long productId,@RequestBody CartRequest r){
  CartItem i=carts.findByUserIdAndProductId(current.get().getId(),productId).orElseThrow();
  if(r.quantity()<1)throw new IllegalArgumentException("Quantity must be at least 1");
  if(i.getProduct().getStock()<r.quantity())throw new IllegalArgumentException("Insufficient stock");
  i.setQuantity(r.quantity());
  if(r.selectedSize() != null && !r.selectedSize().isBlank()){
   i.setSelectedSize(r.selectedSize().trim());
  }
  return carts.save(i);
 }

 @DeleteMapping("/items/{productId}")
 public void remove(@PathVariable Long productId){
  carts.findByUserIdAndProductId(current.get().getId(),productId).ifPresent(carts::delete);
 }

 @DeleteMapping
 @Transactional
 public void clear(){
  carts.deleteByUserId(current.get().getId());
 }
}
