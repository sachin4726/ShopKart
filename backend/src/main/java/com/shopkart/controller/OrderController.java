package com.shopkart.controller;

import com.shopkart.dto.*;
import com.shopkart.entity.*;
import com.shopkart.repository.*;
import com.shopkart.service.CouponService;
import com.shopkart.service.NotificationService;
import com.shopkart.util.CurrentUser;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api")
public class OrderController {
    private static final BigDecimal FREE_SHIPPING_THRESHOLD = BigDecimal.valueOf(999);
    private static final BigDecimal STANDARD_SHIPPING_FEE = BigDecimal.valueOf(79);

    private final CustomerOrderRepository orders;
    private final CartItemRepository carts;
    private final ProductRepository products;
    private final AddressRepository addresses;
    private final CouponRepository coupons;
    private final CouponService couponService;
    private final OrderTrackingEventRepository trackingEvents;
    private final PaymentRepository payments;
    private final NotificationLogRepository notifications;
    private final NotificationService notificationService;
    private final CurrentUser current;

    public OrderController(CustomerOrderRepository o, CartItemRepository c, ProductRepository p,
                           AddressRepository a, CouponRepository cp, CouponService cs,
                           OrderTrackingEventRepository te, PaymentRepository pay,
                           NotificationLogRepository notif, NotificationService ns, CurrentUser u) {
        this.orders = o;
        this.carts = c;
        this.products = p;
        this.addresses = a;
        this.coupons = cp;
        this.couponService = cs;
        this.trackingEvents = te;
        this.payments = pay;
        this.notifications = notif;
        this.notificationService = ns;
        this.current = u;
    }

    @PostMapping("/orders/checkout")
    @Transactional
    public CustomerOrder checkout(@RequestBody CheckoutRequest r) {
        User user = current.get();
        List<CartItem> items = carts.findByUserId(user.getId());
        if (items.isEmpty()) throw new IllegalArgumentException("Your cart is empty");

        String resolvedAddress;
        String resolvedPhone = r.customerPhone() != null ? r.customerPhone().trim() : null;
        if (r.addressId() != null) {
            Address addr = addresses.findByIdAndUserId(r.addressId(), user.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Selected address not found"));
            resolvedAddress = addr.formatted();
            if (resolvedPhone == null || resolvedPhone.isBlank()) {
                resolvedPhone = addr.getPhone();
            }
        } else if (r.shippingAddress() != null && !r.shippingAddress().isBlank()) {
            resolvedAddress = r.shippingAddress().trim();
        } else {
            throw new IllegalArgumentException("Please select or enter a shipping address");
        }
        if (resolvedPhone == null || resolvedPhone.isBlank()) {
            resolvedPhone = user.getPhone();
        }

        String paymentMethod = (r.paymentMethod() != null && !r.paymentMethod().isBlank())
                ? r.paymentMethod().trim().toUpperCase() : "UPI";

        String upiId = null;
        if ("UPI".equals(paymentMethod)) {
            if (r.upiId() == null || !r.upiId().trim().matches("^[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+$")) {
                throw new IllegalArgumentException("Please enter a valid UPI ID (e.g. name@okaxis)");
            }
            upiId = r.upiId().trim().toLowerCase();
        }

        boolean isDigitalPaid = !"COD".equals(paymentMethod);
        String txnId = "TXN-SK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String provider = (r.paymentProvider() != null && !r.paymentProvider().isBlank())
                ? r.paymentProvider().trim()
                : switch (paymentMethod) {
                    case "UPI" -> "UPI Instant";
                    case "CARD" -> "Card Gateway";
                    case "NETBANKING" -> "NetBanking";
                    default -> "Cash on Delivery";
                };

        CustomerOrder order = new CustomerOrder();
        order.setUser(user);
        order.setShippingAddress(resolvedAddress);
        order.setCustomerPhone(resolvedPhone);
        order.setCustomerEmail(user.getEmail());
        order.setPaymentMethod(paymentMethod);
        order.setPaymentProvider(provider);
        order.setTransactionId(txnId);
        order.setUpiId(upiId);
        order.setPaymentStatus(isDigitalPaid ? "PAID" : "COD_PENDING");
        order.setStatus(isDigitalPaid ? OrderStatus.CONFIRMED : OrderStatus.PLACED);
        if (isDigitalPaid) {
            order.setConfirmedAt(LocalDateTime.now());
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem ci : items) {
            Product p = products.findById(ci.getProduct().getId()).orElseThrow();
            if (p.getStock() < ci.getQuantity()) {
                throw new IllegalArgumentException("Insufficient stock for " + p.getName());
            }
            p.setStock(p.getStock() - ci.getQuantity());
            products.save(p);

            OrderLine line = new OrderLine();
            line.setProductId(p.getId());
            line.setProductName(p.getName());
            line.setSelectedSize(ci.getSelectedSize());
            line.setImageUrl(p.getImageUrl());
            line.setQuantity(ci.getQuantity());
            line.setUnitPrice(p.getPrice());
            order.addItem(line);
            subtotal = subtotal.add(p.getPrice().multiply(BigDecimal.valueOf(ci.getQuantity())));
        }

        BigDecimal discount = BigDecimal.ZERO;
        if (r.couponCode() != null && !r.couponCode().isBlank()) {
            CouponService.CouponApplication app = couponService.validateAndCalculate(r.couponCode(), subtotal);
            discount = app.discount();
            Coupon c = app.coupon();
            c.setUsedCount(c.getUsedCount() + 1);
            coupons.save(c);
            order.setCouponCode(c.getCode());
        }

        BigDecimal afterDiscount = subtotal.subtract(discount).max(BigDecimal.ZERO);
        BigDecimal shippingFee = afterDiscount.compareTo(FREE_SHIPPING_THRESHOLD) >= 0
                ? BigDecimal.ZERO : STANDARD_SHIPPING_FEE;
        BigDecimal total = afterDiscount.add(shippingFee);

        order.setSubtotal(subtotal);
        order.setDiscountAmount(discount);
        order.setShippingFee(shippingFee);
        order.setTotal(total);
        order.setEstimatedDelivery(LocalDate.now().plusDays(4));
        order.setTrackingNumber("SK-TRK-" + System.currentTimeMillis() % 100000000L);

        CustomerOrder saved = orders.save(order);
        saved.setTrackingNumber(String.format("SK-TRK-%06d", saved.getId() + 100000));
        saved = orders.save(saved);

        // Persist Payment transaction record in MySQL payments table
        Payment payment = new Payment();
        payment.setOrder(saved);
        payment.setUser(user);
        payment.setTransactionId(txnId);
        payment.setPaymentMethod(paymentMethod);
        payment.setPaymentProvider(provider);
        payment.setUpiId(upiId);
        if (r.cardLast4() != null && !r.cardLast4().isBlank()) {
            payment.setCardLast4(r.cardLast4().trim());
        }
        payment.setAmount(total);
        payment.setStatus(isDigitalPaid ? "PAID" : "PENDING");
        payment.setConfirmedInDb(isDigitalPaid);
        if (isDigitalPaid) {
            payment.setPaidAt(LocalDateTime.now());
        }
        payments.save(payment);

        trackingEvents.save(new OrderTrackingEvent(
                saved,
                OrderStatus.PLACED,
                "Order Placed",
                "Your order has been placed and received by ShopKart.",
                "ShopKart Order Hub"
        ));

        if (isDigitalPaid) {
            String payDesc = "UPI".equals(paymentMethod)
                    ? "UPI payment (" + upiId + ") verified. Transaction ID: " + txnId
                    : "Payment verified via " + provider + ". Transaction ID: " + txnId;
            trackingEvents.save(new OrderTrackingEvent(
                    saved,
                    OrderStatus.CONFIRMED,
                    "Order Confirmed",
                    payDesc,
                    "ShopKart Payment & Order DB"
            ));
            notificationService.notifyOrderEvent(saved, OrderStatus.CONFIRMED, payDesc);
        } else {
            notificationService.notifyOrderEvent(saved, OrderStatus.PLACED, "Cash on Delivery order awaiting confirmation.");
        }

        carts.deleteByUserId(user.getId());
        return saved;
    }

    @GetMapping("/orders/my")
    public List<CustomerOrder> mine() {
        return orders.findByUserIdOrderByCreatedAtDesc(current.get().getId());
    }

    @GetMapping("/orders/{id}")
    public CustomerOrder one(@PathVariable Long id) {
        CustomerOrder o = orders.findById(id).orElseThrow();
        if (!o.getUser().getId().equals(current.get().getId()) && !current.get().getRole().equals(Role.ADMIN)) {
            throw new AccessDeniedException("Forbidden");
        }
        return o;
    }

    @PostMapping("/orders/{id}/cancel")
    @Transactional
    public CustomerOrder cancel(@PathVariable Long id) {
        CustomerOrder o = orders.findById(id).orElseThrow();
        if (!o.getUser().getId().equals(current.get().getId()) && !current.get().getRole().equals(Role.ADMIN)) {
            throw new AccessDeniedException("Forbidden");
        }
        if (o.getStatus() == OrderStatus.SHIPPED || o.getStatus() == OrderStatus.OUT_FOR_DELIVERY
                || o.getStatus() == OrderStatus.DELIVERED || o.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalArgumentException("Order cannot be cancelled at stage: " + o.getStatus());
        }
        for (OrderLine line : o.getItems()) {
            if (line.getProductId() != null) {
                products.findById(line.getProductId()).ifPresent(p -> {
                    p.setStock(p.getStock() + line.getQuantity());
                    products.save(p);
                });
            }
        }
        o.setStatus(OrderStatus.CANCELLED);
        if ("PAID".equalsIgnoreCase(o.getPaymentStatus()) || "DEMO_PAID".equalsIgnoreCase(o.getPaymentStatus())) {
            o.setPaymentStatus("REFUNDED");
        }
        CustomerOrder saved = orders.save(o);
        payments.findByOrder_Id(saved.getId()).ifPresent(pay -> {
            if ("PAID".equalsIgnoreCase(pay.getStatus())) {
                pay.setStatus("REFUNDED");
                payments.save(pay);
            }
        });
        trackingEvents.save(new OrderTrackingEvent(
                saved,
                OrderStatus.CANCELLED,
                "Order Cancelled",
                "Order was cancelled and stock has been restored.",
                "ShopKart Customer Support"
        ));
        notificationService.notifyOrderEvent(saved, OrderStatus.CANCELLED, "Order cancelled and stock restored.");
        return saved;
    }

    @GetMapping("/orders/{id}/track")
    public Map<String, Object> trackById(@PathVariable Long id) {
        CustomerOrder o = one(id);
        return buildTrackingResponse(o);
    }

    @GetMapping("/orders/track/{trackingNumber}")
    public Map<String, Object> trackByNumber(@PathVariable String trackingNumber) {
        CustomerOrder o = orders.findByTrackingNumberIgnoreCase(trackingNumber.trim())
                .orElseThrow(() -> new NoSuchElementException("No order found with tracking number: " + trackingNumber));
        return buildTrackingResponse(o);
    }

    private Map<String, Object> buildTrackingResponse(CustomerOrder o) {
        List<OrderTrackingEvent> events = trackingEvents.findByOrderIdOrderByTimestampAsc(o.getId());
        if (events.isEmpty()) {
            events = List.of(new OrderTrackingEvent(o, o.getStatus(), "Order " + o.getStatus().name(),
                    "Current order status: " + o.getStatus().name(), "ShopKart Logistics"));
        }
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("id", o.getId());
        res.put("trackingNumber", o.getTrackingNumber() != null ? o.getTrackingNumber() : "SK-TRK-" + o.getId());
        res.put("status", o.getStatus());
        res.put("paymentStatus", o.getPaymentStatus());
        res.put("paymentMethod", o.getPaymentMethod());
        res.put("paymentProvider", o.getPaymentProvider());
        res.put("transactionId", o.getTransactionId());
        res.put("upiId", o.getUpiId());
        res.put("customerPhone", o.getCustomerPhone());
        res.put("customerEmail", o.getCustomerEmail());
        res.put("confirmedAt", o.getConfirmedAt());
        res.put("subtotal", o.getSubtotal() != null ? o.getSubtotal() : o.getTotal());
        res.put("discountAmount", o.getDiscountAmount() != null ? o.getDiscountAmount() : BigDecimal.ZERO);
        res.put("shippingFee", o.getShippingFee() != null ? o.getShippingFee() : BigDecimal.ZERO);
        res.put("couponCode", o.getCouponCode());
        res.put("total", o.getTotal());
        res.put("shippingAddress", o.getShippingAddress());
        res.put("estimatedDelivery", o.getEstimatedDelivery());
        res.put("createdAt", o.getCreatedAt());
        res.put("items", o.getItems());
        res.put("events", events);
        res.put("payment", payments.findByOrder_Id(o.getId()).orElse(null));
        res.put("notifications", notifications.findByOrderIdOrderByCreatedAtDesc(o.getId()));
        return res;
    }

    @GetMapping("/admin/orders")
    @PreAuthorize("hasRole('ADMIN')")
    public List<CustomerOrder> all() {
        return orders.findAllByOrderByCreatedAtDesc();
    }

    @PatchMapping("/admin/orders/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public CustomerOrder status(@PathVariable Long id, @Valid @RequestBody StatusRequest r) {
        CustomerOrder o = orders.findById(id).orElseThrow();
        o.setStatus(r.status());

        if (r.status() == OrderStatus.CONFIRMED && o.getConfirmedAt() == null) {
            o.setConfirmedAt(LocalDateTime.now());
        }
        if (r.status() == OrderStatus.DELIVERED && "COD_PENDING".equalsIgnoreCase(o.getPaymentStatus())) {
            o.setPaymentStatus("PAID");
        }
        if (r.status() == OrderStatus.CANCELLED && ("PAID".equalsIgnoreCase(o.getPaymentStatus()) || "DEMO_PAID".equalsIgnoreCase(o.getPaymentStatus()))) {
            o.setPaymentStatus("REFUNDED");
        }

        CustomerOrder saved = orders.save(o);

        payments.findByOrder_Id(saved.getId()).ifPresent(pay -> {
            if (r.status() == OrderStatus.CONFIRMED) {
                pay.setConfirmedInDb(true);
            } else if (r.status() == OrderStatus.DELIVERED && "PENDING".equalsIgnoreCase(pay.getStatus())) {
                pay.setStatus("PAID");
                pay.setPaidAt(LocalDateTime.now());
                pay.setConfirmedInDb(true);
            } else if (r.status() == OrderStatus.CANCELLED && "PAID".equalsIgnoreCase(pay.getStatus())) {
                pay.setStatus("REFUNDED");
            }
            payments.save(pay);
        });

        String title = r.status().getTitle();
        String desc = (r.note() != null && !r.note().isBlank()) ? r.note().trim() : r.status().getDefaultDescription();
        String loc = (r.location() != null && !r.location().isBlank()) ? r.location().trim() : "ShopKart Logistics Hub";

        trackingEvents.save(new OrderTrackingEvent(saved, r.status(), title, desc, loc));
        notificationService.notifyOrderEvent(saved, r.status(), desc);
        return saved;
    }
}
