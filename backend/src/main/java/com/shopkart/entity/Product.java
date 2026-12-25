package com.shopkart.entity;
import jakarta.persistence.*; import java.math.BigDecimal;
@Entity @Table(name="products")
public class Product {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String name;
 @Column(length=2000) private String description;
 @Column(nullable=false, precision=12, scale=2) private BigDecimal price;
 @Column(precision=12, scale=2) private BigDecimal mrp;
 private String brand;
 private String sizes;
 private String imageUrl;
 private Integer stock=0;
 private Double rating=4.5;
 private Integer reviewCount=0;
 private boolean featured=false;
 @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="category_id") private Category category;
 private boolean active=true;
 public Product() {}
 public Long getId(){return id;}
 public String getName(){return name;} public void setName(String v){name=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public BigDecimal getPrice(){return price;} public void setPrice(BigDecimal v){price=v;}
 public BigDecimal getMrp(){return mrp;} public void setMrp(BigDecimal v){mrp=v;}
 public String getBrand(){return brand;} public void setBrand(String v){brand=v;}
 public String getSizes(){return sizes;} public void setSizes(String v){sizes=v;}
 public String getImageUrl(){return imageUrl;} public void setImageUrl(String v){imageUrl=v;}
 public Integer getStock(){return stock;} public void setStock(Integer v){stock=v;}
 public Double getRating(){return rating;} public void setRating(Double v){rating=v;}
 public Integer getReviewCount(){return reviewCount;} public void setReviewCount(Integer v){reviewCount=v;}
 public boolean isFeatured(){return featured;} public void setFeatured(boolean v){featured=v;}
 public Category getCategory(){return category;} public void setCategory(Category v){category=v;}
 public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
}
