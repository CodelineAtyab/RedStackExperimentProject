# NOTES.md: Enum refactor and Spring Security (#761)

Project: `PractisingReadingRequest` (package `com.example.PractisingReadingRequest`)
Builds on: #682 (DTOs), #708 (service tests), #709 (status codes), #710 (header)

---

## Work done before this issue

### #682: Request and response DTOs
- Added a `dto` package: `CustomerRequest`, `CustomerResponse`, `FeedbackRequest`, `FeedbackResponse`.
- DTOs are plain classes with no logic. Request DTOs hold only what the client may send. Response DTOs hold only what the client may see.
- Response DTOs have a chained `setMessage(...)` that returns `this`.
- Controllers convert by hand: request DTO -> model, model -> response DTO.
- One thing the client can no longer send: `id`. The server generates it.


### #709: ResponseEntity and status codes everywhere
- Every controller method returns `ResponseEntity`.
- Rules: 200 get/update, 201 create, 202 delete, 400 bad body, 404 unknown id in the URL.
- Services return `null` or `false` for unknown ids, so the controller decides and there are no 500 errors.
- Added the `FeedbackType` enum (PRAISE, COMPLAIN, SUGGESTION) here.


### #710: Customer id in a header
- `POST /feedbacks` reads the customer id from the `X-Customer-Id` header with `@RequestHeader(value = "X-Customer-Id", required = false)`. Comment and type come from the body.
- `FeedbackRequest` has only `comment` and `type`. The response still has `belongsToId`.
- With `required = false` my own code answers when the header is missing, so I can return my own message.

- Source: https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-methods/requestheader.html

---

## #761 Part 1: Enum refactor

- `FeedbackType` enum has PRAISE, COMPLAIN, SUGGESTION.
- Request DTO, model, response DTO and services all use `FeedbackType`. No `String` type is left, and no type is compared as text.

- A bad type (`"banana"`) returns 400. Spring already returned 400 on its own. I added `exception/GlobalExceptionHandler` (`@RestControllerAdvice`) so the 400 has a clear message listing the valid types.
- I put the handler in its own `exception` package because it is not a controller and applies to all controllers. #709 and #710 said `@ControllerAdvice` was not needed, but this issue needs a clear 400 for a bad enum value.
- The handler catches every unreadable body (including broken JSON), so the message says "If you send a type, it must be one of ...".


## #761 Part 2: Default Spring Security behaviour

Added only `spring-boot-starter-security`, no config.

- Console: Spring printed `Using generated security password: ...` for user `user`.


## #761 Part 3: HTTP Basic with two roles

- `config/SecurityConfig` with two in-memory users:
  - `admin` / `admin123` -> ADMIN
  - `customer` / `customer123` -> CUSTOMER
  - Passwords use `{noop}` (plain text, practice only).
- Rules:
  - GET and POST `/feedbacks`: ADMIN and CUSTOMER
  - DELETE `/feedbacks` and `/feedbacks/{id}`: ADMIN only
  - Everything else: any logged-in user
- No or wrong credentials -> 401. CUSTOMER on an ADMIN-only endpoint -> 403.
- I disabled CSRF because the API is used from Postman, and that fixed the "every POST is 403" problem from Part 2.
- `.roles("ADMIN")` stores `ROLE_ADMIN`, and `hasRole("ADMIN")` adds the prefix, so they match.
- Only `httpBasic` is configured, so there is no login page and no session cookie flow.
- Source (Spring Security docs): https://docs.spring.io/spring-security/reference/index.html

### Postman results (Authorization -> Basic Auth)

| Request | Auth | Result |
|---|---|---|
| GET /feedbacks | none | **EDIT** (401) |
| GET /feedbacks | admin / wrong | **EDIT** (401) |
| GET /feedbacks | customer | **EDIT** (200) |
| POST /customers | admin | **EDIT** (201) |
| POST /feedbacks | customer | **EDIT** (201) |
| POST /feedbacks, type banana | admin | **EDIT** (400) |
| DELETE /feedbacks/f1 | customer | **EDIT** (403) |
| DELETE /feedbacks/f1 | admin | **EDIT** (202) |
| DELETE /feedbacks/f1 | none | **EDIT** (401) |

Decoded Basic header: the part after `Basic ` is Base64 of `admin:admin123`, so it is encoded, not encrypted: **EDIT** (what you saw).


## Blockers
- No Blockers