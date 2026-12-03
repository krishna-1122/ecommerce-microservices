# Java Spring Boot E-Commerce Microservices

Complete multi-module Maven project using **Java 21**, **Spring Boot 4.2.0**, **Spring Cloud 2026.0.0**, and **MySQL 8.x**, plus a responsive frontend (`frontend/index.html`) supporting Sign Up, Sign In, All Products, Cart, Checkout, and Simulated/Razorpay-ready Payment Gateway.

## Services & Ports
| Service | Port | Database | Description |
| :--- | :--- | :--- | :--- |
| `discovery-server` | `8761` | - | Netflix Eureka Service Registry |
| `api-gateway` | `8080` | - | Spring Cloud Gateway + JWT Filter + CORS |
| `auth-service` | `8081` | `auth_db` | User Registration (Sign Up) & Login (Sign In / JWT) |
| `product-service` | `8082` | `product_db` | Product Catalog & Auto-seeded Sample Products |
| `inventory-service` | `8083` | `inventory_db` | Stock Availability, Reserve & Deduct |
| `cart-service` | `8084` | `cart_db` | User Shopping Cart CRUD |
| `order-service` | `8085` | `order_db` | Checkout Orchestration & Order History |
| `payment-service` | `8086` | `payment_db` | Payment Initiation, Gateway Callback & Confirmation |
| `frontend` | `3000` (or static) | - | Single-page HTML/JS Storefront |

## Quick Local Run (Without Docker First)
1. Start MySQL 8 locally on `localhost:3306` (`root` / `root`) and execute `init.sql`.
2. Build all services from the root folder:
   ```bash
   mvn clean package -DskipTests
   ```
3. Start services in order (in separate terminals):
   ```bash
   java -jar discovery-server/target/discovery-server-1.0.0.jar
   java -jar api-gateway/target/api-gateway-1.0.0.jar
   java -jar auth-service/target/auth-service-1.0.0.jar
   java -jar product-service/target/product-service-1.0.0.jar
   java -jar inventory-service/target/inventory-service-1.0.0.jar
   java -jar cart-service/target/cart-service-1.0.0.jar
   java -jar order-service/target/order-service-1.0.0.jar
   java -jar payment-service/target/payment-service-1.0.0.jar
   ```
4. Serve `frontend/` (`npx serve frontend` or `python3 -m http.server 3000 -d frontend`) and open `http://localhost:3000`.
# ecommerce-microservices
