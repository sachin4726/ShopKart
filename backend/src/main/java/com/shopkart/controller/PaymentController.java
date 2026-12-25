package com.shopkart.controller;

import com.shopkart.entity.Payment;
import com.shopkart.repository.PaymentRepository;
import com.shopkart.util.CurrentUser;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class PaymentController {
    private final PaymentRepository payments;
    private final CurrentUser current;

    public PaymentController(PaymentRepository payments, CurrentUser current) {
        this.payments = payments;
        this.current = current;
    }

    @GetMapping("/payments/my")
    public List<Payment> myPayments() {
        return payments.findByUser_IdOrderByCreatedAtDesc(current.get().getId());
    }

    @GetMapping("/admin/payments")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Payment> allPayments() {
        return payments.findAllByOrderByCreatedAtDesc();
    }
}
