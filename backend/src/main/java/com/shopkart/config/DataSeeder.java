package com.shopkart.config;

import com.shopkart.entity.*;
import com.shopkart.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seed(
            UserRepository users,
            CategoryRepository categories,
            ProductRepository products,
            CouponRepository coupons,
            PasswordEncoder encoder
    ) {
        return args -> {
            if (!users.existsByEmail("admin@shopkart.local")) {
                User admin = new User("ShopKart Admin", "admin@shopkart.local", encoder.encode("Admin@12345"), Role.ADMIN);
                admin.setPhone("+91 9876543210");
                users.save(admin);
            }

            Category mens = ensureCategory(categories, "Men's Wear", "Shirts, jackets, denim and everyday menswear",
                    "https://images.unsplash.com/photo-1617137968427-85924c800a22?auto=format&fit=crop&w=800&q=80");
            Category womens = ensureCategory(categories, "Women's Wear", "Dresses, ethnic wear, tops and tailored styles",
                    "https://images.unsplash.com/photo-1483985988635-767283938640?auto=format&fit=crop&w=800&q=80");
            Category electronics = ensureCategory(categories, "Electronics", "Headphones, smartwatches, keyboards and gadgets",
                    "https://images.unsplash.com/photo-1498049794561-7780e7231661?auto=format&fit=crop&w=800&q=80");
            Category footwear = ensureCategory(categories, "Footwear", "Sneakers, running shoes and casual boots",
                    "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=800&q=80");
            Category home = ensureCategory(categories, "Home & Living", "Lighting, tableware and cozy home essentials",
                    "https://images.unsplash.com/photo-1513694203232-719a280e022f?auto=format&fit=crop&w=800&q=80");
            Category beauty = ensureCategory(categories, "Beauty & Care", "Skincare serums, grooming kits and daily care",
                    "https://images.unsplash.com/photo-1596462502278-27bfdc403348?auto=format&fit=crop&w=800&q=80");
            Category sports = ensureCategory(categories, "Sports & Fitness", "Yoga mats, bottles and workout gear",
                    "https://images.unsplash.com/photo-1517836357463-d25dfeac3438?auto=format&fit=crop&w=800&q=80");
            Category accessories = ensureCategory(categories, "Accessories", "Backpacks, sunglasses and everyday carry",
                    "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format&fit=crop&w=800&q=80");

            // Men's Wear
            ensureProduct(products, "Oxford Cotton Casual Shirt", "Breathable 100% combed cotton button-down shirt for work and weekend wear.",
                    1299, 1799, "UrbanThread", "S,M,L,XL,XXL",
                    "https://images.unsplash.com/photo-1602810318383-e386cc2a3ccf?auto=format&fit=crop&w=800&q=80", 40, mens, true, 4.6);
            ensureProduct(products, "Classic Denim Trucker Jacket", "Structured indigo washed denim jacket with twin chest pockets and brushed metal buttons.",
                    2499, 3299, "DenimCraft", "S,M,L,XL",
                    "https://images.unsplash.com/photo-1576995853123-5a10305d93c0?auto=format&fit=crop&w=800&q=80", 22, mens, true, 4.7);
            ensureProduct(products, "Slim Tapered Chino Trousers", "Stretch-twill chinos designed for all-day comfort and a clean tailored silhouette.",
                    1499, 1999, "UrbanThread", "30,32,34,36",
                    "https://images.unsplash.com/photo-1473966968600-fa801b869a1a?auto=format&fit=crop&w=800&q=80", 35, mens, false, 4.4);
            ensureProduct(products, "Pique Knit Polo T-Shirt", "Soft pique cotton polo with ribbed collar and breathable side vents.",
                    899, 1299, "NordicWear", "S,M,L,XL",
                    "https://images.unsplash.com/photo-1586363104862-3a5e2ab60d99?auto=format&fit=crop&w=800&q=80", 50, mens, false, 4.5);

            // Women's Wear
            ensureProduct(products, "Floral Wrap Midi Dress", "Lightweight flowy viscose midi dress with waist tie and subtle puff sleeves.",
                    1699, 2399, "AuraLabel", "XS,S,M,L,XL",
                    "https://images.unsplash.com/photo-1595777457583-95e059d581b8?auto=format&fit=crop&w=800&q=80", 28, womens, true, 4.8);
            ensureProduct(products, "Tailored Linen Blend Blazer", "Relaxed single-breasted blazer with notched lapels for smart casual layering.",
                    2799, 3699, "VogueLine", "S,M,L,XL",
                    "https://images.unsplash.com/photo-1591047139829-d91aecb6caea?auto=format&fit=crop&w=800&q=80", 18, womens, true, 4.7);
            ensureProduct(products, "Embroidered Cotton Kurti", "Hand-inspired pastel cotton kurti with breathable lining and delicate yoke embroidery.",
                    1199, 1699, "NoorEthnic", "S,M,L,XL,XXL",
                    "https://images.unsplash.com/photo-1610030469983-98e550d6193c?auto=format&fit=crop&w=800&q=80", 32, womens, false, 4.6);
            ensureProduct(products, "Oversized Knit Cardigan", "Cozy ribbed knit open-front cardigan ideal for crisp evenings and office AC.",
                    1599, 2199, "AuraLabel", "S,M,L",
                    "https://images.unsplash.com/photo-1434389677669-e08b4cac3105?auto=format&fit=crop&w=800&q=80", 24, womens, false, 4.5);

            // Electronics
            ensureProduct(products, "Wireless Headphones", "Comfortable wireless ANC headphones with 40-hour battery life and rich studio sound.",
                    1999, 2999, "SoundPulse", null,
                    "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=800&q=80", 30, electronics, true, 4.7);
            ensureProduct(products, "Smart Watch", "AMOLED fitness tracking smartwatch with heart-rate monitor, GPS and call alerts.",
                    2499, 3499, "PulseFit", null,
                    "https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=800&q=80", 20, electronics, true, 4.6);
            ensureProduct(products, "Mechanical RGB Keyboard", "Compact 75% hot-swappable mechanical keyboard with tactile switches and PBT keycaps.",
                    3299, 4499, "KeyForge", null,
                    "https://images.unsplash.com/photo-1595225476474-87563907a212?auto=format&fit=crop&w=800&q=80", 16, electronics, true, 4.9);
            ensureProduct(products, "Portable Bluetooth Speaker", "IPX7 waterproof 360-degree portable speaker with deep bass and 18-hour playback.",
                    2199, 2899, "SoundPulse", null,
                    "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?auto=format&fit=crop&w=800&q=80", 25, electronics, false, 4.5);
            ensureProduct(products, "20000mAh Fast Power Bank", "22.5W USB-C PD fast-charging power bank with dual output and LED percentage display.",
                    1499, 1999, "VoltCore", null,
                    "https://images.unsplash.com/photo-1609091839311-d5365f9ff1c5?auto=format&fit=crop&w=800&q=80", 45, electronics, false, 4.4);

            // Footwear
            ensureProduct(products, "Classic Sneakers", "Lightweight everyday low-top sneakers with cushioned memory foam insole.",
                    1799, 2499, "StrideLab", "7,8,9,10,11",
                    "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=800&q=80", 25, footwear, true, 4.6);
            ensureProduct(products, "Running Knit Trainers", "Breathable engineered mesh running shoes with responsive EVA midsole.",
                    2299, 2999, "StrideLab", "6,7,8,9,10",
                    "https://images.unsplash.com/photo-1460353581641-37baddab0fa2?auto=format&fit=crop&w=800&q=80", 30, footwear, false, 4.5);

            // Home & Living
            ensureProduct(products, "Minimalist LED Desk Lamp", "Touch-dimmable aluminum desk lamp with 3 color temperatures and USB charging port.",
                    1399, 1899, "LumaHome", null,
                    "https://images.unsplash.com/photo-1507473885765-e6ed057f782c?auto=format&fit=crop&w=800&q=80", 26, home, false, 4.7);
            ensureProduct(products, "Matte Ceramic Mug Set (4 Pcs)", "Hand-glazed stoneware mugs perfect for coffee, matcha or evening tea.",
                    899, 1299, "ClayHaus", null,
                    "https://images.unsplash.com/photo-1514228742587-6b1558fcca3d?auto=format&fit=crop&w=800&q=80", 38, home, false, 4.8);

            // Beauty & Care
            ensureProduct(products, "Vitamin C Brightening Serum", "15% stabilized Vitamin C + Hyaluronic Acid daily facial serum for radiant skin.",
                    699, 999, "BotaniPure", null,
                    "https://images.unsplash.com/photo-1620916566398-39f1143ab7be?auto=format&fit=crop&w=800&q=80", 50, beauty, false, 4.6);
            ensureProduct(products, "Signature Eau De Parfum 100ml", "Long-lasting woody citrus fragrance crafted for day-to-night wear.",
                    1899, 2499, "MaisonScent", null,
                    "https://images.unsplash.com/photo-1541643600914-78b084683601?auto=format&fit=crop&w=800&q=80", 20, beauty, false, 4.7);

            // Sports & Fitness
            ensureProduct(products, "Non-Slip TPE Yoga Mat (6mm)", "Eco-friendly dual-texture alignment yoga mat with carry strap.",
                    999, 1499, "ZenFlex", null,
                    "https://images.unsplash.com/photo-1601925260368-ae2f83cf8b7f?auto=format&fit=crop&w=800&q=80", 34, sports, false, 4.6);
            ensureProduct(products, "Insulated Stainless Flask 1L", "Double-wall vacuum insulated flask keeping drinks cold 24h or hot 12h.",
                    799, 1099, "HydroPeak", null,
                    "https://images.unsplash.com/photo-1602143407151-7111542de6e8?auto=format&fit=crop&w=800&q=80", 45, sports, false, 4.8);

            // Accessories
            ensureProduct(products, "Backpack", "Minimal water-resistant everyday laptop backpack with 15.6-inch padded sleeve.",
                    1299, 1799, "CarryCo", null,
                    "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format&fit=crop&w=800&q=80", 25, accessories, true, 4.6);
            ensureProduct(products, "Polarized Aviator Sunglasses", "UV400 polarized metal-frame sunglasses with protective hard case.",
                    1099, 1599, "OptiShade", null,
                    "https://images.unsplash.com/photo-1511499767150-a48a237f0083?auto=format&fit=crop&w=800&q=80", 28, accessories, false, 4.5);

            // Seed coupons
            ensureCoupon(coupons, "WELCOME10", "10% off up to ₹500 on orders above ₹499", DiscountType.PERCENT, 10, 499, 500, LocalDate.now().plusMonths(6));
            ensureCoupon(coupons, "SHOP200", "Flat ₹200 off on orders above ₹1,499", DiscountType.FLAT, 200, 1499, null, LocalDate.now().plusMonths(6));
            ensureCoupon(coupons, "MEGA20", "20% off up to ₹1,000 on orders above ₹2,999", DiscountType.PERCENT, 20, 2999, 1000, LocalDate.now().plusMonths(6));
            ensureCoupon(coupons, "FASHION15", "15% off up to ₹600 on orders above ₹999", DiscountType.PERCENT, 15, 999, 600, LocalDate.now().plusMonths(6));
        };
    }

    private Category ensureCategory(CategoryRepository repo, String name, String desc, String imageUrl) {
        return repo.findByNameIgnoreCase(name).map(c -> {
            if (c.getImageUrl() == null || c.getImageUrl().isBlank()) {
                c.setImageUrl(imageUrl);
                return repo.save(c);
            }
            return c;
        }).orElseGet(() -> repo.save(new Category(name, desc, imageUrl)));
    }

    private void ensureProduct(ProductRepository repo, String name, String desc, int price, int mrp,
                               String brand, String sizes, String image, int stock, Category c, boolean featured, double rating) {
        Product p = repo.findByNameIgnoreCase(name).orElseGet(Product::new);
        if (p.getId() == null) {
            p.setName(name);
            p.setDescription(desc);
            p.setPrice(BigDecimal.valueOf(price));
            p.setMrp(BigDecimal.valueOf(mrp));
            p.setBrand(brand);
            p.setSizes(sizes);
            p.setImageUrl(image);
            p.setStock(stock);
            p.setCategory(c);
            p.setFeatured(featured);
            p.setRating(rating);
            p.setActive(true);
            repo.save(p);
        } else {
            boolean dirty = false;
            if (p.getMrp() == null) { p.setMrp(BigDecimal.valueOf(mrp)); dirty = true; }
            if (p.getBrand() == null) { p.setBrand(brand); dirty = true; }
            if (p.getSizes() == null && sizes != null) { p.setSizes(sizes); dirty = true; }
            if (p.getRating() == null) { p.setRating(rating); dirty = true; }
            if (!p.isFeatured() && featured) { p.setFeatured(true); dirty = true; }
            if (dirty) repo.save(p);
        }
    }

    private void ensureCoupon(CouponRepository repo, String code, String desc, DiscountType type,
                              int value, int minOrder, Integer maxDiscount, LocalDate expiry) {
        if (repo.findByCodeIgnoreCase(code).isEmpty()) {
            Coupon c = new Coupon();
            c.setCode(code);
            c.setDescription(desc);
            c.setDiscountType(type);
            c.setDiscountValue(BigDecimal.valueOf(value));
            c.setMinOrderAmount(BigDecimal.valueOf(minOrder));
            if (maxDiscount != null) c.setMaxDiscountAmount(BigDecimal.valueOf(maxDiscount));
            c.setExpiryDate(expiry);
            c.setActive(true);
            repo.save(c);
        }
    }
}
