# Employees API — #549

## HTTP methods

- GET reads employees without changing the list.
- POST adds an employee using the JSON request body.
- PUT replaces the data of an existing employee.
- DELETE removes one employee, or clears the list after confirmation.
- QUERY reads data using search instructions in a request body without
  requesting a change to the stored data. It is not implemented here.

## Decisions

- Employee IDs are text values supplied by the client.
- A missing ID returns 404 Not Found with a message.
- POST returns 201 Created.
- Successful GET, PUT and DELETE requests return 200 OK.
- PUT keeps the ID from the URL and updates the name.
- Deleting all employees requires the exact query value confirm=true.
- Missing or different confirmation values return 400 without deleting.
- Employees are stored in memory and disappear when the server stops.

## Testing

Not run yet. Record actual Postman requests, statuses and responses here
after testing.

## Blockers

Local build and server testing are pending.

## Service Layer — #594

### What I changed

I refactored the Employees resource. I moved the employee list,
searching, adding, updating and deleting into EmployeeService,
inside the service package.

EmployeeController now handles the HTTP requests and calls the
matching service method. The URLs, request bodies and responses
remain the same.

### Service and dependency injection

A service is a class that contains the work the application performs.
Keeping this work in EmployeeService makes the controller smaller
and puts the employee logic in one place.

A Spring bean is an object created and managed by Spring.
@Service makes EmployeeService available as a bean, and @Autowired
asks Spring to supply it to EmployeeController. I do not create
EmployeeService with new.

### Testing

Testing status: pending confirmation.

Check these requests and record their actual results:
- POST /employees
- GET /employees
- GET /employees/{id}
- PUT /employees/{id}
- DELETE /employees/{id}
- DELETE /employees?confirm=true
- DELETE /employees without confirmation: 400, nothing deleted
- DELETE /employees?confirm=false: 400, nothing deleted
- GET, PUT and DELETE with a missing ID: 404

### Blockers

Record any errors here, including the exact error message.
If all checks pass, replace this with "No blockers" and describe
one thing that was harder than expected.

## Part 2 — #550

### Decisions

- Missing customers and feedback return 404 with a message.
- Unknown customerId values return 400 on feedback POST and PUT.
- A customer with feedback cannot be deleted: the server returns 409.
- Their feedback must be deleted before deleting the customer.
- PUT keeps the ID from the URL.
- GET /customers/{id}/feedback returns only that customer's feedback.
- Existing customers with no feedback receive an empty array.

### Implementation reference

The Customer model and basic GET/POST structure follow the trainer's
desk-api example. Customer lookup was adapted to return 404.
Customer PUT/DELETE and feedback endpoints were added for Part 2.

### Testing

Pending. Replace this section with actual requests, status codes and
responses after running Postman.

### Blockers

Build and endpoint testing are pending.


## ResponseEntity and Streams — #595

### ResponseEntity

ResponseEntity lets the controller return a response body and an
HTTP status together. The service finds or changes employees,
and the controller chooses the response based on the result.

### 201 compared with 202

201 Created means the request succeeded and created a resource.
202 Accepted means the request was accepted, but processing has
not finished yet.

My POST adds the employee immediately, so I use 201 Created.

Source:
https://www.rfc-editor.org/rfc/rfc9110.html#section-15.3.2
https://www.rfc-editor.org/rfc/rfc9110.html#section-15.3.3

### Stream practice

filter keeps the employees that match a condition, such as names
starting with S.

map changes each employee into another value, such as their name.

findFirst returns the first match inside an Optional. I check
whether it contains an employee before using get().

### Existing safeguard

Delete all still requires the exact query value confirm=true.
Without it, the API returns 400 and keeps the employees.

### Testing

Pending: record actual Postman statuses and response bodies here.
Also include the actual output from StreamPractice.

### Blockers

Testing is pending. Record any exact errors here.
After successful testing, replace this with No blockers and one
thing that was harder than expected.

## Request and Response DTOs — #682

A data transfer object (DTO) defines the fields that travel between the client and the API.
The request DTO lists what the client can send. The response DTO lists what the API sends back.
On both create endpoints, the server generates the resource ID. Sending `"id":"client-choice"`
does not set the customer or feedback ID. A feedback request can still send `customerId` to
link the feedback to an existing customer.

`CustomerResponse.setMessage(...)` returns the same response object. The customer controller
uses that method in a chain when it builds its response, following the pattern practised in
[Part 1 (#681)](https://github.com/CodelineAtyab/RedStackExperimentProject/issues/681).

Reference — [Trainer's desk-api example, commit 43687de](https://github.com/CodelineAtyab/RedStackExperimentProject/tree/43687de/experiments_area/from_atyab/desk-api).

### Verification

`mvn clean package` passed. The Postman collection ran locally through Newman with
8 requests and 16 passing assertions.

The customer POST sent `{"id":"client-choice","name":"Sara"}`. The feedback POST sent
`{"id":"client-choice","message":"Great service","customerId":"309c75e5-a2b9-44af-a14e-619da2273f27"}`. The last feedback POST sent
`{"message":"Invalid customer","customerId":"client-choice"}`.

| Request | HTTP status | Observed response |
| --- | --- | --- |
| `POST /customers` | 201 Created | `{"id":"309c75e5-a2b9-44af-a14e-619da2273f27","name":"Sara","message":"Created"}` |
| `GET /customers/{customerId}` | 200 OK | `{"id":"309c75e5-a2b9-44af-a14e-619da2273f27","name":"Sara","message":"Customer exists"}` |
| `GET /customers/client-choice` | 404 Not Found | `{"id":null,"name":null,"message":"Customer client-choice not found"}` |
| `POST /feedback` | 201 Created | `{"id":"f958cf6a-2ace-40e0-81aa-1f0dc55f9331","message":"Great service","customerId":"309c75e5-a2b9-44af-a14e-619da2273f27"}` |
| `GET /feedback/{feedbackId}` | 200 OK | `{"id":"f958cf6a-2ace-40e0-81aa-1f0dc55f9331","message":"Great service","customerId":"309c75e5-a2b9-44af-a14e-619da2273f27"}` |
| `GET /feedback/client-choice` | 404 Not Found | `{"id":null,"message":"Feedback client-choice not found","customerId":null}` |
| `POST /feedback` with unknown customer | 400 Bad Request | `{"timestamp":"2026-11-29T06:04:12.314Z","status":400,"error":"Bad Request","message":"Cannot save feedback: customer does not exist.","path":"/feedback"}` |
| `GET /customers/{customerId}/feedback` | 200 OK | `[{"customerId":"309c75e5-a2b9-44af-a14e-619da2273f27","id":"f958cf6a-2ace-40e0-81aa-1f0dc55f9331","message":"Great service"}]` |

### Blockers

No blockers. The part that took the most care was separating the feedback's generated ID
from the customer ID supplied with the feedback request.

## Service Unit Tests — #708

| Service | Tests passed |
| --- | ---: |
| `CustomerService` | 8 |
| `EmployeeService` | 8 |
| `FeedbackService` | 11 |

Each test class creates fresh service instances with `new` in `@BeforeEach`.
`FeedbackService` now receives its `CustomerService` through its constructor.
This lets the tests use a real in-memory customer store without a Spring context.

No bugs found. One detail the tests confirmed is that an unknown employee ID
returns `null`, while unknown customer and feedback IDs throw a
`ResponseStatusException` with status 404.

No blockers.

Maven output from `mvn -B -f experiments_area/from_abdullah/EmployeesApi/pom.xml clean test`

```text
[INFO] Tests run: 27, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The packaged API started successfully. `POST /customers` and `POST /feedback`
both returned 201, and the feedback response contained the created customer's ID.

Reference — [The trainer's FeedbackServiceTest](https://github.com/CodelineAtyab/RedStackExperimentProject/blob/feature/our-first-rest-api/experiments_area/from_atyab/desk-api/src/test/java/com/reddesk/desk_api/service/FeedbackServiceTest.java).

## Controller Refactor — #709

### Endpoint checklist

| Controller | Handler | HTTP route |
| --- | --- | --- |
| `CustomerController` | `addCustomer` | `POST /customers` |
| `CustomerController` | `getAllCustomers` | `GET /customers` |
| `CustomerController` | `getCustomer` | `GET /customers/{id}` |
| `CustomerController` | `updateCustomer` | `PUT /customers/{id}` |
| `CustomerController` | `deleteCustomer` | `DELETE /customers/{id}` |
| `CustomerController` | `getCustomerFeedback` | `GET /customers/{id}/feedback` |
| `EmployeeController` | `addEmployee` | `POST /employees` |
| `EmployeeController` | `getAllEmployees` | `GET /employees` |
| `EmployeeController` | `getEmployee` | `GET /employees/{id}` |
| `EmployeeController` | `updateEmployee` | `PUT /employees/{id}` |
| `EmployeeController` | `deleteEmployee` | `DELETE /employees/{id}` |
| `EmployeeController` | `deleteAllEmployees` | `DELETE /employees?confirm=true` |
| `FeedbackController` | `addFeedback` | `POST /feedback` |
| `FeedbackController` | `getAllFeedback` | `GET /feedback` |
| `FeedbackController` | `getFeedback` | `GET /feedback/{id}` |
| `FeedbackController` | `updateFeedback` | `PUT /feedback/{id}` |
| `FeedbackController` | `deleteFeedback` | `DELETE /feedback/{id}` |

### HTTP status decisions

Successful reads and updates return 200. A successful create returns 201, and a
successful delete returns 202 with a message under the team convention.
RFC 9110 describes 202 for a deletion that is still pending, 200 for a completed
deletion with a status message, and 204 for a completed deletion with no response body.
For this app outside the exercise, I would choose 200 because the deletion completes
immediately and the API sends a message. [RFC 9110 §9.3.5](https://www.rfc-editor.org/rfc/rfc9110.html#section-9.3.5)

An invalid body field such as an unknown feedback `customerId` returns 400. A missing
resource named by an ID in the URL returns 404. A customer with linked feedback still
returns 409 on deletion, and bulk employee deletion requires `confirm=true`.

`POST /feedback` and `PUT /feedback/{id}` require `message`, `customerId`, and `type`.
The accepted types are `PRAISE`, `COMPLAIN`, and `SUGGESTION`. Posting `"type":"ANGRY"`
returned 400 with a JSON parse error. Spring could not convert the value to `FeedbackType`
during body binding, so the handler did not run.

Reference — [Trainer's FeedbackController](https://github.com/CodelineAtyab/RedStackExperimentProject/blob/feature/our-first-rest-api/experiments_area/from_atyab/desk-api/src/main/java/com/reddesk/desk_api/controller/FeedbackController.java).

### Verification

Maven reported `BUILD SUCCESS` with 27 service tests, zero failures, zero errors,
and zero skipped. A Postman collection run locally through Newman sent 53 requests
and passed all 105 assertions. `{{cid}}` and `{{fid}}` were set from the create responses.

| # | Request | JSON body | Observed status |
| ---: | --- | --- | --- |
| 1 | `GET /customers` | — | 200 OK |
| 2 | `GET /employees` | — | 200 OK |
| 3 | `GET /feedback` | — | 200 OK |
| 4 | `POST /customers` | `{}` | 400 Bad Request |
| 5 | `POST /customers` | `{"name":" "}` | 400 Bad Request |
| 6 | `POST /customers` | — | 400 Bad Request |
| 7 | `POST /customers` | `{"name":"Sara"}` | 201 Created |
| 8 | `GET /customers/{{cid}}` | — | 200 OK |
| 9 | `GET /customers/missing` | — | 404 Not Found |
| 10 | `GET /customers/{{cid}}/feedback` | — | 200 OK |
| 11 | `GET /customers/missing/feedback` | — | 404 Not Found |
| 12 | `PUT /customers/{{cid}}` | `{"name":" "}` | 400 Bad Request |
| 13 | `PUT /customers/missing` | `{"name":"Sara"}` | 404 Not Found |
| 14 | `PUT /customers/{{cid}}` | `{"name":"Sara Updated","id":"ignored"}` | 200 OK |
| 15 | `POST /employees` | `{"name":"Sara"}` | 400 Bad Request |
| 16 | `POST /employees` | `{"id":"e709","name":" "}` | 400 Bad Request |
| 17 | `POST /employees` | `{"id":"e709","name":"Sara"}` | 201 Created |
| 18 | `GET /employees/e709` | — | 200 OK |
| 19 | `GET /employees/missing` | — | 404 Not Found |
| 20 | `PUT /employees/e709` | `{"name":" "}` | 400 Bad Request |
| 21 | `PUT /employees/missing` | `{"name":"Valid"}` | 404 Not Found |
| 22 | `PUT /employees/e709` | `{"name":"Sara Updated"}` | 200 OK |
| 23 | `DELETE /employees/e709` | — | 202 Accepted |
| 24 | `DELETE /employees/e709` | — | 404 Not Found |
| 25 | `POST /employees` | `{"id":"e709","name":"Sara"}` | 201 Created |
| 26 | `DELETE /employees` | — | 400 Bad Request |
| 27 | `DELETE /employees?confirm=false` | — | 400 Bad Request |
| 28 | `GET /employees/e709` | — | 200 OK |
| 29 | `DELETE /employees?confirm=true` | — | 202 Accepted |
| 30 | `GET /employees` | — | 200 OK |
| 31 | `POST /feedback` | `{"message":" ","customerId":"{{cid}}","type":"PRAISE"}` | 400 Bad Request |
| 32 | `POST /feedback` | `{"message":"Great","customerId":"{{cid}}"}` | 400 Bad Request |
| 33 | `POST /feedback` | `{"message":"Great","customerId":"missing","type":"PRAISE"}` | 400 Bad Request |
| 34 | `POST /feedback` | `{"message":"Great","customerId":" ","type":"PRAISE"}` | 400 Bad Request |
| 35 | `POST /feedback` | `{"message":"Great","customerId":"{{cid}}","type":"ANGRY"}` | 400 Bad Request |
| 36 | `POST /feedback` | `{"message":"Great","customerId":"{{cid}}","type":0}` | 400 Bad Request |
| 37 | `POST /feedback` | `{"message":"Great","customerId":"{{cid}}","type":"PRAISE"}` | 201 Created |
| 38 | `GET /feedback/{{fid}}` | — | 200 OK |
| 39 | `GET /feedback/missing` | — | 404 Not Found |
| 40 | `GET /feedback` | — | 200 OK |
| 41 | `GET /customers/{{cid}}/feedback` | — | 200 OK |
| 42 | `DELETE /customers/{{cid}}` | — | 409 Conflict |
| 43 | `PUT /feedback/{{fid}}` | `{"message":" ","customerId":"{{cid}}","type":"PRAISE"}` | 400 Bad Request |
| 44 | `PUT /feedback/{{fid}}` | `{"message":"Great","customerId":"{{cid}}"}` | 400 Bad Request |
| 45 | `PUT /feedback/{{fid}}` | `{"message":"Great","customerId":"missing","type":"PRAISE"}` | 400 Bad Request |
| 46 | `PUT /feedback/missing` | `{"message":"Great","customerId":"{{cid}}","type":"PRAISE"}` | 404 Not Found |
| 47 | `PUT /feedback/{{fid}}` | `{"message":"Updated","customerId":"{{cid}}","type":"SUGGESTION"}` | 200 OK |
| 48 | `DELETE /feedback/{{fid}}` | — | 202 Accepted |
| 49 | `DELETE /feedback/{{fid}}` | — | 404 Not Found |
| 50 | `GET /feedback` | — | 200 OK |
| 51 | `DELETE /customers/{{cid}}` | — | 202 Accepted |
| 52 | `DELETE /customers/{{cid}}` | — | 404 Not Found |
| 53 | `GET /customers` | — | 200 OK |

### Blockers

No blockers. The first HTTP run reported `expected response to have status code 400 but got 201`
for numeric `type` because Jackson treated `0` as an enum index. A Jackson deserialization
property then prevented startup because `FAIL_ON_NUMBERS_FOR_ENUMS` was unavailable there.
The property was removed and `FeedbackType` now parses only declared enum names. The
full suite passed with the original assertions.

## Feedback Enum and Spring Security — #761

### Part 1 — Feedback enum

`FeedbackType` is shared by the request DTO, model, response DTO, and feedback service.
Java code works with enum values. Jackson converts JSON text to an enum at the HTTP boundary.
`PRAISE`, `COMPLAIN`, and `SUGGESTION` each returned 201 in a baseline HTTP check.
`banana` returned 400 with a JSON parse error that identified the invalid value.
The feedback update unit test now checks that the service changes `COMPLAIN` to `PRAISE`.

### Part 2 — Spring Security defaults

Commit `0d7bfba` shows the starter dependency before the custom configuration. Spring
created the default `user` account and logged a generated password. In Edge, opening
`/feedback` redirected to the sign-in form at `/login`. After signing in, the browser
returned to `/feedback` and displayed `[]`. DevTools reported a `JSESSIONID` cookie.
Removing it sent the next feedback GET back to the sign-in form. An authenticated
browser POST without a CSRF token returned 403.

| Method and path | Postman authorization | Observed status |
| --- | --- | --- |
| `GET /feedback` | No Auth | 401 Unauthorized |
| `GET /feedback` | Basic Auth, generated `user` | 200 OK |
| `POST /feedback` | Basic Auth, generated `user`, no CSRF token | 401 Unauthorized |

The default chain checks CSRF before Basic authentication. A POST without a valid token
can be rejected before its Basic credentials are processed. The same POST with an authenticated
browser session also failed without the token, returning 403.

A cookie is a small value the server can send with `Set-Cookie`. The client stores it
and sends it back in `Cookie` on matching requests. In this test the session cookie
carried an ID. Spring stored the authenticated security context on the server in the
session associated with that ID. Later requests could use that session without asking
the user for a password again.

[Spring Boot security defaults](https://docs.spring.io/spring-boot/4.1/reference/web/spring-security.html) · [Spring Security form login](https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/form.html) · [MDN HTTP cookies](https://developer.mozilla.org/en-US/docs/Web/HTTP/Guides/Cookies) · [Spring Security filters](https://docs.spring.io/spring-security/reference/servlet/architecture.html)

### Part 3 — HTTP Basic and roles

Authentication checks who is making the request. An absent or invalid Basic credential
returns 401. Authorization checks what an authenticated caller may do. The `CUSTOMER`
role can read and create feedback. The `ADMIN` role can do both and can also delete it.
A valid customer account requesting the admin operation receives 403. Role-based access
control groups permissions by role so the same rules apply to every account in that role.

Basic Auth sends a Base64-encoded `username:password` in the `Authorization` header on
each request. Decoding the practice credentials recovered the original pair, demonstrating
that Base64 is encoding. TLS protects credentials in transit outside local exercises.
The final filter chain does not store authentication in an HTTP session. Basic Auth is
simple for a local API client, and session login means later browser requests can use a
cookie instead of resending the password. The server manages session expiry and logout,
while Basic Auth continues to work whenever the client sends valid credentials.

Both training users live in memory and the passwords are encoded with BCrypt. The app
binds to `127.0.0.1` for this exercise. CSRF checks are disabled for the local Basic API
so Postman can send write requests. Browsers can automatically resend Basic credentials,
so this setup is scoped to the localhost training exercise.

A JWT carries claims. A compact signed JWT commonly has three dot-separated parts. The
header declares token metadata, the payload carries claims, and the signature protects
integrity. A service can validate a signed token directly. A session cookie usually
carries an opaque ID that refers to state on the server.

OAuth 2.0 lets a client obtain limited access to a protected resource. The resource owner
can grant access, the client requests it, and the authorization server issues a token.
The resource server uses the token to decide whether to allow the protected request.

[Spring Security request authorization](https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html) · [Spring Security CSRF](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html) · [RFC 7617, HTTP Basic](https://www.rfc-editor.org/rfc/rfc7617.html) · [RFC 7519, JWT](https://www.rfc-editor.org/rfc/rfc7519.html) · [RFC 7515, compact signatures](https://www.rfc-editor.org/rfc/rfc7515.html#section-3.1) · [RFC 6749, OAuth 2.0](https://www.rfc-editor.org/rfc/rfc6749.html#section-1.1)

### Verification

Both Postman collections were executed through Newman. The final Maven build reported
`BUILD SUCCESS` with 27 tests and zero failures, errors, or skips.

| Request | Postman authorization | Observed status |
| --- | --- | --- |
| `GET /feedback` | No Auth | 401 Unauthorized |
| `GET /feedback` | Basic Auth, `admin` with wrong password | 401 Unauthorized |
| `POST /feedback` | No Auth | 401 Unauthorized |
| `DELETE /feedback/{id}` | No Auth | 401 Unauthorized |
| `GET /feedback` | Basic Auth, `admin` | 200 OK |
| `GET /feedback` | Basic Auth, `customer` | 200 OK |
| `POST /customers` to set up test data | Basic Auth, `admin` | 201 Created |
| `POST /feedback` | Basic Auth, `customer` | 201 Created |
| `POST /feedback` | Basic Auth, `admin` | 201 Created |
| `DELETE /feedback/{id}` | Basic Auth, `customer` | 403 Forbidden |
| `DELETE /feedback/{id}` | Basic Auth, `admin` | 202 Accepted |
| `GET /feedback/{id}` after deletion | Basic Auth, `admin` | 404 Not Found |
| `POST /feedback` with `type: banana` | Basic Auth, `admin` | 400 Bad Request |
| `GET /feedback` after earlier Basic requests | No Auth | 401 Unauthorized |

### Blockers

No blockers. The surprising part was that the dependency-only Postman POST returned
401 while the authenticated browser POST without a CSRF token returned 403. The first
Newman run reported `expected response to have status code 403 but got 401`.

## HTTP Basic, Roles and Customer Profiles — #799

### Basic authentication in Postman and Edge

The Postman collection ran through Newman. `GET /feedback` returned 401 with
No Auth, 401 with an incorrect Basic password, and 200 with the practice admin.
The generated practice header `Authorization: Basic YWRtaW46YWRtaW4xMjM=` decoded
to `admin:admin123`. Base64 is reversible. A person who can observe unencrypted
HTTP traffic can read the header and recover the credentials. HTTPS protects the
header in transit. [RFC 7617](https://www.rfc-editor.org/rfc/rfc7617.html)

In headless Edge, the server issued a Basic challenge, which a regular browser
uses to open its sign-in dialog. After supplying the practice credentials, Edge
returned 200 with the empty feedback list. Reloading returned 200 without another
challenge, and there was no `JSESSIONID` cookie. Visiting `/logout` and reopening `/feedback` still returned 200 without another challenge.
[Spring Security HTTP Basic](https://docs.spring.io/spring-security/reference/7.1/servlet/authentication/passwords/basic.html)

### Roles and profiles

Authentication establishes who is calling. Missing credentials or an invalid
password result in 401. Authorization checks whether the authenticated caller
has permission, and a disallowed role receives 403. RBAC attaches a permission
to a role, so both customer accounts use the same rule while each has its own
customer record. [Spring Security request authorization](https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html)

`PracticeUsers` keeps the four accounts in memory with BCrypt-encoded passwords.
The two customer entries link `customer1` to `C001` and `customer2` to `C002`.
The customer profile handler uses the username from Spring Security's
`Authentication` parameter to look up the linked record. Its method and path
have no caller-supplied ID. `ADMIN` and `MAINTAINER` receive 403 on the
customer-only profile route. An authenticated customer whose linked record
was removed receives 404 with a message.
[Spring Security authentication architecture](https://docs.spring.io/spring-security/reference/servlet/authentication/architecture.html)

The feedback route in this project is `/feedback`. Feedback updates are
admin-only because the exercise assigns read access to maintainers and create
access to customers.

### Verification

Maven `clean package` reported `BUILD SUCCESS` with 27 unit tests and zero
failures, errors, or skips. The final Postman collection passed 62 assertions
across 45 requests.

| Request | Postman authorization | Observed status |
| --- | --- | --- |
| GET `/feedback` | No Auth or incorrect Basic password | 401 |
| GET `/feedback` | Basic as `admin` or `maintainer` | 200 |
| GET `/feedback` | Basic as `customer1` | 403 |
| POST `/feedback` | Basic as `admin` or `customer1` | 201 |
| POST `/feedback` | Basic as `maintainer` | 403 |
| PUT or DELETE `/feedback/{id}` | Basic as `customer1` or `maintainer` | 403 |
| DELETE `/feedback/{id}` | Basic as `admin` | 202 |
| GET `/feedback/{id}` after deletion | Basic as `admin` | 404 |
| List and read customers, update one | Basic as `admin` | 200 |
| Create a customer | Basic as `admin` | 201 |
| Delete a customer | Basic as `admin` | 202 |
| All five customer CRUD operations | Basic as `customer1` or `maintainer` | 403 |
| GET `/customers/profile` | No Auth or incorrect Basic password | 401 |
| GET `/customers/profile` | Basic as `customer1` | 200, C001 |
| GET `/customers/profile` | Basic as `customer2` | 200, C002 |
| GET `/customers/profile` | Basic as `admin` or `maintainer` | 403 |
| GET `/customers/profile` after deleting C002 | Basic as `customer2` | 404 |

The isolation check sent `C002` in a query parameter and a header while logged
in as `customer1`. The response still contained only C001. Direct requests to
the other customer's admin route returned 403.

### Blockers

No blockers. One tricky detail was keeping the account's customer ID in the
same store as its authentication record while returning a fresh copy of the
user details to Spring Security, which erases credentials after authentication.

## Swagger UI at /docs — #800

### Setup and public routes

The project uses `org.springdoc:springdoc-openapi-starter-webmvc-ui:3.1.1` with
Spring Boot 4.1.2 and Spring MVC. With only the dependency added, going to the
default `/swagger-ui.html` in Edge triggered a Basic Auth challenge. Cancelling
it returned 401 because that route fell through to the authentication rule.

`springdoc.swagger-ui.path=/docs` sets the public entry point. Spring Security allows
these documentation paths before it checks the role rules and the catch-all rule.

| Public path | Purpose |
| --- | --- |
| `/docs` | Swagger UI entry point, which redirects to the UI assets |
| `/swagger-ui/**` | HTML, JavaScript, CSS, and other resources used by the UI |
| `/v3/api-docs` | Generated OpenAPI JSON |
| `/v3/api-docs/swagger-config` | Configuration that points Swagger UI to the spec |

`permitAll()` allows the matched request without authenticating. `authenticated()`
requires a recognized identity. Spring applies the first matching rule, so the
documentation paths must appear before the catch-all. Making docs public on a
production system exposes endpoint names, request shapes, and authentication
requirements, even though the API itself still checks access.
[Spring Security request authorization](https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html)

### OpenAPI and Swagger UI

OpenAPI is a machine-readable description of endpoints, methods, inputs, response
codes, and security. Swagger UI reads the document and renders an interactive
web page that can send requests to the API. This project's OpenAPI export
declares an HTTP Basic scheme, which enables the Authorize button.
[Springdoc setup](https://springdoc.org/getting-started.html) · [Swagger authentication](https://swagger.io/docs/specification/v3_0/authentication/) · [OpenAPI 3.1 specification](https://spec.openapis.org/oas/v3.1.0.html)

Edge opened `/v3/api-docs` without credentials. [`openapi.json`](openapi.json)
is the response downloaded from the running app. In that file,
`paths./customers/profile.get.responses` documents 200 for the profile,
401 for missing or invalid credentials, 403 when the caller lacks the
`CUSTOMER` role, and 404 when the linked customer record no longer exists.
The spec uses `/` as its server URL so it works on the host serving Swagger UI.

### Browser and build verification

`mvn clean package` reported `BUILD SUCCESS` with 27 tests and zero failures,
errors, or skips. All 20 unauthenticated checks on non-docs routes returned 401.
Both documentation endpoints and the required browser assets loaded without login.

| Swagger UI action | Authorization | Observed result | Evidence |
| --- | --- | --- | --- |
| Open `/docs` in Edge | None | 200 after redirect | [Public UI](screenshots/800/01-docs-public.png) |
| Try it out — `GET /feedback` | None | 401 Unauthorized | [401 response](screenshots/800/02-no-auth-401.png) |
| Try it out — `GET /feedback` | Basic Auth as `customer1` | 403 Forbidden | [403 response](screenshots/800/03-customer-role-403.png) |
| Try it out — `GET /feedback` | Basic Auth as `admin` | 200 OK | [200 response](screenshots/800/04-admin-success-200.png) |

### Blockers

No blockers remain. The browser verification initially reported `Timed out: Try it out button`.
The operation expands from its button inside the summary, so using that button
allowed all three requests to run from Swagger UI.

## Swagger, Postman and Oracle with JPA — #832

### Part 1 — Existing API baseline

The #800 springdoc configuration served Swagger UI at /docs and JSON at
/v3/api-docs without authentication. The Postman OpenAPI converter imported
the live document as an 18-operation collection. Newman executed one success
case for every operation and three authentication checks, for 21 requests and
25 passing assertions. No requests or assertions failed.

[Baseline Newman report screenshot](screenshots/832/01-postman-baseline.png) ·
[Postman OpenAPI import documentation](https://learning.postman.com/docs/design-apis/specifications/import-a-specification)

### Part 2 — Oracle persistence

`docker compose up -d db` used the repository's Oracle Database Free image and
the named data volume. The application connects on port 1521 to `FREEPDB1` using
the local `desk` account by default. It reads `EMPLOYEES_DB_USERNAME` and
`EMPLOYEES_DB_PASSWORD` if a separate schema is selected for testing.

A race condition occurs when the result depends on the order in which concurrent
requests update shared state. For example, two requests can interleave updates to
a list and leave different results than either sequential order. `synchronized`
uses a Java monitor to restrict that code to one thread at a time. It can make
other request threads wait and does not coordinate separate application instances.
Oracle handles database transactions and enforces the feedback-to-customer foreign
key across connections. [Oracle Java synchronization tutorial](https://docs.oracle.com/javase/tutorial/essential/concurrency/sync.html)

Jakarta Persistence (JPA) specifies how entities and relationships are mapped.
Hibernate implements those mappings and issues SQL. Spring Data JPA implements
the standard `JpaRepository` operations used by our services. Customer, employee,
and feedback rows have generated string UUIDs. Feedback has a customer foreign
key and stores the enum name in `feedback_type`.
[Hibernate ORM documentation](https://hibernate.org/orm/documentation/) · [Spring Data JPA](https://docs.spring.io/spring-data/jpa/reference/)

The practice account keys `C001` and `C002` stay internal. The profile endpoint
resolves its authenticated account's key to a stored customer and returns that
record's actual UUID. Startup inserts the two practice rows only when their key
is missing. The employee POST body now needs a name, and Hibernate generates
the employee ID when the row is saved, as it does for customers and feedback.

DDL changes database structure, such as `CREATE TABLE`, `ALTER TABLE`, and
`DROP TABLE`. DML works with rows, such as `INSERT`, `UPDATE`, `DELETE`, and
`SELECT` in Oracle's classification. With `ddl-auto=create`, a disposable
customer was present before restart and returned 404 afterward because Hibernate
rebuilt the tables. With the final `update` setting, a different customer and its
feedback retained their IDs, relationship, and `PRAISE` type across a restart.
The table-reset test used an isolated Oracle schema.
[Spring Boot database initialization](https://docs.spring.io/spring-boot/how-to/data-initialization.html)

### Final verification

- Maven packaged the app with 28 passing JPA tests against an isolated H2 database.
- Oracle health was verified with Docker Compose, and restart behavior was tested
  against Oracle separately. The app also started with the default `desk` schema, which contained both practice rows.
- A fresh export from the Oracle-backed app was imported into a new Postman
  collection. Newman passed 21 requests and 28 assertions, including security cases and UUID checks.
- Swagger UI executed all 18 API operations. A direct authenticated Edge request
  to `/customers` returned 200 and displayed the JSON response.
- `openapi.json` is the live export for the Oracle-backed API.
  [Swagger profile response screenshot](screenshots/832/02-oracle-swagger-profile.png)

### Resolved blockers

The first JPA test build reported `NoSuchMethodError` for
`ExtensionContext$Store.computeIfAbsent`. The old JUnit 5 version override
predated the Spring test extension used by this project. The build now uses
Spring Boot's managed JUnit version.

## #930 Google sign-in and Gmail alerts

```mermaid
sequenceDiagram
    actor User
    participant App as EmployeesApi
    participant Google as Google OAuth
    participant Gmail as Gmail API
    participant Slack as Slack webhook
    User->>App: Open /me
    App->>Google: Redirect for sign-in and consent
    Google-->>App: Return a one-time authorization code
    App->>Google: Exchange the code on the server
    Google-->>App: Return ID and access tokens
    App-->>User: Show the Google profile
    User->>App: Open /gmail/urgent
    App->>Gmail: Read INBOX using the access token
    App->>Slack: Post one alert per match
```

The Google account holder is the resource owner. EmployeesApi is the client.
Google's OAuth service is the authorization server and the Gmail API is the resource server.
The authorization code is short-lived. The client secret stays on the server during
the exchange so the app can identify itself without handling the user's Google password.
The ID token identifies the signed-in person, the access token authorizes Gmail calls,
and a refresh token can obtain a new access token. This app leaves token handling to Spring Security.

Google sign-in authenticates the user. Consent authorizes access to Gmail.
`openid`, `profile`, and `email` are the identity scopes. Gmail's `gmail.readonly`
is a restricted scope because it can read mailbox contents. It is the least-privilege
Gmail scope for this workflow because it allows reading the snippet without granting
any mail-writing capability. The Gmail response is limited to the snippet and message
headers. The Slack alert contains the sender and subject.

[Spring Security OAuth login](https://docs.spring.io/spring-security/reference/servlet/oauth2/login/core.html) ·
[Google authorization code flow](https://developers.google.com/identity/protocols/oauth2/web-server) ·
[Gmail scopes](https://developers.google.com/workspace/gmail/api/auth/scopes) ·
[Slack incoming webhooks](https://docs.slack.dev/messaging/sending-messages-using-incoming-webhooks/)

### Local setup

1. Enable Gmail API in your Google Cloud project. Configure an External consent screen
   in Testing mode and add your own Google account as a test user.
2. Create a Web application OAuth client with this authorized redirect URI.
   `http://localhost:8080/login/oauth2/code/google`
3. Set `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` and `SLACK_WEBHOOK_URL`
   in your local environment or the ignored `.env` file in EmployeesApi. Use a
   Slack Incoming Webhook for a private test channel. The webhook can be left unset
   when checking sign-in alone.
4. From EmployeesApi, run `mvn "-Dspring-boot.run.profiles=google" spring-boot:run`.
   Open `http://localhost:8080/me` in a private window. For a sign-in-only first pass,
   start with `openid,profile,email`, then restore the Gmail scope in
   `application-google.properties` and sign in again for Gmail consent.
5. Send a few sample emails to your test account and open
   `http://localhost:8080/gmail/urgent` to check the result and the Slack channel.
   Start without the `google` profile for the original API on port 8081.

### Regex

`(?i)\b(urgent|asap|immediately|action required|deadline today)\b`

The case-insensitive flag recognizes capitals and the word boundaries avoid matching
`urgently`. The app checks the subject and snippet together and returns the first
match in its original case.

| Text | Urgent |
|---|---|
| Please reply ASAP | Yes |
| URGENT: invoice | Yes |
| This is not urgently needed | No |
| Lunch on Thursday? | No |

### Live verification blockers

The development environment had no Google OAuth client or Slack webhook configured.
Google sign-in, Gmail consent, the Slack alert and the denied non-test-user screenshots
are pending live verification with the project owner's test account and private channel.

### Local verification

- `mvn -B clean verify` passed 30 tests. A local HTTP fixture checked Gmail inbox
  requests and the exact alert text for two urgent messages among three emails.
- With a local OpenID Connect fixture and H2, the application completed the callback,
  returned the profile from `/me`, requested Gmail read-only scope, and preserved
  the existing HTTP Basic behavior.
- The Oracle smoke attempt hit `ORA-01017: invalid credential or not authorized;
  logon denied` with the currently configured EmployeesApi database credentials.
