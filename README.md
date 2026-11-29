# Hostera Platform

RESTful Web Services of **Hostera**, the hotel operations platform built by **Team Coworkers**
for the course 1ASI0729 Desarrollo de Aplicaciones Open Source (UPC, 2026-20).

The API serves the [Hostera Frontend Web Application](https://github.com/Team-Coworkers/hostera-frontend)
and follows Domain-Driven Design with one package per bounded context.

## Technology stack

- Java 25 and Spring Boot 4.1 (Web, Data JPA, Validation, Security)
- PostgreSQL (H2 in memory for the automated tests)
- JWT authentication with jjwt and BCrypt password hashing
- OpenAPI 3 documentation with springdoc-openapi and Swagger UI
- Lombok and Pluralize; Docker multi-stage image for deployment

## Bounded contexts

| Package | Responsibility |
| --- | --- |
| `iam` | Sign-up, sign-in with JWT, user profiles (full name, role and organization) and roles |
| `organizations` | Hotel properties of each organization and their staff |
| `rooms` | Room types, rooms, rate plans, daily rates, status periods and the availability calendar |
| `accesscontrol` | RFID credentials (guest key cards and staff credentials) and access events |
| `bookings` | Bookings with their lifecycle (transitions, check-in, check-out) and payments |
| `inventory` | Inventory items with their opening quantity, storage locations and internal stock transfers |
| `overview` | Read-only figures of a property: revenue per room, occupancy, arrivals and rooms by status |
| `communications` | Messages to the guest of a booking from templates in English and Spanish, recorded without sending emails |
| `shared` | Result type, errors as Problem Details, i18n, OpenAPI, naming strategy and auditing |

Each context is layered as `domain`, `application`, `infrastructure` and `interfaces`, the same
structure as the course reference project.

## API

Swagger UI lists every endpoint with its schemas. Most resources belong to a property, so they
are listed and created under `/api/v1/properties/{propertyId}/...`; a single resource is then
read or changed by its own id (for example `/api/v1/bookings/{bookingId}`). In the table, paths
without a prefix start with `/api/v1`.

| Context | Endpoints |
| --- | --- |
| Health | `GET /health` |
| IAM | `POST /authentication/sign-in`, `POST /authentication/sign-up` (`POST /tokens` and `POST /users` remain as aliases), `GET /users`, `GET /users/{userId}`, `GET /roles` |
| Organizations | `GET, POST /properties`, `GET, PUT, DELETE /properties/{propertyId}`, `GET /properties/{propertyId}/staff-members`, `/staff-members` |
| Rooms | `GET, POST /properties/{propertyId}/rooms`, `GET, POST /properties/{propertyId}/room-types`, `GET, POST /properties/{propertyId}/rate-plans`, `GET /properties/{propertyId}/daily-rates`, `GET /properties/{propertyId}/status-periods`, `GET /properties/{propertyId}/room-availability` (7-day calendar), `GET, PUT /rooms/{roomId}`, `PUT /rooms/{roomId}/status` (status over a range of days), `GET, PUT, DELETE /room-types/{roomTypeId}`, `GET, PUT /rate-plans/{ratePlanId}`, `PUT /rate-plans/{ratePlanId}/daily-rates` |
| Access Control | `GET /properties/{propertyId}/rfid-credentials`, `POST /properties/{propertyId}/rfid-credentials/encode/guest-key-cards`, `POST /properties/{propertyId}/rfid-credentials/encode/staff-credential`, `GET /rfid-credentials/{credentialId}`, `POST /rfid-credentials/{credentialId}/revoke`, `POST /rfid-credentials/{credentialId}/replace`, `POST /access-events`, `GET /access-events/{accessEventId}`, `GET /properties/{propertyId}/access-events` |
| Bookings | `GET, POST /properties/{propertyId}/bookings`, `GET, PUT /bookings/{bookingId}`, `POST /bookings/{bookingId}/transitions` (confirm, cancel, no-show or restore), `POST /bookings/{bookingId}/check-in`, `POST /bookings/{bookingId}/check-out`, `GET, POST /bookings/{bookingId}/payments`, `GET /properties/{propertyId}/payments` |
| Inventory | `/inventory-items` (`openingQuantity` when creating), `/storage-locations`, `GET, POST /properties/{propertyId}/stock-transfers` |
| Overview | `GET /properties/{propertyId}/overview?from=&to=` |
| Communications | `GET, POST /bookings/{bookingId}/messages` |

### Inventory: opening quantity and stock transfers

- `POST /api/v1/inventory-items` accepts `openingQuantity` (and the optional `operator` who counted it). The
  new item starts with that stock at its primary location and records one `opening-stock` adjustment.
  Send it instead of `stocks` and `adjustments`.
- `POST /api/v1/properties/{propertyId}/stock-transfers` moves stock of an item between two storage
  locations of the property: `{"inventoryItemId", "fromLocationId", "toLocationId", "quantity", "note", "operator"}`.
  The item records one adjustment out and one in with the `reference` of the transfer, in the same
  transaction. A transfer never leaves negative stock: it answers `422 InsufficientStock`. The other
  errors are `InventoryItemNotFound`, `StorageLocationNotFound`, `SameStorageLocation` and
  `InvalidTransferQuantity`.
- `GET /api/v1/properties/{propertyId}/stock-transfers` lists the transfers, the newest first, optionally
  only those of one item with `?inventoryItemId=`.

### Overview

`GET /api/v1/properties/{propertyId}/overview?from=2026-11-01&to=2026-11-30` is read-only and computes,
from the bookings, payments and rooms:

| Field | Meaning |
| --- | --- |
| `revenue` | Payments received from `from` to `to`, in total and per room (`byRoom`), every room listed |
| `occupancy` | Room nights sold over room nights available, in total and per day (`byDay`); cancelled bookings and no-shows do not count |
| `arrivalsToday` | Bookings that arrive today and are pending, confirmed or already checked in |
| `roomsByStatus` | Rooms of each status of the availability calendar today (`available`, `booked`, `occupied`, `needs-cleaning`, `blocked`, `out-of-service`) |

Days follow the time zone of the properties (`America/Lima`, `app.time-zone`). Without dates the
period is the last 7 days up to today, and a period covers at most 366 days (`400 InvalidPeriod`).

### Communications

`POST /api/v1/bookings/{bookingId}/messages` with `{"template": "booking-confirmation", "language": "es", "recordedBy": 4}`
writes the template with the data of the booking, its property and its room, and records it with
`status: recorded`. **No email is sent.** Without `language`, the message uses the preferred language
of the booking. `booking-confirmation` needs a confirmed booking and `arrival-reminder` a pending or
confirmed booking that has not arrived; otherwise the answer is `409 TemplateNotApplicable`.
`GET /api/v1/bookings/{bookingId}/messages` lists the messages, the newest first.

### Authentication and demo accounts

Sign in with `POST /api/v1/authentication/sign-in` and send the returned token as
`Authorization: Bearer <token>`. The response also carries the profile: full name, role
(`OperationsManager` or `Operator`) and organization. Signing up creates a new organization for
the new user.

The demonstration seed includes two accounts, both with the password `HosteraDemo2026`:

| Username | Organization | Properties |
| --- | --- | --- |
| `demo.hostera` | 1 | Cartagena 04 (1) and Lima 01 (2) |
| `demo.arequipa` | 2 | Arequipa 01 (3) |

### Organization scope

A user only reaches the properties of its organization. A property, or any resource of a
property, that belongs to another organization answers `404`, as if it did not exist.
Requests without a valid token are rejected with the `AuthenticationRequired` problem detail.

### HTTP conventions

| Header | Where | Meaning |
| --- | --- | --- |
| `ETag` / `If-Match` | Bookings | Each booking returns its version as `ETag`. `PUT`, transitions, check-in, check-out and payments accept `If-Match`; when the booking changed in the meantime the request answers `409 ConcurrencyConflict`. |
| `Idempotency-Key` / `Idempotent-Replayed` | Payments | Repeating a payment with the same `Idempotency-Key` returns the first payment with `Idempotent-Replayed: true` instead of charging again. A payment never exceeds the balance due. |
| `X-Total-Count` | Paged lists (bookings, access events) | Total number of results; `page` starts at 1 and `pageSize` sets the page length. |
| `Accept-Language` | All errors | `en` (default) or `es` for the `detail` of the problem details. |

Errors are answered as [Problem Details](https://www.rfc-editor.org/rfc/rfc9457) whose `title`
(and `code`) is a stable error code such as `RoomNotFound`, `BalanceDue` or
`PaymentExceedsBalance`, and whose `detail` is written in English or Spanish according to
`Accept-Language`:

```json
{
  "title": "RoomNotFound",
  "code": "RoomNotFound",
  "status": 404,
  "detail": "No se encontró la habitación indicada.",
  "instance": "/api/v1/rooms/999999"
}
```

## Run locally

1. Start PostgreSQL, for example with Docker:

   ```bash
   docker run -d --name hostera-db -e POSTGRES_DB=hostera -e POSTGRES_PASSWORD=password -p 5432:5432 postgres:17
   ```

2. Run the API with the `dev` profile (the default):

   ```bash
   mvn spring-boot:run
   ```

3. Open Swagger UI at <http://localhost:8080/swagger-ui/index.html>.

The `dev` profile disables authentication unless `SECURITY_ENABLED=true`; enable it to try the
demo accounts and the organization scope. Copy `.env.example` to see every supported variable.
The results of the last manual run of the API are in [docs/api-manual-test.md](docs/api-manual-test.md).

## Tests

```bash
mvn test
```

## Deployment

The `Dockerfile` builds the JAR and runs it with the `prod` profile. The hosting service must
define `DATABASE_URL`, `DATABASE_PORT`, `DATABASE_NAME`, `DATABASE_USER`, `DATABASE_PASSWORD`,
`JWT_SECRET` and `CORS_ALLOWED_ORIGINS`. Secrets never go into the repository.

## Git workflow

GitFlow with Conventional Commits and Semantic Versioning: `feature/*` branches start from
`develop` and merge back with `--no-ff`; `release/x.y.z` merges into `main` with a `vx.y.z` tag.

## License

[MIT](LICENSE.md)
