package com.shopkart.entity;
import jakarta.persistence.*;
@Entity @Table(name="cart_items", uniqueConstraints=@UniqueConstraint(columnNames={"user_id","product_id"}))
public class CartItem {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="user_id") private User user;
 @ManyToOne(optional=false) @JoinColumn(name="product_id") private Product product;
 private int quantity;
 private String selectedSize;
 public CartItem() {}
 public Long getId(){return id;} public User getUser(){return user;} public void setUser(User v){user=v;}
 public Product getProduct(){return product;} public void setProduct(Product v){product=v;}
 public int getQuantity(){return quantity;} public void setQuantity(int v){quantity=v;}
 public String getSelectedSize(){return selectedSize;} public void setSelectedSize(String v){selectedSize=v;}
}
