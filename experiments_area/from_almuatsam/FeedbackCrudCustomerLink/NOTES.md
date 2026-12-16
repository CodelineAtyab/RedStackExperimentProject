# Feedback CRUD and Customer Linking

## 1. Implementation

- Created the Customer model with `id` and `name`.
- Created the Feedback model with `id`, `message`, and `customerId`.
- Implemented customer CRUD operations.
- Implemented feedback creation, retrieval, updating, and deletion.
- Added `GET /customers/{id}/feedback` to retrieve feedback belonging to a customer.
- Used shared in-memory storage through `InMemoryDataStore`.

## 2. Validation and Error Handling

- Creating or updating feedback with an unknown customer ID returns `400 Bad Request`.
- Requesting a feedback record or customer that does not exist returns `404 Not Found`.
- Customer deletion is refused when feedback exists. The API returns `409 Conflict`.
- Feedback deletion returns `200 OK` with a confirmation message. This changed from `204 No Content` when the controllers moved to using `ResponseEntity`.

## 3. Service Layer (#594)

### Why FeedbackService Exists

The controller originally handled the data list, loops, and customer validation. This mixed HTTP handling with business logic.

`FeedbackService` now manages the feedback list and business rules, including:

- Customer validation.
- Searching for feedback by ID.
- Creating feedback.
- Updating feedback.
- Deleting feedback.

`CustomerService` manages customer operations. It also checks whether a customer has feedback before allowing deletion.

This separation gives each class a specific responsibility. It also allows business logic to be tested without sending HTTP requests.

### How @Service and @Autowired Work

- `@Service` marks a class as a Spring-managed bean. Spring creates and manages an instance of the class in its application context.
- `@Autowired` allows Spring to inject a matching bean into a field or constructor.

The controllers use field injection:

`@Autowired private FeedbackService feedbackService;`

Spring provides the `FeedbackService` instance, so the controller does not need to create it using `new`.

## 4. ResponseEntity

`ResponseEntity` represents an HTTP response. It contains the status code, headers, and response body.

Returning a plain response body uses `200 OK` by default. `ResponseEntity` allows the controller to select the appropriate status code for each operation.

- `ResponseEntity.ok(body)` returns `200 OK`.
- `ResponseEntity.status(HttpStatus.CREATED).body(x)` returns `201 Created`.
- `ResponseEntity.status(HttpStatus.NOT_FOUND).body(message)` returns `404 Not Found`.
- `ResponseEntity.status(HttpStatus.CONFLICT).body(message)` returns `409 Conflict`.

Every controller method returns `ResponseEntity`.

### Why POST Returns 201 Created, Not 202 Accepted

- `201 Created` means the request succeeded and the resource now exists. Feedback is added to the list before the response is sent.
- `202 Accepted` means the request was received, but processing has not finished. It is used when work is queued for later processing.

The application creates feedback immediately, so `201 Created` is appropriate.

## 5. Request and Response DTOs (#682)

### What Is a DTO?

A Data Transfer Object (DTO) carries data between the client and the API. It separates API data from internal model classes.

### Why Separate Request and Response DTOs?

- Request DTOs define which fields the client can send.
- Response DTOs define which fields the API returns.
- This separation protects internal fields and gives the API control over its response structure.

### DTOs Implemented

- `CustomerRequest`: accepts the customer name.
- `CustomerResponse`: returns the customer ID, name, and message type.
- `FeedbackRequest`: accepts the feedback message and customer ID.
- `FeedbackResponse`: returns the feedback ID, message, customer ID, and message type.

The POST and PUT endpoints for customers and feedback accept request DTOs and return response DTOs.

The `type` field was added to the feedback DTOs later (see section 8).

### Object Chaining

`CustomerResponse` includes a `setMessageType()` method that returns `this`.

The customer creation controller uses this method through method chaining to set the response message.

### What the Client Can No Longer Control

The client can no longer set the ID of a new customer or feedback record through the request DTOs. The application generates these IDs using UUID. `FeedbackRequest` still accepts `customerId` to link feedback to a customer.

### Postman Testing

| Operation | Method | Expected status |
|---|---|---|
| Create customer | POST `/customers` | 201 Created |
| Update customer | PUT `/customers/{id}` | 200 OK |
| Create feedback | POST `/feedback` | 201 Created |
| Update feedback | PUT `/feedback/{id}` | 200 OK |

All four operations passed testing in Postman.

### Blockers and Challenges

No blockers.

The main challenge was converting between request DTOs, model objects, and response DTOs while preserving the existing service logic and customer validation.

## 6. Service Unit Tests (#708)

Unit tests were added for:

- `CustomerService`
- `FeedbackService`

The tests cover service operations and business logic, including customer validation and feedback management.

### Test Results

The Maven test command was:

`.\mvnw.cmd clean test`

Results at the time of issue #708:

- Total tests: 26
- Failures: 0
- Errors: 0
- Skipped: 0
- Build: SUCCESS

These tests verify service behaviour without requiring HTTP requests.

## 7. Customer ID in a Header (#710)

> **Status:** This change is not part of the code in this project. Here, feedback POST still reads `customerId` from the request body. The description below applies to the separate #710 work.

### Reading the Request Header

The feedback POST handler reads the customer ID from the `X-Customer-Id` request header using Spring's `@RequestHeader`.

The customer ID is no longer taken from the request body's `customerId` field when creating feedback.

The controller assigns the header value to `feedback.customerId` before calling `FeedbackService.createFeedback()`.

### Validation and Error Handling

The POST handler checks the request data:

- Missing header: Spring returns `400 Bad Request` because the header is required by default.
- Blank header: The controller returns `400 Bad Request` with a custom message.
- Unknown customer ID: `FeedbackService` checks whether the customer exists and returns `400 Bad Request` if it does not.
- Missing or blank feedback message: The controller returns `400 Bad Request`.
- Valid request: The API creates the feedback and returns `201 Created`.

### Why Use a Request Header?

The header separates customer identification from the feedback content.

The controller gets the customer ID from `X-Customer-Id`, then passes it to the service for customer validation.

If the request body contains a different `customerId`, the header value takes precedence because the controller assigns the header value to the feedback model.

### Postman Testing

The following cases were tested:

- Valid customer ID supplied through the header.
- Missing `X-Customer-Id` header.

Both cases were tested against the POST feedback endpoint.

Additional cases to verify:

- Blank customer ID header.
- Unknown customer ID.
- Blank feedback message.

A successful feedback creation should return `201 Created`. Invalid requests should return `400 Bad Request`.

### Spring's Default Missing-Header Behaviour

The `@RequestHeader` annotation requires the header by default.

When the header is missing, Spring rejects the request before the controller method executes and returns `400 Bad Request`.

The controller handles a different case when the header exists but contains a blank value. It returns a custom error message.

### Blockers and Challenges

No blockers were reported.

The main challenge was moving customer identification from the request body to the request header while preserving the existing service validation.

The PUT handler remains unchanged and continues to use the request body's `customerId`.

## 8. Enum Refactor (#761 — Part 1)

### FeedbackType Enum

Created the `FeedbackType` enum with three values:

- `PRAISE`
- `COMPLAIN`
- `SUGGESTION`

The enum adds a new `type` field for the feedback category, limited to a defined set of allowed values.

### Updated Classes

Updated the following classes to use `FeedbackType`:

- `Feedback`
- `FeedbackRequest`
- `FeedbackResponse`
- `FeedbackService`
- `FeedbackController`

The feedback type is represented by the enum throughout the application.

The response DTO also retains `messageType` as an operation label. This is separate from the feedback category represented by `type`.

### Validation

The application accepts exact enum names and rejects invalid values.

The enum has no custom conversion. Jackson converts a valid JSON string to the matching enum value. An unknown value such as `BOGUS` causes a JSON conversion error, which Spring returns as `400 Bad Request`.

The service rejects a missing type with `400 Bad Request`.

Known limitation: Jackson also reads a JSON number as the position of an enum value, so `1` is accepted as `COMPLAIN`.

### Validation Tests

The following inputs were tested:

| Input | Expected result |
|---|---|
| `PRAISE` | Accepted |
| `BOGUS` | 400 Bad Request |
| `praise` | 400 Bad Request |
| Empty string | 400 Bad Request |
| `null` | 400 Bad Request |
| Missing type | 400 Bad Request |
| Numeric value, for example `1` | Accepted as the enum position (`COMPLAIN`). Not rejected. |

The service also checks for a missing feedback type during creation and updating.

### Test Results

Added controller and service tests for feedback type validation.

The complete Maven test command was:

`.\mvnw.cmd clean test`

Results before adding Spring Security:

- Total tests: 36
- Failures: 0
- Errors: 0
- Skipped: 0
- Build: SUCCESS

## 9. Default Spring Security (#761 — Part 2)

### Dependency

Added `spring-boot-starter-security` to `pom.xml`.

No custom security configuration was added during this part.

Spring Boot enabled its default security behaviour and generated a temporary password for the default `user` account.

### Default Login Behaviour

- Opening `/feedback` in the browser redirected to the default Spring Security login page.
- Logging in with username `user` and the generated password allowed access to `/feedback`.
- The browser received a `JSESSIONID` cookie after successful login.

### Session Cookie

Inspected the browser's Application tab in Developer Tools.

Found the `JSESSIONID` cookie for `localhost`.

The cookie identifies the browser session used by the application.

### Postman Authentication Tests

| Test | Result |
|---|---|
| GET `/feedback` without credentials | 401 Unauthorized |
| GET `/feedback` with Basic Auth | 200 OK |
| POST without credentials | 401 Unauthorized |
| GET with Basic Auth and without the session cookie | 200 OK |

### CSRF Protection

Spring Security enables CSRF protection by default.

POST requests require a valid CSRF token. Basic Auth alone does not satisfy this requirement.

Enabled Spring Security DEBUG logging in `application.properties`:

`logging.level.org.springframework.security=DEBUG`

The terminal showed:

`Invalid CSRF token found for http://localhost:8081/customers`

It also showed:

`Responding with 403 status code`

This confirms that Spring Security rejected the POST request because of CSRF validation.

Postman displayed `401 Unauthorized` during some POST attempts. The DEBUG log identified the CSRF rejection and recorded a `403 Forbidden` response. Both observations are retained here because the displayed Postman status and the logged rejection did not match consistently.

### Findings

- Authentication verifies the identity of the user.
- Authorization determines what an authenticated user can access.
- Session-based authentication uses a session identifier such as `JSESSIONID`.
- HTTP Basic sends credentials through the Authorization header.
- CSRF protection checks requests that can change application state.
- A successful GET request does not mean that a POST request will pass CSRF validation.

Part 2 was completed without adding a custom security configuration.

## 10. HTTP Basic Authentication and Roles (#761 — Part 3)

> **Note:** Section 15 supersedes the users and access rules described here.

### Security Configuration

Created `SecurityConfig` to configure HTTP Basic authentication and role-based access control.

The configuration includes:

- `SecurityFilterChain` to define HTTP security rules.
- HTTP Basic authentication.
- `BCryptPasswordEncoder` to encode passwords.
- `InMemoryUserDetailsManager` to store two users in memory.
- CSRF protection disabled for this API exercise so Postman can send POST and DELETE requests using Basic Auth.

### In-Memory Users

Created two users with the following credentials:

| Username | Password | Role |
|---|---|---|
| `admin` | `admin123` | ADMIN |
| `customer` | `customer123` | CUSTOMER |

These credentials are for this training exercise only.

### Authorization Rules

Configured the following access rules:

| HTTP method | Endpoint | Allowed roles |
|---|---|---|
| GET | `/feedback` | ADMIN, CUSTOMER |
| POST | `/feedback` | ADMIN, CUSTOMER |
| DELETE | `/feedback/**` (single and delete-all) | ADMIN only |

Other endpoints require authentication through the configured security chain.

### CSRF Configuration

Disabled CSRF protection in the security configuration for this API exercise.

This allowed Postman to send POST and DELETE requests using HTTP Basic authentication without supplying a CSRF token.

This differs from Part 2, where the default Spring Security configuration rejected POST requests because of CSRF validation.

### Postman Testing

Created a customer using:

- POST `/customers`
- Basic Auth with the CUSTOMER account.
- JSON body containing the customer name.

The API returned `201 Created` and generated a customer ID.

Used that customer ID to create feedback.

The following tests were completed:

| Test | Credentials | Expected | Actual |
|---|---|---:|---:|
| GET `/feedback` | No Auth | 401 | 401 |
| GET `/feedback` | CUSTOMER | 200 | 200 |
| GET `/feedback` | ADMIN | 200 | 200 |
| POST `/feedback` | CUSTOMER | 201 | 201 |
| POST `/feedback` | ADMIN | 201 | 201 |
| DELETE `/feedback/{id}` | CUSTOMER | 403 | 403 |
| DELETE `/feedback/{id}` | ADMIN | 200 | 200 |
| GET `/feedback` with wrong password | CUSTOMER | 401 | 401 |

All tested authentication and authorization results matched the expected status codes.

### Authentication vs Authorization

- Authentication verifies who the user is.
- Authorization determines what the authenticated user is allowed to do.

For example, both ADMIN and CUSTOMER can create feedback. Only ADMIN can delete feedback.

### Role-Based Access Control (RBAC)

Role-Based Access Control assigns permissions according to a user's role.

In this application:

- ADMIN can access the permitted feedback operations, including deletion.
- CUSTOMER can retrieve and create feedback but cannot delete it.

Spring Security checks the user's granted authority before allowing access to a protected endpoint.

### HTTP Basic Authentication

HTTP Basic Authentication sends a username and password in the HTTP Authorization header.

The credentials are Base64-encoded. Base64 is not encryption.

HTTPS is required to protect credentials while they travel over a network.

### HTTP Basic vs Session Authentication

- HTTP Basic sends credentials through the Authorization header with each authenticated request.
- Session authentication uses a session identifier, commonly stored in a `JSESSIONID` cookie.
- Session authentication allows the server to maintain authentication state between requests.

### JWT and OAuth

JWT and OAuth were reviewed as part of the learning task. They were not implemented.

- JWT is a token format that contains claims and consists of three main parts: header, payload, and signature.
- OAuth 2.0 is an authorization framework that allows applications to obtain limited access to resources.

## 11. Final Maven Test Results (#761)

Added `spring-boot-starter-security-test` as a test dependency.

Updated `FeedbackControllerTest` to use `@WithMockUser(roles = "CUSTOMER")` so the controller tests run with an authenticated user.

The security configuration remained enabled during testing.

Executed:

`.\mvnw.cmd clean test`

Final results:

| Test class | Tests | Failures |
|---|---:|---:|
| `FeedbackControllerTest` | 7 | 0 |
| `FeedbackCrudCustomerLinkApplicationTests` | 1 | 0 |
| `CustomerServiceTest` | 11 | 0 |
| `FeedbackServiceTest` | 17 | 0 |
| Total | 36 | 0 |

- Errors: 0
- Skipped: 0
- Build: SUCCESS

All 36 tests passed with Spring Security enabled.

## 12. Postman Testing Summary

> **Note:** These results predate #799. See section 15 for the current access rules.

| Operation | Method | Expected status |
|---|---|---|
| Create customer | POST `/customers` | 201 Created |
| Update customer | PUT `/customers/{id}` | 200 OK |
| Create feedback | POST `/feedback` | 201 Created |
| Update feedback | PUT `/feedback/{id}` | 200 OK |
| Get all feedback | GET `/feedback` | 200 OK |
| Get feedback by ID | GET `/feedback/{id}` | 200 OK |
| Delete feedback | DELETE `/feedback/{id}` | 200 OK |
| GET without authentication | GET `/feedback` | 401 Unauthorized |
| GET with Basic Auth | GET `/feedback` | 200 OK |
| GET with wrong password | GET `/feedback` | 401 Unauthorized |
| POST as CUSTOMER | POST `/feedback` | 201 Created |
| POST as ADMIN | POST `/feedback` | 201 Created |
| DELETE as CUSTOMER | DELETE `/feedback/{id}` | 403 Forbidden |
| DELETE as ADMIN | DELETE `/feedback/{id}` | 200 OK |

## 13. Implementation Compatibility

The current project uses the following names:

- Endpoint: `/feedback`
- Request fields: `message`, `customerId`, and `type`
- Customer identifier in the response: `customerId`

The original issue #710 description specifies `/feedbacks`, request fields `comment` and `type`, and response field `belongsToId`.

The `X-Customer-Id` header change from #710 is not in this project. These differences should be confirmed against the expected project requirements before claiming compliance with issue #710.

## 14. Official References

### Spring MVC and REST

- [Spring MVC Request Headers](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-methods/requestheader.html)
- [Spring ResponseEntity](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-methods/return-types.html)

### Spring Security

- [Spring Security Reference](https://docs.spring.io/spring-security/reference/)
- [HTTP Basic Authentication](https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/basic.html)
- [Session Management](https://docs.spring.io/spring-security/reference/servlet/authentication/session-management.html)
- [CSRF Protection](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html)
- [Spring Security Testing](https://docs.spring.io/spring-security/reference/servlet/test/index.html)
- [Spring Boot Testing](https://docs.spring.io/spring-boot/reference/testing/index.html)

### JWT and OAuth

- [JSON Web Tokens](https://jwt.io/introduction)
- [OAuth 2.0](https://oauth.net/2/)

## 15. HTTP Basic Authentication, Three Roles and Customer Profile (#799)

### Three-Role Security Configuration

Updated `SecurityConfig` to use three roles:

- `ADMIN`
- `CUSTOMER`
- `MAINTAINER`

Enabled method-level security using `@EnableMethodSecurity`.

The application uses:

- HTTP Basic Authentication.
- `InMemoryUserDetailsManager`.
- `BCryptPasswordEncoder`.
- `SecurityFilterChain`.
- `@PreAuthorize` for method-level authorization.
- Disabled CSRF for this API exercise.

### In-Memory Users

Created four users:

| Username | Password | Role | Customer ID |
|---|---|---|---|
| `admin` | `admin123` | ADMIN | None |
| `maintainer` | `maintainer123` | MAINTAINER | None |
| `customer1` | `customer123` | CUSTOMER | C001 |
| `customer2` | `customer456` | CUSTOMER | C002 |

These credentials are for this training exercise only.

### Role-Based Access Rules

| Method | Endpoint | Allowed roles |
|---|---|---|
| GET | `/customers` | ADMIN |
| GET | `/customers/{id}` | ADMIN |
| POST | `/customers` | ADMIN |
| PUT | `/customers/{id}` | ADMIN |
| DELETE | `/customers/{id}` | ADMIN |
| GET | `/feedback` | ADMIN, MAINTAINER |
| GET | `/feedback/{id}` | ADMIN, MAINTAINER |
| POST | `/feedback` | ADMIN, CUSTOMER |
| PUT | `/feedback/{id}` | ADMIN |
| DELETE | `/feedback/{id}` | ADMIN |
| DELETE | `/feedback` | ADMIN |
| GET | `/customers/{id}/feedback` | ADMIN, MAINTAINER |
| GET | `/customers/profile` | CUSTOMER |

### Code Changes

- `SecurityConfig`: added `@EnableMethodSecurity`, the `MAINTAINER` role, and the four users, which replace the old `customer` user.
- `SecurityConfig`: changed the `GET /feedback` rule from `ADMIN, CUSTOMER` to `ADMIN, MAINTAINER`. The `POST /feedback` and `DELETE /feedback/**` rules did not change.
- `CustomerController`: added `@PreAuthorize("hasRole('ADMIN')")` at class level.
- `FeedbackController`: added `@PreAuthorize` to `GET /feedback/{id}`, `PUT /feedback/{id}`, `DELETE /feedback`, and `GET /customers/{id}/feedback`.
- `CustomerProfileController`: new class.

### Customer Profile Endpoint

Created `CustomerProfileController` with the endpoint:

`GET /customers/profile`

The endpoint does not accept a customer ID through the URL, request body, or header.

It uses Spring Security's `Authentication` parameter to identify the authenticated username.

An in-memory mapping links usernames to customer IDs:

| Username | Customer ID |
|---|---|
| `customer1` | C001 |
| `customer2` | C002 |

The endpoint returns the authenticated username and its linked customer ID.

Users without a linked customer ID receive `403 Forbidden`.

The profile currently returns only the username and customer ID. It does not return a customer name because the profile mapping does not contain customer records.

### Postman Testing

Profile endpoint results:

| Username | Expected | Actual |
|---|---:|---:|
| customer1 | 200 OK | 200 OK |
| customer2 | 200 OK | 200 OK |
| admin | 403 Forbidden | 403 Forbidden |
| maintainer | 403 Forbidden | 403 Forbidden |
| No credentials | 401 Unauthorized | 401 Unauthorized |

Feedback endpoint results:

| Operation | Username | Expected | Actual |
|---|---|---:|---:|
| GET `/feedback` | maintainer | 200 | 200 |
| GET `/feedback` | customer1 | 403 | 403 |
| POST `/feedback` | customer1 | 201 | 201 |
| DELETE `/feedback/{id}` | customer1 | 403 | 403 |
| DELETE `/feedback/{id}` | admin | 200 | 200 |

The feedback creation request used the generated UUID of an existing customer. An earlier request using `C001` returned `400 Bad Request` because the existing customer records use UUIDs.

### Authentication and Authorization Findings

- `401 Unauthorized` means authentication is missing or invalid.
- `403 Forbidden` means the user is authenticated but lacks permission.
- HTTP Basic credentials use Base64 encoding.
- Base64 is not encryption.
- HTTPS is required to protect credentials in transit.
- `Authentication.getName()` identifies the authenticated username.
- `@PreAuthorize` checks role permissions before a protected method executes.

### Maven Test Results

Executed:

`.\mvnw.cmd clean test`

Results:

| Test class | Tests | Failures |
|---|---:|---:|
| FeedbackControllerTest | 7 | 0 |
| FeedbackCrudCustomerLinkApplicationTests | 1 | 0 |
| CustomerServiceTest | 11 | 0 |
| FeedbackServiceTest | 17 | 0 |
| Total | 36 | 0 |

- Errors: 0
- Skipped: 0
- Build: SUCCESS

The controller tests only call `POST /feedback`. The 36 tests do not exercise the new role rules or the profile endpoint.

### Blockers and Remaining Verification

- The project uses `/feedback`, while the ticket describes `/feedbacks`. The existing project route was retained.
- Customer CRUD role restrictions still need Postman verification.
- The profile returns the mapped customer ID rather than a customer record.
- The role restrictions on all feedback endpoints should be checked against the ticket requirements.
- Known gap: `POST /feedback` accepts any `customerId` in the request body, so a customer can create feedback as another customer.

### Official References

- [Spring Security HTTP Basic Authentication](https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/basic.html)
- [Spring Security Method Security](https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html)
- [Spring Security Authentication Architecture](https://docs.spring.io/spring-security/reference/servlet/authentication/architecture.html)
- [Spring Security Testing](https://docs.spring.io/spring-security/reference/servlet/test/index.html)

## 16. Issue #800 – Swagger UI, Public API Documentation and OpenAPI

### Objective

Add Swagger UI to the existing Spring Boot application, expose the documentation without authentication, and use Swagger UI to test secured API endpoints.

### 1. Dependency

Added the Springdoc OpenAPI UI dependency to `pom.xml`.

- Group ID: `org.springdoc`
- Artifact ID: `springdoc-openapi-starter-webmvc-ui`
- Version: `3.2.1`

The dependency provides Swagger UI and generates an OpenAPI specification from the Spring MVC application.

### 2. Swagger UI Configuration

Added the following property to `application.properties`:

`springdoc.swagger-ui.path=/docs`

Swagger UI is accessible at:

`http://localhost:8081/docs`

The application runs on port 8081.

### 3. Public Security Paths

Added `permitAll()` rules before the existing role-based rules and `.anyRequest().authenticated()` in `SecurityConfig`.

The public paths are:

- `/docs`
- `/docs/**`
- `/swagger-ui/**`
- `/v3/api-docs/**`
- `/v3/api-docs.yaml`

These paths allow access to the Swagger UI, its resources and the OpenAPI specification without authentication.

The existing application endpoint security rules remain in place.

### 4. HTTP Basic Authentication

Added OpenAPI annotations to `FeedbackCrudCustomerLinkApplication`:

- `@OpenAPIDefinition`
- `@SecurityRequirement`
- `@SecurityScheme`

Configured HTTP Basic authentication so Swagger UI displays the Authorize button.

### 5. Swagger and Security Testing

Verified the following:

| Test | Expected status | Result |
|---|---:|---|
| Swagger UI `/docs` | UI loads | Passed |
| OpenAPI JSON `/v3/api-docs` | 200 | Passed |
| GET `/feedback` with ADMIN credentials | 200 | Passed |
| GET `/feedback` without credentials | 401 | Passed |
| GET `/customers` with CUSTOMER credentials | 403 | Passed |

The application returned 401 for unauthenticated requests and 403 for authenticated users without the required role.

### 6. OpenAPI Specification

Downloaded the generated OpenAPI JSON from:

`http://localhost:8081/v3/api-docs`

Saved the file as `openapi.json` in the project root.

Example endpoint from the specification:

- Path: `/feedback`
- Method: `GET`
- Response code: `200`

The specification describes the endpoint and its expected response.

### 7. OpenAPI vs Swagger UI

OpenAPI is a standard format that describes an API, including its paths, HTTP methods, parameters and responses.

Swagger UI is a web interface that reads the OpenAPI specification and allows users to explore and send API requests.

### 8. Security Concepts

- `permitAll()` allows requests to the specified paths without authentication.
- `authenticated()` requires a valid authenticated user.
- Security rule order matters because Spring Security evaluates authorization rules from top to bottom.
- Public API documentation can expose endpoint structures and information about an application. Production deployments should restrict or disable public documentation when appropriate.

### 9. Build and Tests

Executed:

`.\mvnw.cmd clean test`

Results:

- Tests run: 36
- Failures: 0
- Errors: 0
- Skipped: 0
- Build: SUCCESS

The application started successfully using Spring Boot 4.1.2 and Java 17.

### 10. Blockers and Observations

No blockers.

The application uses port 8081 rather than 8080. Initial browser tests against port 8080 returned 404. Using the correct port resolved the issue.

One important observation was the difference between 401 Unauthorized and 403 Forbidden when testing Spring Security.

### References

- Springdoc OpenAPI: https://springdoc.org/
- Spring Security Authorization: https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html
- OpenAPI Specification: https://spec.openapis.org/oas/latest.html

## 17. Issue #832 – Spring Data JPA and Oracle

### Objective

Replace the in-memory storage with Spring Data JPA and an Oracle database so that customer and feedback data survives an application restart.

### Implementation

- Added the `spring-boot-starter-data-jpa` and `ojdbc11` (Oracle JDBC) dependencies. Both versions are managed by the Spring Boot parent.
- Configured Oracle Free through Docker. The container is named `desk-oracle` and uses the image `gvenzl/oracle-free:23-slim-faststart`. It publishes port 1521, and the application connects to the `FREEPDB1` service.
- Converted `Customer` and `Feedback` into JPA entities.
  - Both use a UUID-generated `String` ID.
  - `Feedback` replaces the `customerId` text field with a `@ManyToOne` `Customer` reference, joined through the `customer_id` column.
  - `Feedback.message` is stored in the `feedback_message` column.
  - `Feedback.type` is stored as text with `@Enumerated(EnumType.STRING)`.
- Added `CustomerRepository` and `FeedbackRepository`, both extending `JpaRepository` with `String` IDs. `FeedbackRepository` also has `findByCustomer_Id` and `existsByCustomer_Id`.
- Updated `CustomerService` and `FeedbackService` to use the repositories.
  - The API still accepts and returns `customerId`. The service looks up the `Customer` for that ID and returns `400 Bad Request` if it does not exist.
  - `CustomerService.deleteCustomer` throws `409 Conflict` if the customer still has feedback.
- Removed `InMemoryDataStore` and its `store` package after confirming that nothing referenced it.
- Updated the tests to use mocked repositories. `CustomerServiceTest` and `FeedbackServiceTest` use Mockito. `FeedbackControllerTest` mocks `FeedbackService` and runs as a `@WebMvcTest`.

### Database Connection Settings

The datasource username and password are not stored in the project. `application.properties` reads them from environment variables:

- `ORACLE_DB_USERNAME`
- `ORACLE_DB_PASSWORD`

Set both variables before starting the application or running the tests. Without them the application fails to start because Spring cannot resolve the placeholders.

### Schema Generation: create vs update

| `spring.jpa.hibernate.ddl-auto` | Behaviour at startup |
|---|---|
| `create` | Drops and recreates the tables. Records are lost on every restart. |
| `update` | Updates the database schema while preserving existing data. |

### Persistence Verification

Tested with `create`:

- Created a customer and linked feedback through the API.
- Both records were returned correctly.
- After restarting the application, both lists were empty.

Tested with `update`:

- Created a customer and linked feedback.
- After restarting the application, the customer and the feedback were still returned.
- `GET /customers/{id}/feedback` returned the feedback for that customer.
- Deleting the customer while feedback still referenced it returned `409 Conflict`.

The application is configured with `update`.

### Bug Found During Testing

The first `POST /customers` returned `500 Internal Server Error`. `CustomerController` assigned its own UUID before saving. JPA treated the customer as an existing row and threw a `StaleObjectStateException`. Removing the manual ID assignment fixed it, because JPA now generates the ID.

### Test Results

Executed:

`.\mvnw.cmd clean test`

Results:

| Test class | Tests | Failures |
|---|---:|---:|
| `FeedbackCrudCustomerLinkApplicationTests` | 1 | 0 |
| `FeedbackControllerTest` | 16 | 0 |
| `CustomerServiceTest` | 13 | 0 |
| `FeedbackServiceTest` | 18 | 0 |
| Total | 48 | 0 |

- Errors: 0
- Skipped: 0
- Build: SUCCESS

The application test connects to the real Oracle database, so the container must be running and both environment variables must be set.

### Observations

- `GET /feedback`, `GET /feedback/{id}` and `GET /customers/{id}/feedback` return `Feedback` entities, so their JSON contains a nested `customer` object instead of a `customerId` field. `POST` and `PUT` responses still return `customerId` through `FeedbackResponse`.
- The application took about 170 seconds to start in one run against the Oracle container.