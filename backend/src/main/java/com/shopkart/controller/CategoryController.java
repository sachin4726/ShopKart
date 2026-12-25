package com.shopkart.controller;
import com.shopkart.entity.Category;
import com.shopkart.repository.CategoryRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController @RequestMapping("/api/categories")
public class CategoryController {
 private final CategoryRepository repo;
 public CategoryController(CategoryRepository r){repo=r;}
 @GetMapping public List<Category> all(){return repo.findAll();}
 @PostMapping @PreAuthorize("hasRole('ADMIN')") public Category create(@RequestBody Category c){return repo.save(c);}
 @PutMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public Category update(@PathVariable Long id, @RequestBody Category req){
  Category c = repo.findById(id).orElseThrow();
  c.setName(req.getName());
  c.setDescription(req.getDescription());
  c.setImageUrl(req.getImageUrl());
  return repo.save(c);
 }
 @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public ResponseEntity<?> delete(@PathVariable Long id){
  repo.deleteById(id);
  return ResponseEntity.noContent().build();
 }
}
