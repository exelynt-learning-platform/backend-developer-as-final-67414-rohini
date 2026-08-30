# Resource Booking System

A secure RESTful booking API built with **Java 17, Spring Boot, Spring Security, JWT, Spring Data JPA/Hibernate, PostgreSQL and Swagger/OpenAPI**.

## Features

- JWT authentication with `POST /auth/login`
- BCrypt password hashing
- Stateless Spring Security authentication
- `ADMIN` and `USER` roles
- ADMIN: full resource CRUD and reservation CRUD
- USER: view resources, create reservations, view/update/cancel/delete only their own reservations
- Reservation statuses: `PENDING`, `CONFIRMED`, `CANCELLED`
- Decimal reservation price using `BigDecimal`
- Reservation filtering by status/minimum price/maximum price
- Pagination with `page` and `size`
- Optional sorting, for example `sort=price,desc`
- Ownership comes from the authenticated JWT username; no `userId` is accepted in the reservation create request
- Validation and JSON error responses
- PostgreSQL persistence with JPA/Hibernate
- Swagger UI
- Seed users and sample resources
- Unit tests for security and reservation validation

## Tech Stack

Java 17 | Spring Boot 3.5.x | Spring Security 6 | JWT (JJWT) | Spring Data JPA | Hibernate | PostgreSQL | Maven | Swagger/OpenAPI

## Project Structure

```text
src/main/java/com/example/booking
├── config
│   ├── DataSeeder.java
│   └── SecurityConfig.java
├── controller
│   ├── AuthController.java
│   ├── ResourceController.java
│   └── ReservationController.java
├── dto
│   ├── ErrorResponse.java
│   ├── LoginRequest.java
│   ├── LoginResponse.java
│   ├── ReservationAdminUpdateRequest.java
│   ├── ReservationRequest.java
│   ├── ReservationResponse.java
│   ├── ResourceRequest.java
│   └── ResourceResponse.java
├── entity
│   ├── AppUser.java
│   ├── BookableResource.java
│   ├── Reservation.java
│   ├── ReservationStatus.java
│   └── Role.java
├── exception
│   ├── BadRequestException.java
│   ├── GlobalExceptionHandler.java
│   └── NotFoundException.java
├── repository
│   ├── ReservationRepository.java
│   ├── ResourceRepository.java
│   └── UserRepository.java
├── security
│   ├── CustomUserDetailsService.java
│   ├── JwtAuthenticationFilter.java
│   └── JwtService.java
└── service
    ├── AuthService.java
    ├── ReservationService.java
    └── ResourceService.java
```

## Requirements

- JDK 17+
- Maven 3.9+
- PostgreSQL 14+

## Database Setup

Create the database:

```sql
CREATE DATABASE booking_db;
```

The application uses Hibernate `ddl-auto=update`, so tables are created/updated automatically.

## Environment Variables

You can use defaults for local development or set these environment variables:

```text
DB_URL=jdbc:postgresql://localhost:5432/booking_db
DB_USERNAME=postgres
DB_PASSWORD=your_password
JWT_SECRET=replace_with_a_random_secret_at_least_32_bytes
JWT_EXPIRATION_MS=86400000
PORT=8080
```

Do not commit real database passwords or JWT secrets.

## Run in Eclipse

1. Open Eclipse.
2. Select **File -> Import -> Existing Maven Projects**.
3. Select this project folder.
4. Ensure Eclipse is using JDK 17 or newer.
5. Make sure PostgreSQL is running and the database exists.
6. Update `application.properties` or set environment variables.
7. Right-click `ResourceBookingApplication.java` -> **Run As -> Java Application**.

Or run from a terminal:

```bash
mvn clean test
mvn spring-boot:run
```

## Seed Credentials

The application creates these accounts if they do not already exist:

| Role | Username | Password |
|---|---|---|
| ADMIN | admin | Admin@123 |
| USER | user | User@123 |

Change these credentials before using the application in a real environment.

## API Endpoints

### Authentication

`POST /auth/login` — public

Request:

```json
{
  "username": "user",
  "password": "User@123"
}
```

Response:

```json
{
  "token": "<JWT>",
  "tokenType": "Bearer",
  "username": "user",
  "role": "USER"
}
```

Use the token on protected requests:

```text
Authorization: Bearer <JWT>
```

### Resources

| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/resources` | USER, ADMIN |
| GET | `/api/resources/{id}` | USER, ADMIN |
| POST | `/api/resources` | ADMIN |
| PUT | `/api/resources/{id}` | ADMIN |
| DELETE | `/api/resources/{id}` | ADMIN |

Example resource:

```json
{
  "name": "Conference Room B",
  "type": "ROOM",
  "description": "8-person meeting room",
  "available": true,
  "pricePerDay": 1800.00
}
```

### Reservations

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/reservations` | USER, ADMIN |
| GET | `/api/reservations` | USER sees own; ADMIN sees all |
| GET | `/api/reservations/{id}` | USER own only; ADMIN any |
| PUT | `/api/reservations/{id}` | USER own only |
| PATCH | `/api/reservations/{id}/cancel` | USER own only |
| DELETE | `/api/reservations/{id}` | USER own only; ADMIN any |
| PUT | `/api/reservations/{id}/admin` | ADMIN |

Reservation creation deliberately has **no `userId` field**. The service reads the username from the authenticated JWT and assigns the reservation to that user.

Request:

```json
{
  "resourceId": 1,
  "startTime": "2026-09-10T10:00:00",
  "endTime": "2026-09-10T18:00:00"
}
```

The reservation price is stored as a decimal value and is taken from the resource's `pricePerDay` at creation/update time.

ADMIN update:

```json
{
  "resourceId": 1,
  "startTime": "2026-09-10T10:00:00",
  "endTime": "2026-09-10T18:00:00",
  "status": "CONFIRMED"
}
```

### Filtering, Pagination and Sorting

Example:

```text
GET /api/reservations?page=0&size=10&status=PENDING&minPrice=1000&maxPrice=3000&sort=price,desc
```

Supported filters:

- `status=PENDING|CONFIRMED|CANCELLED`
- `minPrice=1000`
- `maxPrice=3000`
- `page=0`
- `size=10`
- `sort=price,desc`

Other useful sort fields include `price`, `startTime`, `endTime`, and `status`.

## Authorization Rules

The JWT is validated on every protected request. The application is stateless: it does not keep an HTTP session for authentication.

- Missing/invalid authentication -> `401 Unauthorized`
- Authenticated user without required role -> `403 Forbidden`
- USER reservation queries are constrained by `user.username = authenticated username`
- A USER cannot request another user's reservation by adding/changing a `userId` in JSON
- ADMIN can access all reservations

## Validation

- Required strings cannot be blank.
- Resource price cannot be negative and supports two decimal places.
- Reservation start/end times are required.
- End time must be after start time.
- Reservation start time cannot be in the past.
- Reservation status is an enum, so invalid status values are rejected.
- Page size is limited to 100.
- `minPrice` cannot be greater than `maxPrice`.

## Swagger/OpenAPI

After starting the application:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

In Swagger, first call `/auth/login`, copy the returned JWT, then use `Authorize` and enter:

```text
Bearer <JWT>
```

## Example Test Flow

1. Login as `user`.
2. GET resources.
3. Create a reservation without `userId`.
4. GET reservations and confirm only the logged-in user's reservation appears.
5. Login as `admin`.
6. GET reservations and confirm all reservations are visible.
7. Create/update/delete a resource as ADMIN.
8. Try a resource POST using the USER token and confirm `403`.
9. Try accessing another user's reservation with a USER token and confirm it is not returned.
10. Test filtering, pagination and sorting.

## Testing

Run:

```bash
mvn test
```

The included tests cover invalid reservation times and role/user loading. For an evaluation submission, add MockMvc integration tests for login, USER/ADMIN endpoint access, reservation ownership, filtering and pagination.

## HTTP Status Codes

- `200 OK` — successful read/update/login
- `201 Created` — successful create
- `204 No Content` — successful delete
- `400 Bad Request` — validation/business-rule error
- `401 Unauthorized` — missing/invalid authentication
- `403 Forbidden` — insufficient role
- `404 Not Found` — resource/reservation/user not found
