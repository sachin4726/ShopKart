# ShopKart â€“ Full Stack E-Commerce

A runnable starter e-commerce application with:
- React + Vite frontend
- Java 25 + Spring Boot 3 backend
- MySQL database
- JWT authentication and CUSTOMER / ADMIN roles
- Product/category CRUD, search, cart, checkout, orders, admin dashboard
- Demo payment mode (no real money is charged)

## Requirements
- JDK 25+
- Node.js 20+
- MySQL 8+
- Maven (or use the included Maven wrapper if added by your IDE; otherwise `mvn`)

## 1. Create database
```sql
CREATE DATABASE shopkart_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

## 2. Configure backend
Edit `backend/src/main/resources/application.properties` or set environment variables:
- `DB_URL` (default `jdbc:mysql://localhost:3306/shopkart_db`)
- `DB_USERNAME` (default `root`)
- `DB_PASSWORD` (your MySQL password)
- `JWT_SECRET` (set a long random secret in production)

Run:
```bash
cd backend
mvn spring-boot:run
```
Backend: http://localhost:8080

On first startup, the app creates tables and seeds demo products plus an admin account:
- Admin: `admin@shopkart.local`
- Password: `Admin@12345`
- Customer: register through the website.

Change the seeded admin password before exposing the app publicly.

## 3. Run frontend
In another terminal:
```bash
cd frontend
npm install
npm run dev
```
Frontend: http://localhost:5173

## Demo checkout
Checkout creates an order and marks payment as `DEMO_PAID`. This is a development demonstration only. It does not process real payments. Integrate a provider such as Razorpay/Stripe with server-side signature verification before production.

## Security / production notes
This is a learning-ready full-stack implementation, not a production-audited commerce system. Before public launch:
- Use HTTPS and strong environment secrets.
- Replace demo payment with a real gateway and verify webhooks/signatures.
- Configure email verification, password reset, rate limiting, monitoring and backups.
- Use Flyway migrations instead of `ddl-auto=update`.
- Configure trusted origins and secure cookie/token storage for your deployment.
- Review tax, privacy, consumer-protection and payment requirements applicable to your region.

## Main API
- `POST /api/auth/register`, `POST /api/auth/login`
- `GET /api/products`, `GET /api/products/{id}`
- `POST /api/admin/products`, `PUT /api/admin/products/{id}`, `DELETE /api/admin/products/{id}`
- `GET /api/categories`
- `GET /api/cart`, `POST /api/cart/items`, `PUT /api/cart/items/{productId}`, `DELETE /api/cart/items/{productId}`
- `POST /api/orders/checkout`, `GET /api/orders/my`, `GET /api/orders/{id}`
- `GET /api/admin/orders`, `PATCH /api/admin/orders/{id}/status`
- `GET /api/admin/dashboard`

## Project structure
```text
backend/  Spring Boot REST API
frontend/ React storefront and admin panel
```
