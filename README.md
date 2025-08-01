
# 📝 Spring Boot Blog Application

A full-featured blog API built with Spring Boot, featuring JWT authentication, post management, comments, likes, and Swagger documentation.

---

## 📘 Project Overview

This project is a **RESTful blog backend** built with Spring Boot. It showcases:

- Secure JWT authentication (Access & Refresh Token)
- Full CRUD for posts and comments
- Like functionality
- Role-based access control
- OpenAPI documentation (Swagger UI)

---

## 🚀 Features

### 🔐 Authentication & Authorization

- JWT-based authentication (`accessToken`, `refreshToken`)
- User registration & login
- Token refresh & logout
- Password encryption using BCrypt
- Role-based API access

### 📝 Blog Posts

- Create / Read / Update / Delete (CRUD)
- Pagination & sorting
- Keyword-based searching
- User-ownership validation

### 💬 Comments

- Comment on posts
- Edit & delete own comments
- Pagination for large comment lists

### ❤️ Likes

- Like/unlike functionality
- Prevent multiple likes by same user
- Count likes per post

### 📖 API Documentation

- Swagger/OpenAPI 3 integration
- Visual docs for all endpoints
- Example requests and responses

---

## 🛠 Tech Stack

| Tech | Purpose |
|------|---------|
| Spring Boot | Core backend framework |
| Spring Security | Authentication & authorization |
| Spring Data JPA | ORM with Hibernate |
| MySQL | Database |
| JWT | Token-based security |
| Swagger UI | API documentation |
| Lombok | Reduce boilerplate |
| Maven | Dependency management |

---

## ⚙️ Setup Guide

### 📥 Clone the Project

```bash
git clone <repository-url>
cd blog
```

### 🛢 Configure Database

Create a MySQL database named `blog`, or use any name you want.  
Then update `application.yml` like so:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/blog?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true
    username: root
    password: Nham3112@
```

### 🔐 Configure JWT

In `application.yml`, update:

```yaml
app:
  jwt:
    secret: your_256bit_hex_secret_key
    expiration:
      access: 900000      # 15 minutes
      refresh: 2592000000 # 30 days
```

---

## ▶️ Run the Application

```bash
./mvnw clean install
./mvnw spring-boot:run
```

---

## 🔐 Authentication Flow

| Step        | Method | Endpoint |
|-------------|--------|----------|
| Register    | POST   | `/api/v1/auth/register` |
| Login       | POST   | `/api/v1/auth/login` |
| Use token   | Header | `Authorization: Bearer <accessToken>` |
| Refresh     | POST   | `/api/v1/auth/refresh?refreshToken=xxx` |
| Logout      | POST   | `/api/v1/auth/logout?refreshToken=xxx` |

---

## 🔎 API Testing Options

### ✅ Swagger UI

1. Run the app
2. Go to:  
   **http://localhost:8080/api/swagger-ui/index.html**
3. Authenticate using `/api/v1/auth/login`
4. Click `Authorize` and paste your JWT token

### ✅ Postman (Optional)

- Use this environment:
  ```json
  {
    "baseUrl": "http://localhost:8080/api",
    "accessToken": "<paste-your-token-here>"
  }
  ```
- Test endpoints manually

---

## 📄 Key API Endpoints

### 🛡 Authentication

```
POST /api/v1/auth/register
POST /api/v1/auth/login
POST /api/v1/auth/refresh
POST /api/v1/auth/logout
```

### 📝 Posts

```
GET    /api/v1/posts
POST   /api/v1/posts
GET    /api/v1/posts/{id}
PUT    /api/v1/posts/{id}
DELETE /api/v1/posts/{id}
GET    /api/v1/posts/search?keyword=example
```

### 💬 Comments

```
GET    /api/v1/posts/{postId}/comments
POST   /api/v1/posts/{postId}/comments
PUT    /api/v1/posts/{postId}/comments/{commentId}
DELETE /api/v1/posts/{postId}/comments/{commentId}
```

### ❤️ Likes

```
POST   /api/v1/posts/{postId}/likes
DELETE /api/v1/posts/{postId}/likes
```

---

## 🐳 Docker Support

### ✅ Build & Run Docker Image

```bash
docker build -t blog-app .
docker run -p 8080:8080 blog-app
```

### ✅ Using Docker Compose

```bash
docker-compose up -d    # Start app + database
docker-compose down     # Stop all containers
```

