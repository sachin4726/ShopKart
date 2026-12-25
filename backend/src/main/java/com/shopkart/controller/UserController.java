package com.shopkart.controller;

import com.shopkart.dto.PasswordChangeRequest;
import com.shopkart.dto.ProfileUpdateRequest;
import com.shopkart.entity.User;
import com.shopkart.repository.*;
import com.shopkart.util.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/profile")
public class UserController {
    private final UserRepository users;
    private final CustomerOrderRepository orders;
    private final WishlistItemRepository wishlist;
    private final AddressRepository addresses;
    private final PasswordEncoder encoder;
    private final CurrentUser current;

    public UserController(UserRepository users, CustomerOrderRepository orders, WishlistItemRepository wishlist,
                          AddressRepository addresses, PasswordEncoder encoder, CurrentUser current) {
        this.users = users;
        this.orders = orders;
        this.wishlist = wishlist;
        this.addresses = addresses;
        this.encoder = encoder;
        this.current = current;
    }

    @GetMapping
    public Map<String, Object> profile() {
        User u = current.get();
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("id", u.getId());
        res.put("name", u.getName());
        res.put("email", u.getEmail());
        res.put("role", u.getRole().name());
        res.put("phone", u.getPhone());
        res.put("gender", u.getGender());
        res.put("dateOfBirth", u.getDateOfBirth());
        res.put("createdAt", u.getCreatedAt());
        res.put("ordersCount", orders.countByUserId(u.getId()));
        res.put("wishlistCount", wishlist.countByUserId(u.getId()));
        res.put("addressesCount", addresses.countByUserId(u.getId()));
        return res;
    }

    @PutMapping
    public Map<String, Object> update(@Valid @RequestBody ProfileUpdateRequest r) {
        User u = current.get();
        u.setName(r.name().trim());
        u.setPhone(r.phone() != null ? r.phone().trim() : null);
        u.setGender(r.gender() != null ? r.gender().trim() : null);
        u.setDateOfBirth(r.dateOfBirth());
        users.save(u);
        return profile();
    }

    @PutMapping("/password")
    public Map<String, String> changePassword(@Valid @RequestBody PasswordChangeRequest r) {
        User u = current.get();
        if (!encoder.matches(r.currentPassword(), u.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        u.setPassword(encoder.encode(r.newPassword()));
        users.save(u);
        return Map.of("message", "Password updated successfully");
    }
}
