# Seat Booking System – Backend (seat folder)

Production-ready backend API for the Seat Booking System. Built with **Java 21**, **Spring Boot 4.0.3**, **PostgreSQL**, **Spring Security + JWT**, **JPA/Hibernate**, clean architecture (Controller → Service → Repository), DTOs, validation, and concurrency-safe booking.

All backend code lives in the **seat** folder. The **frontend** folder contains the React (Vite) UI.

---

## Tech Stack

- **Java 21**
- **Spring Boot 4.0.3**
- **PostgreSQL**
- **Spring Security + JWT** (JJWT 0.12.x)
- **Spring Data JPA / Hibernate**
- **Flyway** (schema and seed migrations)
- **Validation** (Jakarta Bean Validation)
- **Global exception handling** (`@RestControllerAdvice`)
- **Scheduling** (3 PM floater-window log)

---

## Business Rules (Summary)

- **50 seats** total. **Batch A:** Mon, Wed, Fri. **Batch B:** Tue, Thu.
- One employee → **one seat per day**; booking **max 14 days** in advance; only on batch working days.
- **Before 3 PM:** Only current batch can book. **After 3 PM:** Unbooked seats become **floater** seats; other batch can book.
- **Concurrency:** `@Transactional` + **PESSIMISTIC_WRITE** lock on seat. DB: `UNIQUE(employee_id, booking_date)`, `UNIQUE(seat_id, booking_date)`.

---

## Project Structure (seat/)

```
seat/
├── pom.xml
├── README.md
└── src/main/
    ├── java/com/seat/
    │   ├── SeatApplication.java
    │   ├── config/       # Security, Booking props, Data initializer
    │   ├── controller/   # Auth, Booking, Availability, Admin, Analytics
    │   ├── dto/request/  # Login, BookSeat, ReleaseSeat
    │   ├── dto/response/ # Login, UserInfo, Booking, Seat, Availability, ApiError
    │   ├── entity/       # Employee, Batch, Seat, Booking, SystemConfig
    │   ├── exception/     # GlobalExceptionHandler, ResourceNotFound, BusinessRule
    │   ├── repository/   # JPA repos (PESSIMISTIC_WRITE on Seat)
    │   ├── scheduler/    # 3 PM floater-window
    │   ├── security/     # JWT filter, JwtService, UserDetailsServiceImpl
    │   ├── service/      # Auth, Booking, Availability, Admin, Analytics, CurrentUser
    │   └── util/         # BatchWorkingDays
    └── resources/
        ├── application.yml
        ├── application-dev.yml
        ├── application-test.yml
        └── db/migration/
            ├── V1__init_schema.sql
            └── V2__seed_data.sql
```

---

## Prerequisites

- **JDK 21**
- **Maven 3.8+**
- **PostgreSQL 14+**

---

## Setup Steps

### 1. Create PostgreSQL database

```bash
psql -U postgres -c "CREATE DATABASE seat_booking;"
```

### 2. Configure application

Edit `seat/src/main/resources/application.yml` (or use environment variables):

- `spring.datasource.url`, `username`, `password` for PostgreSQL.
- `jwt.secret`: at least 32 characters (e.g. env `JWT_SECRET`).

### 3. Run the backend

```bash
cd seat
mvn spring-boot:run
```

For dev with auto-DDL: `mvn spring-boot:run -Dspring-boot.run.profiles=dev`

**Default admin** (created on first run): **admin@company.com** / **admin123**

### 4. Verify

- **Login:** `POST http://localhost:8080/api/auth/login`  
  Body: `{"email":"admin@company.com","password":"admin123"}`  
  Use returned `accessToken` as `Authorization: Bearer <token>` for protected endpoints.

---

## API Overview

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/auth/login` | No | Login, returns JWT + user info |
| POST | `/bookings` | User | Book seat (body: seatId, bookingDate) |
| DELETE | `/bookings/release` | User | Release own booking (body: bookingDate) |
| GET | `/bookings/my` | User | My bookings (optional from, to) |
| GET | `/availability/daily?date=YYYY-MM-DD` | User | Daily availability |
| GET | `/availability/weekly?startDate=YYYY-MM-DD` | User | Weekly availability |
| GET | `/admin/seats` | Admin | List all seats |
| GET | `/admin/bookings?date=YYYY-MM-DD` | Admin | Bookings for date |
| GET | `/admin/availability/weekly?startDate=...` | Admin | Weekly availability |
| GET | `/analytics/utilization?fromDate=...&toDate=...` | Admin | Utilization analytics |

Base URL: `http://localhost:8080/api` (context-path: `/api`).

---

## Frontend

UI lives in the **frontend** folder (React + Vite + Tailwind). Run with:

```bash
cd frontend
npm install
npm run dev
```

Point the frontend API base URL to `http://localhost:8080/api`.
