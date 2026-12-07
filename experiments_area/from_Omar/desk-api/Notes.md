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

---

# Notes - Issue #710

- Branch: `feature/710-om4rk1ng-customer-id-header`
- Folder: `experiments_area/from_om4rk1ng/`

## What Is Happening in This Task
- Updated `FeedbackRequest` to accept only `comment` and `type` in the JSON request body (removing `customerId` and `id`).
- Updated `POST /feedback` in `FeedbackController` to read the customer ID from the `X-Customer-Id` request header using `@RequestHeader(value = "X-Customer-Id", required = false)`.
- Updated `FeedbackResponse` and controller response mapping (`POST`, `GET`, and `PUT`) to include `type` alongside `id`, `message`, `customerId`, and `statusMessage` so created and fetched feedback return the linked customer ID and feedback type.

## Postman Auto-Generated Headers
- Three headers Postman sends automatically on requests: `Content-Type`, `User-Agent`, and `Accept` (alongside `Host`, `Accept-Encoding`, and `Connection`).

## Reading Request Headers in Spring
- Spring MVC binds an incoming HTTP header to a controller method parameter using `@RequestHeader("Header-Name")`.
- By default (`required = true`), if the header is omitted from the request, Spring throws `MissingRequestHeaderException` and returns `400 Bad Request` with Spring's default error response before the controller method executes.
- Setting `@RequestHeader(value = "X-Customer-Id", required = false)` passes `null` when the header is missing, allowing our plain `if` check to catch missing or blank values and return our custom `400 Bad Request` message (`"X-Customer-Id header is required"`).
- Source: [Spring Framework `@RequestHeader` Javadoc](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/web/bind/annotation/RequestHeader.html)

## Case-Sensitivity Check
- Sending `x-customer-id` in lowercase still matched `@RequestHeader("X-Customer-Id")` and returned `201 Created`, confirming HTTP header names are case-insensitive.

## Extra Observation (`belongsToId` in Body vs. `X-Customer-Id` Header)
- Sent `POST /feedback` with `X-Customer-Id: cust-1` in the header while including `"belongsToId": "cust-2"` inside the JSON request body.
- Result: The created feedback linked to `cust-1` (from the `X-Customer-Id` header), because `FeedbackRequest` only maps `comment` and `type` (unmapped JSON fields are ignored) and `createFeedback` reads the customer ID exclusively from the header.

## Test & Postman Results
- `mvn test`: Passed.
- `POST /feedback` with `X-Customer-Id: cust-1` and `{"comment": "Great service", "type": "PRAISE"}`: `201 Created` returning `"customerId": "cust-1"` and `"type": "PRAISE"`.
- `POST /feedback` with lowercase `x-customer-id: cust-1`: `201 Created` linked to `cust-1`.
- `POST /feedback` with missing or blank `X-Customer-Id`: `400 Bad Request` (`"X-Customer-Id header is required"`).
- `POST /feedback` with unknown `X-Customer-Id`: `400 Bad Request` (`"customer {id} does not exist"`).
- `POST /feedback` with blank `comment` or missing `type`: `400 Bad Request` (`"comment is required"` / `"type is required"`).
- `GET /feedback` and `GET /feedback/{id}`: `200 OK` returning the created feedback items with their linked customer IDs and `type` values.

## Harder Than Expected
- Aligning `FeedbackRequest` across `POST` and `PUT` endpoints, passing `FeedbackType` through `FeedbackResponse` across `POST`, `GET`, and `PUT` so `type` wouldn't serialize as `null`, and using `required = false` on `@RequestHeader` so our custom `400` validation message ran instead of Spring's default `MissingRequestHeaderException` payload.

# Notes

## Spring Security, `FeedbackType` Enum & Postman Testing

### Security Configuration (`SecurityConfig.java`)
- **Port & Session Policy:** App runs on `127.0.0.1:8091` with stateless session management (`SessionCreationPolicy.STATELESS`) and CSRF disabled for API/Postman testing.
- **Authentication Type:** HTTP Basic authentication (`httpBasic(Customizer.withDefaults())`).
- **In-Memory Users & Roles:**
  - `admin` / `admin123` -> role `ADMIN`
  - `customer` / `customer123` -> role `CUSTOMER`
- **Status Codes:**
  - `401 Unauthorized`: Missing, malformed, or invalid Basic Auth credentials (or conflicting `Authorization` header).
  - `403 Forbidden`: Authenticated user lacks the required role for the endpoint.
  - `400 Bad Request`: Invalid or wrong-case `FeedbackType` enum value handled by `GlobalExceptionHandler`.

### Request Format & In-Memory Customer Data
- **Customer Store:** Customers live in memory and reset whenever the server restarts. Create test customers (for example, ID `c1`) via the customer endpoint before submitting feedback for them.
- **Feedback Request (`POST /feedback` or `/feedbacks`):**
  - **Auth:** Basic Auth (`customer` / `customer123` or `admin` / `admin123`).
  - **Headers:** `X-Customer-Id: c1` and `Content-Type: application/json` (ensure no stale `Authorization` header overrides Basic Auth).
  - **Body:**
    ```json
    {
      "comment": "Great service and fast response",
      "type": "PRAISE"
    }
    ```
  - **Valid `FeedbackType` Values:** `PRAISE`, `COMPLAIN`, `SUGGESTION`.

### Verification Summary
- Verified `POST` succeeds (`200`/`201`) with an existing customer ID and valid `FeedbackType` enum values.
- Verified missing customer IDs (such as `cust-1` before creation) return a customer-does-not-exist response rather than creating feedback.
- Verified invalid `FeedbackType` values (such as `"INVALID"` or `"praise"`) return `400 Bad Request` via `GlobalExceptionHandler`.
- Verified role access (`customer` vs. `admin`) and `401 Unauthorized` when sending with **No Auth**.
- Ran `mvn test` and started the Spring Boot server on `8091`.

# Ticket #799 Notes: HTTP Basic Auth, RBAC & Customer Profile

## Branch & Project Setup
- **Working Project:** Spring Boot Maven feedback API in `experiments_area/from_Omar/`
- **Branch:** `feature/799-Om4rk1ng-rbac-and-profile`
- **Scope:** In-memory store only (no database, JWT, OAuth, custom login page, registration, or Swagger).

## Part 1: HTTP Basic Authentication (Postman & Browser)
- **Postman (`GET /feedback`):**
  - No credentials: `401 Unauthorized` (as expected).
  - Wrong password: `401 Unauthorized` (as expected).
  - Valid credentials: `200 OK` for permitted roles (`ADMIN`, `MAINTAINER`); `403 Forbidden` for disallowed roles (as expected).
- **Decoded `Authorization` Header:** Postman generates `Authorization: Basic <base64>`. Decoding `<base64>` reveals `<username>:<password>` directly.
- **Browser Check:** Browser prompts with a Basic Auth dialog on `GET /feedback`, displays the response after login, and retains cached credentials across requests until the browser is closed or auth state is cleared (as expected).
- **Encryption & Network Visibility:** Base64 is encoding, not encryption. Over unencrypted HTTP, anyone on the network can decode the header and read the username and password; HTTPS is required in real deployments.

## Part 2: In-Memory Users & Role-Based Access Control
Configured in `SecurityConfig` with encoded passwords (`BCryptPasswordEncoder`), stateless sessions, CSRF disabled, HTTP Basic enabled, and `authorizeHttpRequests` rules:

| Username | Role | Customer ID | Notes |
|---|---|---|---|
| `admin` | `ADMIN` | none | Full `/customers` CRUD, `GET`/`POST`/`DELETE /feedback` |
| `maintainer` | `MAINTAINER` | none | `GET /feedback` (`200`); `403` on `/customers` and `POST`/`DELETE /feedback` |
| `customer1` | `CUSTOMER` | `C001` | `POST /feedback` (`201`) and `GET /customers/profile` (`C001`); `403` on `/customers` CRUD and `GET`/`DELETE /feedback` |
| `customer2` | `CUSTOMER` | `C002` | `POST /feedback` (`201`) and `GET /customers/profile` (`C002`); `403` on `/customers` CRUD and `GET`/`DELETE /feedback` |

All status codes and role restrictions behaved as expected.

## Part 3: Admin Customer CRUD & Customer Profile (`/customers/profile`)
- **Admin Customer CRUD:** Create, read all, read by ID, update, and delete on `/customers` work for `ADMIN` and return `403 Forbidden` for `CUSTOMER` and `MAINTAINER` (as expected).
- **Customer Profile (`GET /customers/profile`):**
  - Takes no ID from URL, query, header, or body.
  - Resolves the authenticated username from Spring Security (`Authentication`), looks up the mapped `customerId` (`C001` for `customer1`, `C002` for `customer2`), and returns only that customer's record.
  - Neither customer can access the other's profile, and callers without a mapped customer ID (such as `admin`) receive `403 Forbidden` (as expected).

## Concepts (In My Own Words)
- **Authentication vs. Authorization (`401` vs. `403`):** Authentication checks who the caller is (`401` when missing or invalid credentials); authorization checks whether that authenticated user is allowed to perform the action (`403` when forbidden).
- **RBAC:** Grouping permissions by role (`ADMIN`, `MAINTAINER`, `CUSTOMER`) rather than assigning rules per user keeps access control clean and easy to maintain as users change.

## Sources & Status
- **Sources:** [Spring Security Reference](https://docs.spring.io/spring-security/reference/), [RedStackExperimentProject (`feature/our-first-rest-api`)](https://github.com/CodelineAtyab/RedStackExperimentProject/tree/feature/our-first-rest-api)
- **Results & Blockers:** All tests and checks passed as expected. `No blockers` — keeping `/customers/profile` ordered before `/customers/{id}` in `CustomerController` ensured `/customers/profile` was not matched as a path variable `{id}`.

# Ticket #800 Notes — Swagger UI & Security

## Permitted Public Documentation Paths
- `/docs`, `/docs/**`, `/swagger-ui/**`, `/v3/api-docs`, `/v3/api-docs/**`
- Must appear **before** `.anyRequest().authenticated()` in `SecurityFilterChain` so unauthenticated users can view Swagger UI and fetch the OpenAPI specification without triggering HTTP Basic authentication on documentation routes.

## Sample Path from `openapi.json` (`/feedback`)
- **Path:** `/feedback`
- **Operations:** `get` (`getAllFeedback`) and `post` (`createFeedback`)
- **Responses:** `200` (`OK`) — `GET /feedback` returns an array of `FeedbackResponse` objects; `POST /feedback` accepts an optional `X-Customer-Id` header and a `FeedbackRequest` body (`comment` and `type`: `PRAISE`, `COMPLAIN`, `SUGGESTION`) and returns `FeedbackResponse`.

## Reading Questions
- **OpenAPI spec vs. Swagger UI:** The OpenAPI specification (`/v3/api-docs`, saved as `openapi.json`) is the machine-readable JSON/YAML contract describing endpoints, parameters, request/response schemas, and security schemes. Swagger UI (`/docs`) is the interactive web interface that renders that specification so developers can browse endpoints and send test requests.
- **Rule order & production risk:** Security filter rules are evaluated top-to-bottom. Putting `.anyRequest().authenticated()` or broader matchers before public `/docs` or `/v3/api-docs` rules blocks documentation access; putting `.permitAll()` too high or matching `/feedback/**` too broadly in production risks exposing private endpoints or data without authentication.
- **`permitAll()` vs. `authenticated()`:** `permitAll()` allows anonymous requests without credentials, whereas `authenticated()` requires a valid authenticated identity (and role checks such as `hasRole(...)` or `hasAnyRole(...)` further restrict which authenticated roles can access the route).

# Ticket #832 Notes — Feedback Portal API Migration (Swagger UI, JPA & Oracle Free DB)

# Notes

## Database & Persistence
- Connected the Feedback Portal API to Oracle Free DB (`FREEPDB1`) at `localhost:1521/FREEPDB1` using the `desk` user and `oracle.jdbc.OracleDriver`.
- Set `spring.jpa.hibernate.ddl-auto=update` so tables stay intact and saved rows persist across restarts instead of being wiped with `create`.
- Kept `spring.jpa.show-sql=true` enabled to see SQL queries during development.

## Entities & Services
- Kept `Customer` and `Feedback` annotations simple (`@GeneratedValue(strategy = GenerationType.UUID)`, plain `@ManyToOne` without `FetchType.LAZY`, and no `updatable = false`).
- Removed helper logic that builds a fake `Customer` from an ID alone, and removed `try/catch` blocks around `NoSuchElementException` in favor of `.orElseThrow(...)` and `existsById(...)`.
- Let Hibernate/Oracle generate IDs on creation instead of generating IDs manually from list sizes.

## Controllers & Tests
- Updated `CustomerController` and `FeedbackController` to pass `null` for generated IDs on create and avoid `try/catch` wrappers around `NoSuchElementException`.
- Replaced verbose repository stubs in `CustomerServiceTest` and `FeedbackServiceTest` with lightweight `Proxy`-based in-memory fakes backed by `HashMap`s.

# Desk API — Development & PR Notes

## 1. Custom JPQL `@Query` Methods
Added explicit JPQL queries in `CustomerRepository` and `FeedbackRepository` to query entities by object fields rather than raw SQL table/column names:
- **`CustomerRepository`**:
  - `searchByNameContaining(@Param("text") String text)`: Case-insensitive substring search using `LOWER(c.name) LIKE LOWER(CONCAT('%', :text, '%'))`.
  - `findCustomersWithFeedback()`: Joins `Customer` and `Feedback` (`JOIN Feedback f ON f.customer.id = c.id`) to return distinct customers who have submitted feedback.
- **`FeedbackRepository`**:
  - `findByFeedbackType(@Param("type") FeedbackType type)`: Filters feedback entries by type (`SUGGESTION`, `COMPLAIN`, etc.).
  - `findByCustomerId(@Param("customerId") String customerId)`: Retrieves all feedback linked to a specific customer ID.
  - `countByFeedbackType(@Param("type") FeedbackType type)`: Returns aggregate counts per feedback type.

## 2. Logging Setup (SLF4J & Logback)
- Configured `src/main/resources/logback-spring.xml` with two appenders:
  - **`CONSOLE`**: Streams formatted log entries (`timestamp [thread] LEVEL logger - message`) to stdout during development.
  - **`FILE` (`RollingFileAppender`)**: Writes persistent logs to `logs/desk-api.log` with daily and size-based rotation (`10MB` per file, `14` days retention, `100MB` total cap).
- Set package-level logging (`com.redstack.deskapi`) to `DEBUG` while keeping root logging at `INFO` to avoid framework log noise.
- Added SLF4J loggers (`LoggerFactory.getLogger(...)`) to `CustomerController` and `FeedbackController` using parameterized placeholders (`{}`) at `INFO`, `DEBUG`, and `WARN` levels (e.g., logging incoming searches, missing IDs, and empty result sets).

## 3. Oracle `FREEPDB1` Integration & DML Practice (Part 3)
- Connected **DB Visualizer** to `localhost:1521/FREEPDB1` under the `DESK` schema (`CUSTOMERS` and `FEEDBACK` tables).
- Executed `dml-practice.sql` containing only **DML** statements (`INSERT`, `SELECT` with `JOIN` and `GROUP BY`, `UPDATE ... WHERE`, `DELETE ... WHERE`, and `COMMIT`) without any DDL modifications.
- Verified end-to-end persistence by calling `GET` endpoints on `desk-api` (such as `/customers/search` and `/feedback/type/SUGGESTION`) and confirming rows inserted directly via SQL appear in API responses.

## 4. DML vs. DDL Reference
- **DML (Data Manipulation Language)**: Reads or modifies row data inside existing tables without altering table structure.
  - *Example*: `INSERT INTO CUSTOMERS (ID, NAME) VALUES ('cust-101', 'Salma');` or `UPDATE CUSTOMERS SET NAME = 'Salma Al-Harthy' WHERE ID = 'cust-101';`
- **DDL (Data Definition Language)**: Creates, alters, or drops database objects and schema definitions.
  - *Example*: `ALTER TABLE CUSTOMERS ADD EMAIL VARCHAR2(120);` or `DROP TABLE CUSTOMERS;`

## Blockers & Findings
- Downgraded `springdoc-openapi-starter-webmvc-ui` from `2.8.15` to `2.6.0` for compatibility with Spring Boot `3.3.5` / Spring Framework `6.1.14` (resolving `java.lang.NoClassDefFoundError: org/springframework/web/servlet/resource/LiteWebJarsResourceResolver`).
- Saved raw JSON from `/v3/api-docs` into `Server_Side/openapi.json` rather than HTML from `/docs`.
- Verified `SecurityConfig.java` (`basicAuth` via `OpenApiConfig.java`, role rules on `/customers/**` and `/feedback/**`) and method security (`@PreAuthorize`) on `FeedbackController.java`.