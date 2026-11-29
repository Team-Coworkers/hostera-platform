# Changelog

All notable changes to this project are documented in this file.
The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project
adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [0.4.0] - 2026-11-29

### Added

- Errors answered as Problem Details whose `title` is a stable error code (for example
  `RoomNotFound`) and whose `detail` is in English or Spanish according to `Accept-Language`.
- User profiles with full name, role (`OperationsManager` or `Operator`) and organization; the
  new `POST /api/v1/authentication/sign-in` and `POST /api/v1/authentication/sign-up` return the
  profile with the token, and signing up starts a new organization.
- Organization scope: a user only reaches the properties of its organization, and the resources
  of another organization answer `404`.
- Demonstration accounts `demo.hostera` (organization 1) and `demo.arequipa` (organization 2,
  property Arequipa 01), both with the password `HosteraDemo2026`.
- Property routes under `/api/v1/properties/{propertyId}/...` for rooms, room types, rate plans,
  daily rates, status periods, RFID credentials, access events, bookings and payments.
- Seven-day room availability calendar, room status over a range of days and pricing of a range
  of nights with `PUT /api/v1/rate-plans/{ratePlanId}/daily-rates`.
- RFID credentials encoded for guests and staff, revoked or replaced while keeping their
  history, and access events decided by the credential active at that moment.
- Booking lifecycle: `POST /api/v1/bookings/{bookingId}/transitions`, check-in with identity
  verification and key cards, and check-out with the balance paid.
- `ETag` and `If-Match` on bookings, `Idempotency-Key` and `Idempotent-Replayed` on payments, and
  `X-Total-Count` on paged lists.
- Manual test report of the API in `docs/api-manual-test.md`.
- Opening quantity of a new inventory item (`openingQuantity`), recorded as one `opening-stock`
  adjustment at its primary location.
- Internal stock transfers between the storage locations of a property:
  `POST` and `GET /api/v1/properties/{propertyId}/stock-transfers`. A transfer records one adjustment
  out and one in with its reference and never leaves negative stock (`InsufficientStock`).
- Overview bounded context: `GET /api/v1/properties/{propertyId}/overview?from=&to=` with the revenue
  per room, the occupancy in total and per day, the arrivals of today and the rooms by status of
  today, computed from bookings, payments and rooms in the time zone of the properties.
- Communications bounded context: `POST` and `GET /api/v1/bookings/{bookingId}/messages` record
  messages to the guest from the `booking-confirmation` and `arrival-reminder` templates in English or
  Spanish, without sending emails.
- `InventoryError`, `OverviewError` and `CommunicationError` problem details in English and Spanish.

### Changed

- The demonstration bookings, payments, RFID credentials and access events are moved to the
  current day when the seed loads, so the demo always shows arrivals, stays and departures around
  today.
- Rooms no longer store a status: the availability of each day comes from the bookings and the
  status periods.
- Rate plans are deactivated instead of deleted.
- `POST /api/v1/tokens` and `POST /api/v1/users` remain only as aliases of sign-in and sign-up.

### Fixed

- `/health` answers `{"status": "Healthy"}` as JSON when the request accepts only JSON, and plain
  text otherwise; it no longer labels the plain text as JSON.
- Unauthenticated requests answer `401` problem details with `type` set to `about:blank`.

## [0.3.2] - 2026-11-14

### Fixed

- Wording of the OpenAPI operations of the inventory endpoints.

## [0.3.1] - 2026-11-14

### Added

- Bookings and access control use the RoomsContextFacade: check-in marks the room as occupied,
  check-out leaves it pending cleaning, and issuing a key card or checking in at a blocked or
  out-of-service room is rejected.

### Fixed

- Wording of the OpenAPI operations of the properties and staff-members endpoints.

## [0.3.0] - 2026-11-14

### Added

- Rooms bounded context: room types, rooms, rate plans, daily rates and status periods, with
  unique room numbers per property, positive rates and valid date ranges, the room status and
  the RoomsContextFacade for the other contexts.
- Inventory bounded context: inventory items with their stocks and adjustments, and storage
  locations with unique codes per property, without negative stock.
- Demonstration seed of both contexts with the identifiers of the frontend data.

## [0.2.0] - 2026-11-14

### Added

- Bookings bounded context: bookings and payments with CRUD and filters, rejection of a second
  active booking of the same room for overlapping nights, and the demonstration seed.
- Access control bounded context: key-card credentials and access events; a credential is only
  issued for the room of a checked-in booking, checking out or cancelling a booking revokes its
  key cards, and access attempts with an inactive credential or at another room are denied.
- GitHub Actions workflow that runs the tests on every push.

## [0.1.0] - 2026-11-14

### Added

- Maven project with Spring Boot 4.1, Java 25, PostgreSQL and the `dev`, `prod` and `test` profiles.
- Shared kernel: `Result`, `ApplicationError`, Problem Details error handling, i18n (en/es),
  OpenAPI configuration, snake_case pluralized table names and auditing.
- IAM bounded context: sign-up, sign-in with JWT, users and roles.
- Organizations bounded context: properties and staff members with CRUD, filters by
  `organizationId` and `propertyId`, OpenAPI documentation and the demonstration seed.
- Multi-stage `Dockerfile` for the deployment.

[Unreleased]: https://github.com/Team-Coworkers/hostera-platform/compare/v0.4.0...develop
[0.4.0]: https://github.com/Team-Coworkers/hostera-platform/compare/v0.3.2...v0.4.0
[0.3.2]: https://github.com/Team-Coworkers/hostera-platform/compare/v0.3.1...v0.3.2
[0.3.1]: https://github.com/Team-Coworkers/hostera-platform/compare/v0.3.0...v0.3.1
[0.3.0]: https://github.com/Team-Coworkers/hostera-platform/compare/v0.2.0...v0.3.0
[0.2.0]: https://github.com/Team-Coworkers/hostera-platform/compare/v0.1.0...v0.2.0
[0.1.0]: https://github.com/Team-Coworkers/hostera-platform/releases/tag/v0.1.0
