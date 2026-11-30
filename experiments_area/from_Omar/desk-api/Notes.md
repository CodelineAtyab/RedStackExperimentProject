# Notes — Request and Response DTOs

## What a DTO Is
A Data Transfer Object (DTO) is a simple data-carrying class with no business logic. Its job is to shape the JSON sent into or returned out of an API endpoint without exposing internal domain/model classes directly.

## Why Request and Response DTOs Are Kept Separate
- **Request DTOs** define only the incoming fields accepted by the endpoint (`@RequestBody`), keeping input payloads focused and decoupling them from internal model structures.
- **Response DTOs** define the outgoing fields and status/feedback messages returned to the client (including chained setter methods returning `this`), letting internal models evolve without breaking API responses.

## What the Client No Longer Sends or Sees Directly
Instead of sending and receiving the raw `Customer` and `Feedback` Java `record` models directly on the updated endpoints, clients now interact through `CustomerRequest`/`CustomerResponse` and `FeedbackRequest`/`FeedbackResponse` DTOs (with response DTOs returning structured status messages via chained setters).

## Source Used
- Trainer reference example (`feature/our-first-rest-api`, `experiments_area/from_atyab/desk-api`, commit `43687de`) and the Team Red Stack Part 2 Request/Response DTOs issue specification.

## Blockers / Harder Than Expected
No blockers

One thing that was harder than expected was keeping all status codes (`201`, `200`, `404`) and manual DTO-to-model / model-to-DTO conversions consistent across both `CustomerController` and `FeedbackController` while returning `ResponseEntity` wrappers on every updated branch.

# Service Unit Tests Notes (Issue #708)

## Tests Written Per Service
- `CustomerServiceTest`: 8 tests
- `FeedbackServiceTest`: 8 tests

## Bugs or Surprises Found
- Added `CustomerService` and `FeedbackService` around `Datastore` since the initial codebase only had controllers, records, DTOs, and `Datastore`. (Or note any specific bug/surprise your test run caught.)

## Blockers
No blockers