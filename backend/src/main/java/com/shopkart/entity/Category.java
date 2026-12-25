package com.shopkart.entity;
import jakarta.persistence.*;
@Entity @Table(name="categories")
public class Category {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false, unique=true) private String name;
 private String description;
 private String imageUrl;
 public Category() {}
 public Category(String name, String description) { this.name=name; this.description=description; }
 public Category(String name, String description, String imageUrl) { this.name=name; this.description=description; this.imageUrl=imageUrl; }
 public Long getId(){return id;} public String getName(){return name;} public void setName(String v){name=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public String getImageUrl(){return imageUrl;} public void setImageUrl(String v){imageUrl=v;}
}
