package com.shopkart.controller;

import com.shopkart.dto.ProductRequest;
import com.shopkart.dto.ReviewRequest;
import com.shopkart.entity.*;
import com.shopkart.repository.*;
import com.shopkart.util.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api")
public class ProductController {
    private final ProductRepository products;
    private final CategoryRepository categories;
    private final ReviewRepository reviews;
    private final CurrentUser current;

    public ProductController(ProductRepository p, CategoryRepository c, ReviewRepository r, CurrentUser u) {
        this.products = p;
        this.categories = c;
        this.reviews = r;
        this.current = u;
    }

    @GetMapping("/products")
    public List<Product> all(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Boolean featured,
            @RequestParam(required = false) String sort
    ) {
        List<Product> list = new ArrayList<>(products.findByActiveTrue());
        if (search != null && !search.isBlank()) {
            String q = search.trim().toLowerCase();
            list.removeIf(p -> !contains(p.getName(), q)
                    && !contains(p.getBrand(), q)
                    && !contains(p.getDescription(), q)
                    && !(p.getCategory() != null && contains(p.getCategory().getName(), q)));
        }
        if (categoryId != null) {
            list.removeIf(p -> p.getCategory() == null || !p.getCategory().getId().equals(categoryId));
        }
        if (minPrice != null) {
            list.removeIf(p -> p.getPrice().compareTo(minPrice) < 0);
        }
        if (maxPrice != null) {
            list.removeIf(p -> p.getPrice().compareTo(maxPrice) > 0);
        }
        if (Boolean.TRUE.equals(featured)) {
            list.removeIf(p -> !p.isFeatured());
        }
        if ("price_asc".equalsIgnoreCase(sort)) {
            list.sort(Comparator.comparing(Product::getPrice));
        } else if ("price_desc".equalsIgnoreCase(sort)) {
            list.sort(Comparator.comparing(Product::getPrice).reversed());
        } else if ("rating".equalsIgnoreCase(sort)) {
            list.sort(Comparator.comparing((Product p) -> p.getRating() != null ? p.getRating() : 0.0).reversed());
        } else if ("newest".equalsIgnoreCase(sort)) {
            list.sort(Comparator.comparing(Product::getId).reversed());
        }
        return list;
    }

    private boolean contains(String field, String q) {
        return field != null && field.toLowerCase().contains(q);
    }

    @GetMapping("/products/{id}")
    public Product one(@PathVariable Long id) {
        return products.findById(id).filter(Product::isActive)
                .orElseThrow(() -> new NoSuchElementException("Product not found"));
    }

    @GetMapping("/products/{id}/reviews")
    public List<Review> productReviews(@PathVariable Long id) {
        products.findById(id).filter(Product::isActive)
                .orElseThrow(() -> new NoSuchElementException("Product not found"));
        return reviews.findByProductIdOrderByCreatedAtDesc(id);
    }

    @PostMapping("/products/{id}/reviews")
    public ResponseEntity<Review> addReview(@PathVariable Long id, @Valid @RequestBody ReviewRequest r) {
        Product p = products.findById(id).filter(Product::isActive)
                .orElseThrow(() -> new NoSuchElementException("Product not found"));
        Review review = new Review();
        review.setProduct(p);
        review.setUser(current.get());
        review.setRating(r.rating());
        review.setComment(r.comment().trim());
        Review saved = reviews.save(review);

        List<Review> allReviews = reviews.findByProductIdOrderByCreatedAtDesc(id);
        double avg = allReviews.stream().mapToInt(Review::getRating).average().orElse(4.5);
        p.setRating(Math.round(avg * 10.0) / 10.0);
        p.setReviewCount(allReviews.size());
        products.save(p);

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/admin/products")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Product> allAdmin() {
        return products.findAll();
    }

    @PostMapping("/admin/products")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Product> create(@Valid @RequestBody ProductRequest r) {
        return ResponseEntity.status(201).body(products.save(map(new Product(), r)));
    }

    @PutMapping("/admin/products/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Product update(@PathVariable Long id, @Valid @RequestBody ProductRequest r) {
        return products.save(map(products.findById(id).orElseThrow(), r));
    }

    @DeleteMapping("/admin/products/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        Product p = products.findById(id).orElseThrow();
        p.setActive(false);
        products.save(p);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/admin/products/{id}/restore")
    @PreAuthorize("hasRole('ADMIN')")
    public Product restore(@PathVariable Long id) {
        Product p = products.findById(id).orElseThrow();
        p.setActive(true);
        return products.save(p);
    }

    private Product map(Product p, ProductRequest r) {
        p.setName(r.name());
        p.setDescription(r.description());
        p.setPrice(r.price());
        p.setMrp(r.mrp());
        p.setBrand(r.brand());
        p.setSizes(r.sizes());
        p.setImageUrl(r.imageUrl());
        p.setStock(r.stock());
        if (r.featured() != null) {
            p.setFeatured(r.featured());
        }
        if (r.categoryId() != null) {
            p.setCategory(categories.findById(r.categoryId()).orElseThrow());
        } else {
            p.setCategory(null);
        }
        return p;
    }
}
