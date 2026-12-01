# Notes - Issue #708

- Branch: `feature/709-om4rk1ng-controller-status-codes`
- Folder: `experiments_area/from_om4rk1ng/`

## What Is Happening in This Task
- Added unit tests for the service layer (`CustomerServiceTest` and `FeedbackServiceTest`) and updated the controller/service structure so CRUD operations and validation paths are covered by automated tests before finishing the `#709` status-code work.

## Test Results & Notes
- `mvn test`: Passed (service and controller unit tests ran cleanly).
- Harder Than Expected: Keeping test cases isolated and aligned with service/controller method signatures while refactoring.
- Blockers: No blockers.

---

# Notes - Issue #709

- Branch: `feature/709-om4rk1ng-controller-status-codes`
- Folder: `experiments_area/from_om4rk1ng/`

## What Is Happening in This Task
- Refactored `CustomerController` and `FeedbackController` (plus DTOs, `Feedback`, `FeedbackType`, and services) to return explicit `ResponseEntity` status codes (`200`, `201`, `202`, `400`, `404`) with plain `if` checks.
- Checked body/enum/reference validation (`400`) before path `{id}` lookup (`404`), including `if (req.type == null)` in `createFeedback`.
- Replaced empty `.build()` on `GET /customers/{id}/feedback` (`404`) with a descriptive error message body.

## Controllers & Endpoints
- `CustomerController` (`/customers`): `GET`, `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}`, `GET /{id}/feedback`
- `FeedbackController` (`/feedback`): `GET`, `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}`
- Statuses used: `200`, `201`, `202` (DELETE), `400` (bad body/enum/ref), `404` (missing path id)

## 202 vs 200 vs 204 for DELETE
- Real API choice: `204` (no body) or `200` (with body). `202` means accepted for later/async work, not finished yet. We use `202` here as the team rule.
- Source: MDN Web Docs & RFC 9110.

## 400 vs 404
- `400`: Invalid/missing/blank body data, missing enum (`req.type == null`), or bad body reference id.
- `404`: The `{id}` in the URL path does not exist (always returned with an error message body).

## `"type":"ANGRY"`
- Got `400`. Jackson fails to map `"ANGRY"` to `FeedbackType` before the controller runs.

## Test & Postman Results
- `mvn test`: Passed (all unit tests successful).
- `POST /feedback` without `type` (`req.type == null`): `400 Bad Request` with `"type is required"`.
- `POST /feedback` with `"type": "ANGRY"`: `400 Bad Request` (Jackson enum deserialization error).
- `GET /customers/{id}/feedback` for unknown customer: `404 Not Found` with `"Customer {id} not found"` message body.
- `GET /customers/{id}/feedback` for valid customer: `200 OK` returning matching feedback items (or `[]` if none).
- Every other tested endpoint and status code (`200`, `201`, `202`, `400`, `404`) behaved as intended.

## Harder Than Expected
- Hard to implement cleanly—ordering bad body/enum/customer checks (`400`) and missing path id checks (`404`) across every method and updating DTOs, services, and tests without broken signatures took careful work.

## Blockers
- No blockers