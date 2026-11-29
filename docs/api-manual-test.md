# API manual test

Manual run of the property-scoped API after merging `feature/shared-api-conventions`,
`feature/iam-profiles-and-organization-scope`, `feature/rooms-availability-and-rates`,
`feature/access-control-key-cards` and `feature/bookings-stays-and-payments` into `develop`.

## Environment

| Item | Value |
| --- | --- |
| Date | 2026-11-28 |
| Commit | `develop` at `2dd68d6` |
| Run | Docker image built from the `Dockerfile` (`prod` profile, security enabled) |
| Database | PostgreSQL 17 in Docker, empty at start, filled by the demonstration seed |
| Client | Swagger UI at `/swagger-ui/index.html` (loads, 200) and the same HTTP requests sent from a script |

## Booking flow with `demo.hostera`

| # | Request | Result | Status |
| --- | --- | --- | --- |
| 1 | `POST /api/v1/authentication/sign-in` with `demo.hostera` / `HosteraDemo2026` | `200`: token and profile (Lucía Martín, `OperationsManager`, organization 1) | Pass |
| 2 | `GET /api/v1/properties` | `200`: only Cartagena 04 (1) and Lima 01 (2) | Pass |
| 3 | `GET /api/v1/properties/1/rooms`, `/rate-plans`, `/staff-members` | `200` each | Pass |
| 4 | `GET /api/v1/properties/1/bookings?page=1&pageSize=5` | `200`, 5 bookings and `X-Total-Count: 19` | Pass |
| 5 | `GET /api/v1/properties/1/bookings?page=0` | `400 InvalidInput`: "The page must be 1 or greater" | Pass (pages start at 1) |
| 6 | `POST /api/v1/properties/1/bookings` (room 201, plan Flexible, today to +2 days) | `201`, booking 23 (`BKG-1071`) `pending`, total 390.00, `Location` and `ETag: "1"` | Pass |
| 7 | `GET /api/v1/bookings/23` | `200`, `ETag: "1"` | Pass |
| 8 | `POST /api/v1/bookings/23/transitions` `{"status":"confirmed"}` with `If-Match: "999"` | `409 ConcurrencyConflict` | Pass |
| 9 | Same transition with `If-Match: "1"` | `200`, status `confirmed`, `ETag: "2"` | Pass |
| 10 | `POST /api/v1/bookings/23/check-in` with DNI and `keyCardIds: ["A1B2"]`, `If-Match: "2"` | `200`, status `checked-in`, key card A1B2 issued, `ETag: "3"` | Pass |
| 11 | `POST /api/v1/bookings/23/check-out` before paying | `409 BalanceDue` | Pass |
| 12 | `POST /api/v1/bookings/23/payments` 390.00 cash with `Idempotency-Key` | `201`, balance 0.00, `paymentStatus: paid`, `ETag: "4"` | Pass |
| 13 | Same payment with the same `Idempotency-Key` | `200`, same payment id (12), `Idempotent-Replayed: true`, no second charge | Pass |
| 14 | Payment of 999999 with a new key | `422 PaymentExceedsBalance` | Pass |
| 15 | `POST /api/v1/bookings/23/check-out` `{"roomCondition":"no-issues"}` with `If-Match: "4"` | `200`, status `checked-out`, `ETag: "5"` | Pass |
| 16 | `GET /api/v1/properties/1/rfid-credentials` | Key card A1B2 of booking 23 now `expired` | Pass |

## Errors in English and Spanish

| # | Request | Result | Status |
| --- | --- | --- | --- |
| 17 | `GET /api/v1/rooms/999999` with `Accept-Language: en` | `404`, `title: RoomNotFound`, "The specified room was not found." | Pass |
| 18 | Same request with `Accept-Language: es` | `404`, `title: RoomNotFound`, "No se encontró la habitación indicada." | Pass |

## Organization scope with `demo.arequipa`

| # | Request | Result | Status |
| --- | --- | --- | --- |
| 19 | `POST /api/v1/authentication/sign-in` with `demo.arequipa` / `HosteraDemo2026` | `200`: Diego Quispe, `Operator`, organization 2 | Pass |
| 20 | `GET /api/v1/properties` | `200`: only Arequipa 01 (3) | Pass |
| 21 | `GET /api/v1/properties/1` and `/api/v1/properties/2` | `404 PropertyNotFound` both | Pass |
| 22 | `GET /api/v1/properties/1/bookings` | `404 PropertyNotFound` | Pass |
| 23 | `GET /api/v1/bookings/23` (booking of organization 1) | `404` | Pass |

## Bugs found

### 1. A request without a token answers 500 instead of 401

- **Request:** any protected endpoint without `Authorization`, for example `GET /api/v1/properties`
  (with `Accept: */*`, `application/json` or the browser default).
- **Expected:** `401` with the `AuthenticationRequired` problem detail and `WWW-Authenticate`.
- **Actual:** `500 Internal Server Error` with the default Spring error body.
- **Log:** `NullPointerException: Cannot invoke "java.net.URI.toString()" because the return value
  of "org.springframework.http.ProblemDetail.getType()" is null` at
  `UnauthorizedRequestHandlerEntryPoint.commence(UnauthorizedRequestHandlerEntryPoint.java:33)`.
- **Impact:** a frontend whose token expired receives a 500 and cannot tell that it has to sign
  in again; the same happens in Swagger UI before pressing *Authorize*.
- **Resolved in `4aea386`:** the same request now answers `401` with `WWW-Authenticate: Bearer`
  and the `AuthenticationRequired` problem detail (`type: about:blank`) for the three `Accept`
  values. See [Retest](#retest).

### 2. `GET /health` with `Accept: application/json` answers 500

- **Request:** `GET /health` with `Accept: application/json` (with `*/*` it answers `200 Healthy`).
- **Expected:** `200`, or `406 Not Acceptable` if only text is offered.
- **Actual:** `500` with `title: UnexpectedError`.
- **Log:** `HttpMediaTypeNotAcceptableException: No acceptable representation`, handled by
  `GlobalExceptionHandler` as an unexpected error.
- **Impact:** low; a health probe or client that only accepts JSON reports the service as down.
- **Resolved in `4aea386`:** `Accept: application/json` now answers `200`, and an `Accept` the
  endpoint does not offer (`application/xml`) answers `406` instead of `500`. See [Retest](#retest).

## Retest

| Item | Value |
| --- | --- |
| Date | 2026-11-28 |
| Commit | `develop` at `955d486` (merge of `fix/unauthorized-and-health`, fix `4aea386`) |
| Run | Docker image built from the `Dockerfile` (`prod` profile, security enabled), PostgreSQL 17 empty at start |

| # | Request | Result | Status |
| --- | --- | --- | --- |
| R1 | `GET /api/v1/properties` without `Authorization`, `Accept: */*` | `401`, `WWW-Authenticate: Bearer`, `application/problem+json` with `type: about:blank`, `title: AuthenticationRequired`, "A valid bearer token is required in the Authorization header." | Pass |
| R2 | Same request with `Accept: application/json` | `401`, same headers and problem detail | Pass |
| R3 | Same request with the browser `Accept` (`text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8`) | `401`, same headers and problem detail | Pass |
| R4 | `GET /health` with `Accept: */*` | `200`, `text/plain`, `Healthy` | Pass |
| R5 | `GET /health` with `Accept: application/json` | `200`, `Content-Type: application/json`, body `Healthy` | Pass (see note) |
| R6 | `GET /health` with `Accept: application/xml` | `406 Not Acceptable` | Pass |
| R7 | Booking flow with `demo.hostera`: create, confirm (with a stale `If-Match` first), check-in with `A1B2`, check-out before paying, payment, replayed payment, payment over the balance, check-out | `201`, `409 ConcurrencyConflict`, `200`, `200`, `409 BalanceDue`, `201`, `200` with `Idempotent-Replayed: true`, `422 PaymentExceedsBalance`, `200`; `ETag` from `"1"` to `"5"` | Pass |
| R8 | Errors in both languages and organization scope with `demo.arequipa` (steps 17 to 23) | Same results as the first run (`RoomNotFound` in English and Spanish, `404` for properties 1 and 2, their bookings and booking 23) | Pass |

The server log of the retest has no errors.

Notes for a later change, not blocking:

- With `Accept: application/json`, `/health` answers the plain text `Healthy` labeled as
  `application/json`, which is not valid JSON (a JSON parser rejects it). A JSON body such as
  `{"status":"Healthy"}` or the string `"Healthy"` would fit the content type.
- The `406` answer has an empty body, while the other errors are problem details.

## Observations (not bugs)

- Any staff member of the property is accepted as `operatorId` (the test used a maintenance
  technician for the check-in); it may be worth limiting the operations to front-desk roles.
- The replayed payment returns `paidAt` with microsecond precision while the first answer has
  nanoseconds (`...02.734863960Z` and `...02.734864Z`); it is the same payment.
