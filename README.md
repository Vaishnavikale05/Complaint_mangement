# Smart Complaint Management System

A full-stack web application built with **Java Spring Boot**, **Spring MVC**, **Spring Data JPA**, and **MySQL**.

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 17 + Spring Boot 3.2 |
| MVC | Spring MVC + Thymeleaf |
| ORM | Spring Data JPA + Hibernate |
| Security | Spring Security |
| Database | MySQL 8.x |
| Frontend | HTML + CSS + Bootstrap 5 |
| Build Tool | Maven |

---

## Project Structure

```
src/main/java/com/complaint/system/
├── SmartComplaintSystemApplication.java   (Main entry point)
├── model/
│   ├── User.java                          (User entity)
│   └── Complaint.java                     (Complaint entity)
├── repository/
│   ├── UserRepository.java                (JPA Repository for User)
│   └── ComplaintRepository.java           (JPA Repository for Complaint)
├── service/
│   ├── UserService.java                   (User business logic)
│   ├── ComplaintService.java              (Complaint business logic)
│   └── CustomUserDetailsService.java      (Spring Security integration)
├── controller/
│   ├── AuthController.java                (Login, Register pages)
│   ├── DashboardController.java           (Dashboard routing)
│   ├── UserComplaintController.java       (User complaint CRUD)
│   ├── AdminController.java               (Admin MVC pages)
│   ├── ComplaintRestController.java       (REST API for complaints)
│   └── UserRestController.java            (REST API for users)
├── dto/
│   ├── UserRegistrationDto.java           (Registration form DTO)
│   └── ComplaintDto.java                  (Complaint form DTO)
└── config/
    ├── SecurityConfig.java                (Spring Security config)
    └── DataInitializer.java               (Default admin/user seed)
```

---

## Setup & Running

### 1. Create MySQL Database

```sql
CREATE DATABASE complaint_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. Configure application.properties

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/complaint_db?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

### 3. Build & Run

```bash
mvn clean install
mvn spring-boot:run
```

The app starts at: **http://localhost:8080**

---

## Default Login Credentials

| Role | Username | Password |
|------|----------|----------|
| Admin | `admin` | `admin123` |
| User | `user` | `user123` |

> These are created automatically on first startup via `DataInitializer.java`.

---

## Features

### User Features
- Register a new account
- Login / Logout
- Submit complaints with title, description, category, priority
- View list of own complaints
- View complaint status and admin response
- Edit pending complaints
- Delete own pending complaints

### Admin Features
- Admin Dashboard with statistics (total, pending, in-progress, resolved, rejected)
- View and search all complaints
- Filter complaints by status
- Update complaint status with admin response
- View all registered users
- Toggle user account status (enable/disable)
- Delete users and complaints

---

## REST API Endpoints

### Complaints API (`/api/complaints`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/complaints` | Get all complaints (admin) or own (user) |
| GET | `/api/complaints/{id}` | Get single complaint |
| POST | `/api/complaints` | Create a complaint |
| PUT | `/api/complaints/{id}` | Update a complaint |
| DELETE | `/api/complaints/{id}` | Delete a complaint |
| PATCH | `/api/complaints/{id}/status` | Update status (admin only) |
| GET | `/api/complaints/stats` | Get complaint statistics |

### Users API (`/api/users`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/users` | Get all users (admin only) |
| GET | `/api/users/{id}` | Get user by ID (admin only) |
| GET | `/api/users/me` | Get current user |
| DELETE | `/api/users/{id}` | Delete user (admin only) |
| PATCH | `/api/users/{id}/toggle-status` | Toggle user status (admin only) |
| GET | `/api/users/stats` | Get user statistics (admin only) |

---

## Data Models

### User
- `id`, `fullName`, `username`, `email`, `password`, `role` (USER/ADMIN), `enabled`

### Complaint
- `id`, `title`, `description`, `category` (TECHNICAL/BILLING/SERVICE/PRODUCT/OTHER)
- `status` (PENDING/IN_PROGRESS/RESOLVED/REJECTED)
- `priority` (LOW/MEDIUM/HIGH/URGENT)
- `adminResponse`, `user` (FK), timestamps
