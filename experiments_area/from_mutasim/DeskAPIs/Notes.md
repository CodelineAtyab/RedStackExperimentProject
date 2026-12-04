# DeskAPIs — Project Notes

**Team:** Red Stack | **Project:** Customer & Feedback REST API | **Language:** Java 17  
**Tools:** Spring Boot, Spring Security, Maven, JUnit 5, IntelliJ IDEA and Postman  
**Location:** `experiments_area/from_mutasim/DeskAPIs/`  
**Current task:** #799 — HTTP Basic Auth, RBAC and Customer Profile

## 1. Project overview

DeskAPIs manages customers and their feedback through REST endpoints. Administrators manage customer records and feedback, maintainers read feedback, and customers submit feedback and view their own profiles.

Data is stored in memory using `ArrayList`. Login accounts are also stored in memory, with BCrypt-hashed passwords. There is no database, JWT, OAuth or custom login page. Data resets when the application restarts.

## 2. Development stages

| Stage | Issue | Work completed / introduced | Pull request / status |
| --- | --- | --- | --- |
| 1 | [#682](https://github.com/CodelineAtyab/RedStackExperimentProject/issues/682) | Request and response DTOs, object chaining | [#796](https://github.com/CodelineAtyab/RedStackExperimentProject/pull/796) — merged |
| 2 | [#708](https://github.com/CodelineAtyab/RedStackExperimentProject/issues/708) | Service layer and JUnit 5 tests | [#826](https://github.com/CodelineAtyab/RedStackExperimentProject/pull/826) — merged |
| 3 | [#709](https://github.com/CodelineAtyab/RedStackExperimentProject/issues/709) | ResponseEntity, CRUD, validation and HTTP status codes | [#836](https://github.com/CodelineAtyab/RedStackExperimentProject/pull/836) — merged |
| 4 | [#710](https://github.com/CodelineAtyab/RedStackExperimentProject/issues/710) | Customer ID moved from feedback POST body to request header | [#850](https://github.com/CodelineAtyab/RedStackExperimentProject/pull/850) — open at last check |
| 5 | [#761](https://github.com/CodelineAtyab/RedStackExperimentProject/issues/761) | Feedback enum validation, initial Spring Security and Basic Auth | [#851](https://github.com/CodelineAtyab/RedStackExperimentProject/pull/851) — open at last check |
| 6 | [#799](https://github.com/CodelineAtyab/RedStackExperimentProject/issues/799) | Four accounts, three roles and customer-only profile | Local work — final verification pending |

These stages build on the same Maven project. The instructions below describe the intended final #799 configuration, not the older request formats or role rules.

## 3. Project structure

```text
DeskAPIs/
├── pom.xml
├── Notes.md
└── src/
    ├── main/
    │   ├── java/com/RedStack/DeskAPIs/
    │   │   ├── DeskApIsApplication.java
    │   │   ├── config/
    │   │   │   └── SecurityConfig.java
    │   │   ├── security/
    │   │   │   └── ApiUserStore.java
    │   │   ├── controller/
    │   │   │   ├── CustomerController.java
    │   │   │   ├── FeedbackController.java
    │   │   │   └── CustomerProfileController.java
    │   │   ├── dto/
    │   │   │   ├── CustomerRequest.java
    │   │   │   ├── CustomerResponse.java
    │   │   │   ├── FeedbackRequest.java
    │   │   │   └── FeedbackResponse.java
    │   │   ├── enums/FeedbackType.java
    │   │   ├── model/
    │   │   │   ├── Customer.java
    │   │   │   └── Feedback.java
    │   │   └── service/
    │   │       ├── CustomerService.java
    │   │       └── FeedbackService.java
    │   └── resources/
    └── test/java/com/RedStack/DeskAPIs/service/
        ├── CustomerServiceTest.java
        └── FeedbackServiceTest.java
```

| Layer | Purpose |
| --- | --- |
| Controller | Receives HTTP requests and returns responses |
| Service | Handles business logic and in-memory data |
| Model | Represents customers and feedback |
| DTO | Defines the data accepted and returned by the API |
| Enum | Restricts feedback to valid types |
| Security | Authenticates users, checks roles and links accounts to customer IDs |

Request flow: **Client → Security → Controller → Service → Response DTO → Client**.

### Changes for #799

| File | Change |
| --- | --- |
| `security/ApiUserStore.java` | New: four accounts and username-to-customer-ID mapping |
| `controller/CustomerProfileController.java` | New: reads the logged-in customer's profile |
| `config/SecurityConfig.java` | Updated: permissions for ADMIN, CUSTOMER and MAINTAINER |
| `service/CustomerService.java` | Updated: loads C001 and C002 at startup using `@PostConstruct` |
| `Notes.md` | Updated: combined project documentation |

No new Maven dependency or database is needed for #799. Existing CRUD, DTOs and tests are preserved.

## 4. Run the application

Requirements: JDK 17, Maven, IntelliJ IDEA and Postman.

Open the existing project in IntelliJ, or run the following in PowerShell:

```powershell
cd C:\Users\User\Desktop\CodeLineWork\experiments_area\from_mutasim\DeskAPIs
java -version
mvn -version
mvn clean test
mvn spring-boot:run
```

The server should start on port 8080. Keep this terminal running while testing. To stop it, press `Ctrl+C`.

- Base URL: `http://localhost:8080`
- First test: `GET http://localhost:8080/feedbacks` with ADMIN credentials.
- The root URL `/` is not an API endpoint and is denied by the security configuration.
- Restarting clears feedback and other created records; the two practice customers are loaded again.

## 5. Authentication accounts

These are the team-provided **local practice credentials only**.

| Username | Password | Role | Linked customer ID |
| --- | --- | --- | --- |
| admin | admin123 | ADMIN | None |
| maintainer | maintainer123 | MAINTAINER | None |
| customer1 | customer123 | CUSTOMER | C001 |
| customer2 | customer456 | CUSTOMER | C002 |

At startup, `C001` (Customer One) and `C002` (Customer Two) are created. New customer records still receive IDs such as `c1`, `c2`. Creating a customer record does not create a login account.

## 6. API endpoints and role permissions

Statuses below assume correct credentials, valid input and existing IDs. Missing or wrong credentials return **401**; a disallowed role returns **403**.

| Method | Endpoint | ADMIN | MAINTAINER | CUSTOMER |
| --- | --- | ---: | ---: | ---: |
| POST | `/customers` | 201 | 403 | 403 |
| GET | `/customers` | 200 | 403 | 403 |
| GET | `/customers/{id}` | 200 | 403 | 403 |
| PATCH | `/customers/{id}` | 200 | 403 | 403 |
| DELETE | `/customers/{id}` | 202 | 403 | 403 |
| DELETE | `/customers` | 202 | 403 | 403 |
| GET | `/customers/profile` | 403 | 403 | 200 |
| POST | `/feedbacks` | 201 | 403 | 201 |
| GET | `/feedbacks` | 200 | 200 | 403 |
| GET | `/feedbacks/{id}` | 200 | 200 | 403 |
| PATCH | `/feedbacks/{id}` | 200 | 403 | 403 |
| DELETE | `/feedbacks/{id}` | 202 | 403 | 403 |
| DELETE | `/feedbacks` | 202 | 403 | 403 |

For existing endpoints not explicitly listed in #799, individual feedback reads follow the read-list permissions, while updates and bulk deletion remain ADMIN-only. Updates use PATCH, not PUT.

## 7. Test with Postman

### Setup

1. Start the Spring Boot application.
2. Create a request in Postman. Select the HTTP method and enter the URL.
3. Open **Authorization → Basic Auth**, then enter the account username and password from section 5.
4. For POST/PATCH requests, select **Body → raw → JSON**. For feedback POST, also set `X-Customer-Id` in Headers.
5. Click **Send**, check the status code and response body. Use **No Auth** for unauthenticated tests and remove any manually added Authorization header or inherited credentials.

### A. Test authentication first

Use `GET http://localhost:8080/feedbacks`.

| Authorization | Expected | Actual |
| --- | --- | --- |
| No Auth | 401 | Pending |
| admin / wrong password | 401 | Pending |
| admin / admin123 | 200 | Pending |
| maintainer / maintainer123 | 200 | Pending |
| customer1 / customer123 | 403 | Pending |

### B. Customer CRUD — ADMIN

Use ADMIN credentials for each request. Run in order on a fresh application. Replace `c1` with the actual ID returned by POST.

| Method | Endpoint | JSON body | Expected |
| --- | --- | --- | ---: |
| GET | `/customers` | None | 200 |
| POST | `/customers` | `{"name":"Mutasim"}` | 201 |
| GET | `/customers/c1` | None | 200 |
| PATCH | `/customers/c1` | `{"name":"Mutasim Updated"}` | 200 |
| DELETE | `/customers/c1` | None | 202 |
| GET | `/customers/c1` | None | 404 |
| POST | `/customers` | `{"name":""}` | 400 |

Repeat the create, list, read-one, update and delete requests with both CUSTOMER and MAINTAINER accounts. Each must return 403, using valid bodies where applicable. Keep C001 and C002 for profile testing.

### C. Customer profile — CUSTOMER

Request: `GET http://localhost:8080/customers/profile`

Do not supply a customer ID, header, query parameter or body.

| Account | Expected | Actual |
| --- | --- | --- |
| customer1 | 200, C001 | Pending |
| customer2 | 200, C002 | Pending |
| admin | 403 | Pending |
| maintainer | 403 | Pending |
| No Auth | 401 | Pending |

Expected example for customer1:

```json
{
  "id": "C001",
  "name": "Customer One",
  "message": "Your customer profile",
  "messageType": "Success"
}
```

Isolation test: as customer1, send `GET /customers/C002` (403). Also try `GET /customers/profile?id=C002` or add `X-Customer-Id: C002` to the profile request: the response must still contain C001 because the endpoint does not use those values. Repeat in reverse for customer2.

### D. Feedback CRUD and validation

Create feedback with `POST http://localhost:8080/feedbacks` using CUSTOMER1 or ADMIN credentials. Under **Headers**, add `X-Customer-Id: C001`. Under **Body → raw → JSON**, enter:

```json
{
  "comment": "Excellent customer service",
  "type": "PRAISE"
}
```

Expected: **201 Created**. Save the returned feedback ID (`f1` on a fresh application). Repeat using ADMIN and customer2 (use C002 for customer2).

Valid types: `PRAISE`, `COMPLAIN`, `SUGGESTION`.

| Test | Account | Expected |
| --- | --- | ---: |
| GET `/feedbacks` and `/feedbacks/f1` | ADMIN, MAINTAINER | 200 |
| GET `/feedbacks` and `/feedbacks/f1` | CUSTOMER | 403 |
| POST `/feedbacks` with valid header and body | MAINTAINER | 403 |
| POST without `X-Customer-Id` | ADMIN | 400 |
| POST with blank or unknown customer ID | ADMIN | 400 |
| POST with missing/blank comment or missing type | ADMIN | 400 |
| POST with `type: "ANGRY"` or `"banana"` | ADMIN | 400 |
| PATCH `/feedbacks/f1` with valid body | ADMIN | 200 |
| PATCH `/feedbacks/f1` with valid body | CUSTOMER, MAINTAINER | 403 |
| DELETE `/feedbacks/f1` | CUSTOMER, MAINTAINER | 403 |
| DELETE `/feedbacks/f1` | ADMIN | 202 |
| GET `/feedbacks/f1` after deletion | ADMIN | 404 |

PATCH example (ADMIN):

```json
{
  "comment": "Please improve the response time",
  "type": "SUGGESTION"
}
```

PATCH keeps the existing customer ID unless a valid `customerId` is explicitly supplied in the update body. POST uses the header, not a customer ID in the JSON body. To check #710, send an extra conflicting `customerId` or `belongsToId` in POST JSON and verify it never overrides the header; record whether the extra field is ignored or rejected.

Test bulk deletion last: `DELETE /feedbacks` and `DELETE /customers` should return 202 for ADMIN and 403 for the other roles. Delete feedback before customers because there is no cascade deletion. Restart afterward to restore C001 and C002.

### E. Save actual test evidence

The tables above are expected results, not confirmation of successful testing. Save screenshots or record actual responses with the method, endpoint, Authorization setting and status visible. Include at least one 200/201, one 401 and one 403, both customer profiles and the role/CRUD checks.

## 8. Browser and Basic Auth experiment (#799)

Open a private browser window and visit `http://localhost:8080/feedbacks`. Enter ADMIN credentials in the native sign-in popup. After logging in, refresh the page and observe whether the browser sends the remembered credentials. HTTP Basic has no standard browser logout; close all private windows and start a new private session to test another account.

In Postman, send GET `/feedbacks` with ADMIN credentials. Open **Headers**, show generated headers, and copy the actual `Authorization: Basic ...` value. Example for the practice admin account:

```http
Authorization: Basic YWRtaW46YWRtaW4xMjM=
```

Decode the part after `Basic` in PowerShell:

```powershell
[System.Text.Encoding]::UTF8.GetString([Convert]::FromBase64String("YWRtaW46YWRtaW4xMjM="))
```

Expected decoded value: `admin:admin123`. Base64 is not encryption. Someone intercepting plain HTTP can decode the credentials. HTTPS protects them in transit; BCrypt protects stored passwords with a one-way hash.

| Observation | Actual result |
| --- | --- |
| Header copied from Postman and decoded | Pending |
| Browser sign-in popup and JSON response | Pending |
| Refresh and logout attempt | Pending |
| Browser error | 403 Forbidden / Whitelabel Error Page reported; endpoint and successful retest not yet confirmed |

Earlier #761 default-security experiment (before custom configuration): Spring Boot normally creates user `user` with a generated console password. Browser form login may use `JSESSIONID`; deleting the cookie or logging out removes session access. Postman without valid credentials should get 401 when requesting an API response; POST without a CSRF token may get 403. Actual default-login, cookie, logout and status observations still need to be recorded from that stage; they are not the final #799 behavior.

## 9. Run JUnit tests

From the project directory:

```powershell
mvn clean test
```

| Test class | Coverage from #708 | Tests |
| --- | --- | ---: |
| `CustomerServiceTest` | Create, read, existence and unknown ID | 8 |
| `FeedbackServiceTest` | Create, read, unknown customer/feedback and enum assertion | 7 |

A local application-context test may add one more test. At the #708 stage, 16 tests passed locally (15 service tests and one context test). The latest #799 build and test results must be confirmed separately. Existing unit tests do not prove HTTP authorization; use Postman for that.

`@BeforeEach` creates fresh service objects. Test names follow `methodName_situation_expectedResult`. Assertions include `assertEquals`, `assertNotNull`, `assertNull`, `assertTrue`, `assertFalse` and `assertSame`. `@PostConstruct` seeds practice customers in the running Spring application, not when a plain service object is created in a unit test.

## 10. Concepts learned

| Concept | Short explanation |
| --- | --- |
| DTO | Separates API input/output from internal models. |
| Object chaining | A setter returns `this`, allowing calls such as `.setMessage(...).setMessageType(...)`. |
| Dependency injection | Spring provides services to controllers through constructors. |
| ResponseEntity | Returns a response body together with an HTTP status. |
| Enum | Restricts feedback to known values; invalid JSON or enum values produce 400. |
| Request header | Extra information sent with a request; `X-Customer-Id` identifies the customer for feedback creation. |
| Authentication | Checks who is calling by verifying credentials. |
| Authorization | Checks what the authenticated user may do. |
| RBAC | Assigns permissions to roles rather than individual accounts, making access rules easier to manage. |
| HTTP Basic | Sends a Base64-encoded username and password with each request. |
| BCrypt | Hashes passwords for storage; it is not reversible encryption. |
| Cookie / session | A cookie may carry a session ID; the server holds session state. The final API is stateless. |
| CSRF | Tricks a browser into making an unwanted authenticated request. Disabled for this local exercise; Basic credentials can still pose a browser CSRF risk. |
| JWT / OAuth | JWT is a token format; OAuth is a delegated authorization framework. Neither is implemented. |

### HTTP status codes

| Code | Meaning in DeskAPIs |
| --- | --- |
| 200 OK | Read or update succeeded |
| 201 Created | New customer or feedback created |
| 202 Accepted | Deletion accepted (team convention) |
| 400 Bad Request | Invalid or missing input |
| 401 Unauthorized | Missing or incorrect authentication credentials |
| 403 Forbidden | Correctly authenticated but not permitted |
| 404 Not Found | Requested resource does not exist |

400 concerns invalid input, while 404 concerns a missing requested resource. For DELETE, 200 can return a success message, 204 has no response body, and 202 means accepted but not necessarily completed. This project keeps 202 to follow the exercise, although 200 is more descriptive for its synchronous deletion.

### Customer profile security

`Authentication.getName()` identifies the logged-in username. `ApiUserStore` finds its stored customer ID, and `CustomerService` retrieves that record. The profile endpoint never uses a caller-supplied ID. Users without the CUSTOMER role or a customer link receive 403; if the linked record was deleted, the profile returns 404. The specific profile rule is placed before the general ADMIN-only customer rule.

**Known scope limitation:** feedback POST still trusts `X-Customer-Id` from #710. Profile ownership is enforced, but feedback submission ownership is not yet enforced. In production, the customer ID should be derived from or validated against the authenticated account, and real credentials, HTTPS and a reviewed CSRF policy are needed.

## 11. Current status and blockers

| Item | Result |
| --- | --- |
| #682, #708, #709 | Previously completed and locally tested |
| #710 and #761 | Code submitted; complete runtime verification not confirmed here |
| #799 local implementation | Based on the proposed four Java file changes; remote branch not available at last check |
| Latest `mvn clean test` / startup | Pending final verification |
| #799 Postman role and ownership tests | Pending actual results |
| #799 browser login/logout | 403 reported; retest pending |

The reported browser error was `There was an unexpected error (type=Forbidden, status=403)`. Possible causes are using the unlisted root URL or browser-cached credentials with a disallowed role. Retest `/feedbacks` in a new private session as ADMIN before changing code.

A design challenge in #799 was linking authentication accounts to C001/C002 while preserving the existing customer CRUD and standalone tests. The solution uses a server-side mapping and Spring startup initialization.

Before submission, record the actual test results and personal learning reflection. If no blockers remain, write `No blockers` and describe one thing that was harder than expected; otherwise include the exact unresolved error.

