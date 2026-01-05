# LuminaBooks - Online Bookstore with Recommendation Engine

LuminaBooks is a modern, premium online bookstore built with a focus on robust backend architecture and personalized user experiences.

## 🚀 Teck Stack
- **Backend**: Java 17, Spring Boot 3.2
- **Persistence**: Spring Data JPA (Hibernate), MySQL 8
- **Frontend**: Thymeleaf, Vanilla CSS (Premium Glassmorphism Design)
- **Security**: Spring Security (Role-based access)
- **Build Tool**: Maven

## ✨ Core Features
- **Smart Catalog**: Advanced search and filtering by Category/Author.
- **Personalized Recommendations**: 
    - **Collaborative Filtering**: Recommends books based on purchase history of similar users.
    - **Rule-based**: Suggests related books within the same genre.
- **Secure Checkout**: Streamlined checkout process with a mock payment gateway integration.
- **Admin Dashboard**: Full CRUD management for books, categories, and authors.
- **Responsive Design**: Mobile-first approach with smooth animations.

## 🛠️ Installation & Setup

1. **Prerequisites**:
    - Java 17+
    - MySQL Server
    - Maven

2. **Database Setup**:
    - Create a database named `bookstore_db`.
    - Update `src/main/resources/application.properties` with your MySQL credentials.

3. **Running the App**:
    ```bash
    mvn spring-boot:run
    ```

4. **Access**:
    - **Public**: `http://localhost:8080`
    - **Admin Account**: `admin` / `admin123`
    - **Test User**: `john` / `password`

## 🧠 Recommendation Engine Logic
The engine uses two primary strategies:
1. **Rule-Based**: Finds books in the same `categoryId` as the current view, filtering out duplicates.
2. **Collaborative Filtering**: 
    - Analyzes the current user's purchase history.
    - Identifies other users who bought the same books.
    - Recommends the most popular books among those similar users that the current user hasn't bought yet.

---
*Developed for the Google Deepmind Advanced Agentic Coding project.*
