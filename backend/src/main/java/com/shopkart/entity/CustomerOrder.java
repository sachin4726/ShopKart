package com.shopkart.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Entity @Table(name="orders")
public class CustomerOrder {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="user_id") private User user;
 @Column(precision=12,scale=2) private BigDecimal subtotal;
 @Column(precision=12,scale=2) private BigDecimal discountAmount=BigDecimal.ZERO;
 @Column(precision=12,scale=2) private BigDecimal shippingFee=BigDecimal.ZERO;
 @Column(nullable=false, precision=12,scale=2) private BigDecimal total;
 private String couponCode;
 @Enumerated(EnumType.STRING) private OrderStatus status=OrderStatus.PLACED;
 private String paymentStatus="DEMO_PAID";
 private String paymentMethod="CARD";
 private String paymentProvider;
 private String transactionId;
 private String upiId;
 private String customerPhone;
 private String customerEmail;
 private LocalDateTime confirmedAt;
 private String trackingNumber;
 private LocalDate estimatedDelivery;
 @Column(length=500) private String shippingAddress;
 private LocalDateTime createdAt=LocalDateTime.now();
 @OneToMany(mappedBy="order",cascade=CascadeType.ALL,orphanRemoval=true,fetch=FetchType.EAGER)
 private List<OrderLine> items=new ArrayList<>();

 public CustomerOrder() {}
 public Long getId(){return id;} public User getUser(){return user;} public void setUser(User v){user=v;}
 public BigDecimal getSubtotal(){return subtotal;} public void setSubtotal(BigDecimal v){subtotal=v;}
 public BigDecimal getDiscountAmount(){return discountAmount;} public void setDiscountAmount(BigDecimal v){discountAmount=v;}
 public BigDecimal getShippingFee(){return shippingFee;} public void setShippingFee(BigDecimal v){shippingFee=v;}
 public BigDecimal getTotal(){return total;} public void setTotal(BigDecimal v){total=v;}
 public String getCouponCode(){return couponCode;} public void setCouponCode(String v){couponCode=v;}
 public OrderStatus getStatus(){return status;} public void setStatus(OrderStatus v){status=v;}
 public String getPaymentStatus(){return paymentStatus;} public void setPaymentStatus(String v){paymentStatus=v;}
 public String getPaymentMethod(){return paymentMethod;} public void setPaymentMethod(String v){paymentMethod=v;}
 public String getPaymentProvider(){return paymentProvider;} public void setPaymentProvider(String v){paymentProvider=v;}
 public String getTransactionId(){return transactionId;} public void setTransactionId(String v){transactionId=v;}
 public String getUpiId(){return upiId;} public void setUpiId(String v){upiId=v;}
 public String getCustomerPhone(){return customerPhone;} public void setCustomerPhone(String v){customerPhone=v;}
 public String getCustomerEmail(){return customerEmail;} public void setCustomerEmail(String v){customerEmail=v;}
 public LocalDateTime getConfirmedAt(){return confirmedAt;} public void setConfirmedAt(LocalDateTime v){confirmedAt=v;}
 public String getTrackingNumber(){return trackingNumber;} public void setTrackingNumber(String v){trackingNumber=v;}
 public LocalDate getEstimatedDelivery(){return estimatedDelivery;} public void setEstimatedDelivery(LocalDate v){estimatedDelivery=v;}
 public String getShippingAddress(){return shippingAddress;} public void setShippingAddress(String v){shippingAddress=v;}
 public LocalDateTime getCreatedAt(){return createdAt;}
 public List<OrderLine> getItems(){return items;}
 public void addItem(OrderLine item){items.add(item); item.setOrder(this);}
}
