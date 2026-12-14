# Maid Booking Service

Spring Boot 3 / Java 17 backend for maid discovery, onboarding, booking, payment and cancellation, backed by MySQL.

## Run

```
docker compose up -d
mvn spring-boot:run
mvn test
```

Tests use an in-memory H2 database (MySQL mode). `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` override the MySQL defaults.
Swagger UI: `http://localhost:8080/swagger-ui.html`

## API

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/maids` | Onboard a maid |
| GET | `/api/maids/{id}` | Fetch a maid |
| GET | `/api/maids/search` | `locality, serviceType, from, to, minRating, maxHourlyRate, gender, skills` |
| POST | `/api/bookings` | Book (`type`: INSTANT, SCHEDULED, RECURRING) |
| GET | `/api/bookings/{id}` | Fetch a booking |
| POST | `/api/bookings/{id}/payments` | Pay all pending occurrences or the given `occurrenceIds` (`Idempotency-Key` header optional) |
| DELETE | `/api/bookings/{id}` | Cancel the whole series |
| DELETE | `/api/bookings/{id}/occurrences/{occurrenceId}` | Cancel one occurrence |

## Structure (MVC)

`controller` -> `service` -> `repository` -> `entity`, with `dto` (request/response), `enums`, `model`, `config`, `exception`, `scheduler`, and pluggable `strategy` packages (`booking`, `pricing`, `payment`, `cancellation`, `search`).

## Design

- A booking owns occurrences; each occurrence has its own slot, price, status, payment and refund, so recurring bookings are paid and cancelled per occurrence.
- Slot inventory lives in the database: a slot is taken while an occurrence is `PENDING_PAYMENT` or `CONFIRMED`; cancelling or expiring it frees the slot automatically.
- Double-booking is prevented by a pessimistic row lock on the maid while booking; recurring bookings are all-or-nothing in one transaction.
- Extension points are Spring beans collected by interface: `BookingStrategy`, `MaidFilter` (JPA Specification), `PaymentProcessor`, `PricingStrategy`, `CancellationPolicy`.
- Occurrence lifecycle: `PENDING_PAYMENT -> CONFIRMED | CANCELLED | EXPIRED`, `CONFIRMED -> CANCELLED`, enforced in `OccurrenceStatus`. Booking status is derived.
- Unpaid occurrences expire after `maid.booking.payment-hold` via a scheduled job.
- Refunds follow `maid.cancellation.*` (full 24h+ before start, partial 4h+, otherwise none).

## Assumptions

- Times are local to the server zone; maid availability is a weekly window within a single day.
- A slot cannot be cancelled once it has ended.
- Payment gateway is mocked behind `PaymentProcessor` (wallet declines above `maid.payment.wallet-limit`).

## With more time

- Flyway migrations, customer and rating entities, optimistic locking, MockMvc API tests.
