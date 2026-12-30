[README.md](https://github.com/user-attachments/files/37003372/README.md)
# CineBook: Movie Ticket Booking Backend

A Spring Boot REST API for movie ticket booking, with JWT authentication, seat locking that prevents double booking, and Razorpay (test mode) payments.

## Features

- **Authentication:** JWT login, BCrypt password hashing, `USER` and `ADMIN` roles
- **Catalogue:** movies, theatres and shows (writes are admin only)
- **Seat booking:** per-show seat rows, pessimistic locking and a unique `(show_id, seat_number)` constraint
- **Seat hold:** unpaid bookings are cancelled after 10 minutes and their seats are released
- **Payments:** Razorpay test orders, signature verification, webhook endpoint and `Idempotency-Key` on order creation
- **API safety:** request validation, centralised error handling, response DTOs, booking ownership checks

## Tech stack

Java 17 · Spring Boot 4.2 · Spring Security · Spring Data JPA (Hibernate) · MySQL 8 · JJWT · Razorpay · Maven · JUnit

## Booking flow

```
Create booking (PENDING, seats held)
        |
        +-- payment verified within 10 min --> CONFIRMED
        |
        +-- no payment ----------------------> CANCELLED (seats released)
```

Seats are numbered automatically when a show is created: `A1`-`A10`, `B1`-`B10`, and so on.

## Setup

**1. Create the database**

```sql
CREATE DATABASE MOVIEBOOKINGAPP;
```

**2. Set environment variables**

| Variable | Required | Purpose |
|---|---|---|
| `DB_USERNAME` | No (default `root`) | MySQL user |
| `DB_PASSWORD` | Yes | MySQL password |
| `JWT_SECRET` | Yes | Random string, at least 32 characters |
| `JWT_EXPIRATION` | No (default 50 minutes) | Token lifetime in milliseconds |
| `ADMIN_USERNAME`, `ADMIN_PASSWORD` | No | Creates the first admin on startup |
| `RAZORPAY_KEY_ID`, `RAZORPAY_KEY_SECRET` | For payments | Razorpay **test** keys |
| `RAZORPAY_WEBHOOK_SECRET` | For webhooks | Webhook signature secret |

Never commit real values.

**3. Run**

```bash
./mvnw spring-boot:run        # Windows: .\mvnw.cmd spring-boot:run
```

The API runs at `http://localhost:8080`.

## API

Send `Authorization: Bearer <token>` on every endpoint except login, user registration and the webhook.

| Area | Endpoint | Access |
|---|---|---|
| Auth | `POST /api/auth/registernormaluser` | Public |
| Auth | `POST /api/auth/Login` | Public |
| Admin | `POST /api/admin/registeradminuser` | Admin |
| Movies | `GET /api/movies/getAllMovies`, `/getMoviesByGenre?genre=`, `/getMoviesByLanguage?language=`, `/getMoviesByTitle?title=` | Logged in |
| Movies | `POST /api/movies/addmovie`, `PUT /updatemovie/{id}`, `DELETE /deleteMovie/{id}` | Admin |
| Theatres | `GET /api/theater/gettheaterlocation?location=` | Logged in |
| Theatres | `POST /api/theater/addTheater`, `PUT /updateTheater/{id}`, `DELETE /deletetheater/{id}` | Admin |
| Shows | `GET /api/show/getallshow`, `/getshowbymovie/{id}`, `/getshowBytheater/{id}` | Logged in |
| Shows | `POST /api/show/createshow`, `PUT /updateshow/{id}`, `DELETE /deleteshow/{id}` | Admin |
| Booking | `POST /api/booking/cretebooking` | Logged in |
| Booking | `GET /api/booking/getuserbookings/{id}`, `PUT /{id}/cancel` | Owner or admin |
| Booking | `GET /api/booking/getshowbookings/{id}`, `/getbookingbystatus/{status}` | Admin |
| Payment | `POST /api/payment/order/{bookingId}` (header `Idempotency-Key`), `POST /api/payment/verify` | Owner |
| Payment | `POST /api/payment/webhook` | Razorpay signature |

Example booking request:

```json
{ "showId": 1, "numberOfSeats": 2, "seatNumbers": ["A1", "A2"] }
```

## Trying a payment

1. Log in and create a booking.
2. Open `http://localhost:8080/pay.html`.
3. Paste the token and booking ID, then click **Pay** (within 10 minutes).

## Tests

`SeatConcurrencyTest` sends 10 parallel requests for the same seat and checks that only one booking is created. It needs a running MySQL and `DB_PASSWORD`.

```bash
./mvnw test
```

## Known limitations

- The payment and seat-expiry flows have not yet been verified end to end.
- Refunds are not automatic; payments are only marked `REFUND_REQUIRED`.
- Webhooks need a public URL, so they do not reach `localhost`.
- Idempotency covers payment order creation only.

## Planned

QR tickets, notifications, pagination and caching, Redis seat holds, Swagger docs, Docker and CI.
