# 📚 LuminaBooks - Premium E-Commerce Bookstore

LuminaBooks is a modern, high-performance online bookstore designed for a premium user experience. Built with **Spring Boot 4**, **Thymeleaf**, and **Spring Security**, it features a dark-themed interface with glassmorphism styling and e-commerce demo functionality.

---

## 📸 Screenshots

### 🏠 Home Page - Hero Section
![LuminaBooks Hero](screenshots/hero.png)

### ✨ Featured Collections
![Featured Books](screenshots/featured.png)

### 📂 Dynamic Catalog & Category Filtering
![Catalog](screenshots/catalog.png)

### 🛒 Modern Shopping Cart
![Shopping Cart](screenshots/cart.png)

### 📧 Newsletter & Footer
![Footer](screenshots/footer.png)

---

## 🚀 Key Features

### 🛒 E-Commerce Core
- **Interactive Shopping Cart**: Session-scoped cart with real-time updates and "Cart Badge" notifications.
- **Demo Checkout**: Records pending demo orders and reserves stock; no payment provider is connected and no charge is taken.
- **Order Management**: Customers can view their order history with detailed summaries.

### 🔍 Smart Discovery
- **Debounced Search**: Instant search suggestions as you type, matching titles and authors instantly.
- **Recommendation Engine**: Dynamic "Related Books" logic and personalized recommendations on the homepage.
- **Category Browsing**: Deep-linking category filters for easy collection exploration.

### 🛡️ Security & Administration
- **Role-Based Access**: Secure login/registration for users and a private **Admin Panel** for store management.
- **Inventory Control**: Admins can add, edit, or delete books, manage stock levels, and monitor customer orders.
- **Review System**: Authenticated users can leave ratings and text reviews, with dynamic average star calculations.

---

## 🛠️ Tech Stack

- **Backend**: Java 17, Spring Boot 4.2.1, Spring Security.
- **Database**: MySQL or MariaDB with Hibernate/JPA.
- **Frontend**: Thymeleaf, Vanilla JS, Custom CSS (Glassmorphism).
- **Icons**: Font Awesome 6.
- **Fonts**: Outfit (via Google Fonts).

---

## ⚙️ Installation & Setup

1. **Clone the repository**:
   ```bash
   git clone https://github.com/balu-01-gh/LuminaBooks-Ecommerce-SpringBoot.git
   ```

2. **Configure Database and initial admin**:
   Create the active configuration from the example if it does not exist:
   ```powershell
   if (-not (Test-Path src/main/resources/application.properties)) {
       Copy-Item src/main/resources/application.properties.example src/main/resources/application.properties
   }
   ```
   Create a MySQL database user with access to `bookstore_db`, then set the
   connection and initial admin password as environment variables. For
   PowerShell:
   ```powershell
   $env:BOOKSTORE_DB_URL = "jdbc:mariadb://localhost:3306/bookstore_db?createDatabaseIfNotExist=true&useSSL=false"
   $env:BOOKSTORE_DB_USERNAME = "your_database_user"
   $env:BOOKSTORE_DB_PASSWORD = "your_database_password"
   $env:BOOKSTORE_ADMIN_PASSWORD = "choose_a_strong_password_at_least_12_chars"
   ```
   The URL above is for XAMPP's MariaDB; keep the MySQL URL from the example
   configuration when using MySQL. Hibernate 7 requires MariaDB 10.6+ or MySQL
   8.0+, so upgrade the XAMPP database before production use.
   `BOOKSTORE_ADMIN_PASSWORD` is required only when creating the first admin
   in an empty database and must be at least 12 characters. Do not commit
   passwords or put them in source control.
   Flyway creates the schema on a fresh database; existing Hibernate-created
   databases are baselined and validated.

3. **Run the application**:
   ```bash
   mvn spring-boot:run
   ```

   Run tests with `mvn test`.

4. **Access the Store**:
   Open [http://localhost:8080](http://localhost:8080) in your browser.

---

## 👤 Admin Credentials
- **Username**: `admin`
- **Password**: The value of `BOOKSTORE_ADMIN_PASSWORD` used on the first startup with an empty database.

Checkout is demo-only: no payment provider is connected and no payment is taken.

---

Developed with ❤️ by [balu-01-gh](https://github.com/balu-01-gh)
