# Payment Scheduler

A Spring Boot REST API for scheduling credit card payments. It supports one-time and recurring payments, applies late fees, and runs a nightly batch job that charges due payments, retries failures and pauses a payment after three failed attempts.

Built to practice the backend patterns used in real payment systems: layered design, business rules in the service layer, an audit trail of every attempt, and an idempotent batch.

## Tech stack

- Java 21, Spring Boot 4
- Spring Web MVC (REST), Spring Data JPA / Hibernate, Bean Validation
- MySQL 8
- JUnit 5 + Mockito
- Maven

## Architecture

```
Controller  →  Service  →  Repository  →  MySQL
(REST, DTOs)   (business    (Spring Data
               rules)        JPA)

BatchScheduler (@Scheduled, 2 AM) ──► BatchService
```

- **Controllers** handle HTTP only and return response DTOs, so customer email and phone never appear in payment responses.
- **Services** hold every business rule, so the REST API and the nightly batch follow the same rules.
- **GlobalExceptionHandler** turns exceptions into clean JSON errors (404, 400, 409, 500).

## Database

```
customer 1 ──< scheduled_payment 1 ──< payment_attempt >── 1 batch_run
```

| Table | Purpose |
|---|---|
| `customer` | Customer details and active flag |
| `scheduled_payment` | Amount, card last 4, channel, frequency, due date, next run date, status, failed attempts |
| `batch_run` | One row per batch: run date, start/finish time, total, succeeded and failed counts |
| `payment_attempt` | One row per charge attempt, linked to its payment and batch run |

The schema is in [`sql/createtables.sql`](sql/createtables.sql).

## Business rules

| Rule | Behaviour |
|---|---|
| Late fee | Scheduled **after** the due date → $25.00 late fee and a warning in the response. On the due date is still on time. |
| Inactive customers | Cannot schedule new payments (400). |
| Cancel | Soft cancel: status becomes `CANCELLED` and the row is kept for audit. Cancelling twice → 400. |
| Batch extract | Picks up `ACTIVE` payments whose next run date is the batch date. |
| Success | Next run date moves by frequency: `WEEKLY` +1 week, `TWICE_A_MONTH` +15 days, `MONTHLY` +1 month, `ONE_TIME` → no next run. |
| Failure | Retried the next day. After **3** failures in a row the payment is `PAUSED`. |
| Audit trail | Every attempt is saved as its own row with status and failure reason. |
| Idempotent | Rerunning a batch for the same date charges nobody twice. |

Card charging is simulated: a card ending in `0000` is declined, any other card succeeds.

## API

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/customers` | All customers |
| GET | `/api/customers/{id}` | One customer |
| POST | `/api/customers` | Create a customer |
| POST | `/api/customers/{customerId}/payments` | Schedule a payment |
| GET | `/api/customers/{customerId}/payments` | A customer's payments |
| GET | `/api/payments/{id}` | One payment |
| DELETE | `/api/payments/{id}` | Cancel a payment (soft) |
| POST | `/api/batch/run?date=2026-12-10` | Run the batch for a date (defaults to today) |
| GET | `/api/payments/{id}/attempts` | Every attempt for a payment |

### Example: schedule a payment

`POST /api/customers/2/payments`

```json
{
  "amount": 75.00,
  "cardLast4": "4242",
  "channel": "ONLINE",
  "createdBy": "SELF",
  "frequency": "MONTHLY",
  "dueDate": "2026-12-15",
  "scheduledDate": "2026-12-13"
}
```

Response `201 Created`:

```json
{
  "id": 7,
  "customerId": 2,
  "customerName": "Tripti Sharma",
  "amount": 75.00,
  "lateFee": 0.00,
  "cardLast4": "4242",
  "channel": "ONLINE",
  "createdBy": "SELF",
  "frequency": "MONTHLY",
  "dueDate": "2026-12-15",
  "scheduledDate": "2026-12-13",
  "nextRunDate": "2026-12-13",
  "status": "ACTIVE",
  "failedAttempts": 0
}
```

### Example: error

```json
{
  "status": 404,
  "message": "Payment id 999 not found",
  "timestamp": "2026-12-04T10:15:30"
}
```

## Running locally

1. Start MySQL and create a user:
   ```sql
   CREATE USER 'springstudent'@'localhost' IDENTIFIED BY 'springstudent';
   GRANT ALL PRIVILEGES ON payment_scheduler.* TO 'springstudent'@'localhost';
   ```
2. Create the schema: run `sql/createtables.sql`.
3. Start the app:
   ```
   ./mvnw spring-boot:run
   ```
   The API runs on `http://localhost:8080`.

Database settings can be overridden with the environment variables `DB_URL`, `DB_USERNAME` and `DB_PASSWORD`. The defaults match the local setup above.

## Tests

```
./mvnw test
```

15 tests:

- **PaymentServiceTest** (8): late fee before, after and exactly on the due date; inactive and unknown customers; cancel and cancel twice; not-found message.
- **BatchServiceTest** (6): success, retry next day, pause after 3 failures, weekly and one-time next dates, empty batch. Uses `ArgumentCaptor` to check the attempt the service saves.
- **contextLoads** (1): starts the whole application against MySQL.

Unit tests mock the repositories, so each one checks a single business rule in milliseconds.

## Next steps

- Jenkins pipeline: build, test, package
- Deploy to AWS: RDS for MySQL, EC2 for the app