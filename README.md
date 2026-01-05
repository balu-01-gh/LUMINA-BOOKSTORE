# 📚 LuminaBooks - Premium E-Commerce Bookstore

LuminaBooks is a modern, high-performance online bookstore designed for a premium user experience. Built with **Spring Boot 3**, **Thymeleaf**, and **Spring Security**, it features a stunning dark-themed interface with glassmorphism aesthetics and advanced e-commerce functionalities.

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
- **Simulated Payment Gateway**: A smooth, interactive payment simulation with a modern loading overlay for a realistic checkout experience.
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

- **Backend**: Java 17, Spring Boot 3.2, Spring Security.
- **Database**: MySQL with Hibernate/JPA.
- **Frontend**: Thymeleaf, Vanilla JS, Custom CSS (Glassmorphism).
- **Icons**: Font Awesome 6.
- **Fonts**: Outfit (via Google Fonts).

---

## ⚙️ Installation & Setup

1. **Clone the repository**:
   ```bash
   git clone https://github.com/balu-01-gh/LuminaBooks-Ecommerce-SpringBoot.git
   ```

2. **Configure Database**:
   Update `src/main/resources/application.properties` with your MySQL credentials:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/bookstore_db
   spring.datasource.username=your_username
   spring.datasource.password=your_password
   ```

3. **Run the application**:
   ```bash
   mvn spring-boot:run
   ```

4. **Access the Store**:
   Open [http://localhost:8080](http://localhost:8080) in your browser.

---

## 👤 Admin Credentials
- **Username**: `admin`
- **Password**: (See `application.properties`)

---

Developed with ❤️ by [balu-01-gh](https://github.com/balu-01-gh)
