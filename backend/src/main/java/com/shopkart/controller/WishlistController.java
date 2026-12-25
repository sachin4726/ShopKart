package com.shopkart.controller;

import com.shopkart.entity.*;
import com.shopkart.repository.*;
import com.shopkart.util.CurrentUser;
import jakarta.transaction.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/wishlist")
public class WishlistController {
    private final WishlistItemRepository wishlist;
    private final ProductRepository products;
    private final CartItemRepository carts;
    private final CurrentUser current;

    public WishlistController(WishlistItemRepository wishlist, ProductRepository products, CartItemRepository carts, CurrentUser current) {
        this.wishlist = wishlist;
        this.products = products;
        this.carts = carts;
        this.current = current;
    }

    @GetMapping
    public List<WishlistItem> list() {
        return wishlist.findByUserIdOrderByCreatedAtDesc(current.get().getId());
    }

    @PostMapping("/{productId}")
    public WishlistItem add(@PathVariable Long productId) {
        User u = current.get();
        Product p = products.findById(productId).filter(Product::isActive)
                .orElseThrow(() -> new NoSuchElementException("Product not found"));
        return wishlist.findByUserIdAndProductId(u.getId(), productId).orElseGet(() -> {
            WishlistItem item = new WishlistItem();
            item.setUser(u);
            item.setProduct(p);
            return wishlist.save(item);
        });
    }

    @DeleteMapping("/{productId}")
    @Transactional
    public void remove(@PathVariable Long productId) {
        wishlist.deleteByUserIdAndProductId(current.get().getId(), productId);
    }

    @PostMapping("/{productId}/move-to-cart")
    @Transactional
    public Map<String, Object> moveToCart(@PathVariable Long productId) {
        User u = current.get();
        Product p = products.findById(productId).filter(Product::isActive)
                .orElseThrow(() -> new NoSuchElementException("Product not found"));
        if (p.getStock() < 1) {
            throw new IllegalArgumentException("Product is out of stock");
        }
        CartItem cartItem = carts.findByUserIdAndProductId(u.getId(), productId).orElseGet(CartItem::new);
        int nextQty = cartItem.getQuantity() + 1;
        if (p.getStock() < nextQty) {
            throw new IllegalArgumentException("Insufficient stock");
        }
        cartItem.setUser(u);
        cartItem.setProduct(p);
        cartItem.setQuantity(nextQty);
        carts.save(cartItem);
        wishlist.deleteByUserIdAndProductId(u.getId(), productId);
        return Map.of("message", "Moved to cart");
    }
}
