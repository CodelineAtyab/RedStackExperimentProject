# CustomerFeedbackCRUD – NOTES

## Postman Testing

### EmployeeController

| Request | Result |
|---|---|
| GET employees | 200 OK |
| POST employee | 201 Created |
| GET by ID | 200 OK |
| PUT employee | 200 OK |
| DELETE employee | 202 Accepted |
| DELETE all | 202 Accepted |
| Empty name | 400 Bad Request |
| Unknown ID | 404 Not Found |

### CustomerController

| Request | Result |
|---|---|
| GET customers | 200 OK |
| POST customer | 201 Created |
| GET by ID | 200 OK |
| PUT customer | 200 OK |
| DELETE customer | 202 Accepted |
| GET customer feedback | 200 OK |
| Empty name | 400 Bad Request |
| Unknown ID | 404 Not Found |

---

## Task #761 – Enum and Spring Security

### Implementation

- Created FeedbackType enum: PRAISE, COMPLAIN and SUGGESTION.
- Updated the model and DTOs.
- Removed the duplicate enum.
- Added Spring Security and Basic Auth.
- Created ADMIN and CUSTOMER roles.
- Used BCrypt to encode passwords.
- Restricted feedback deletion to ADMIN.

### What I Learned

- Authentication: Checks who the user is.
- Authorization: Checks user permissions.
- Cookie: Stores data in the browser.
- Session: Stores user information on the server.
- JSESSIONID: Identifies the user's session.
- Basic Auth: Sends credentials using Base64 encoding, not encryption.
- RBAC: Controls access based on roles.
- JWT: A token format that carries information.
- OAuth: Allows limited access to protected resources.

### Testing Results

| Test | Result |
|---|---|
| Valid enum | 201 Created |
| Invalid enum | 400 Bad Request |
| Browser login | Successful |
| JSESSIONID | Found |
| ADMIN GET | 200 OK |
| CUSTOMER POST | Successful |
| CUSTOMER DELETE | 403 Forbidden |
| ADMIN DELETE | 202 Accepted |
| Wrong password | 401 Unauthorized |
| No authentication | 401 Unauthorized |
| Maven tests | BUILD SUCCESS |

### Challenges

- Fixed 405 by adding the feedback ID to the URL.
- Fixed 401 by correcting credentials.
- Removed the duplicate enum.

### References

- https://docs.spring.io/spring-security/reference/
- https://developer.mozilla.org/en-US/docs/Web/HTTP/Guides/Authentication
- https://jwt.io/introduction
- https://oauth.net/2/

### Pending Checks

- ADMIN POST and CUSTOMER GET.
- CUSTOMER POST exact status.
- Invalid enum error message.
- Cookie removal, default authentication and Base64 decoding tests.
- Enum changes were not committed separately.

---

## Task #799 – HTTP Basic Auth and RBAC

### Implementation

- Configured four in-memory users: admin, maintainer, customer1 and customer2.
- Configured three roles: ADMIN, MAINTAINER and CUSTOMER.
- Used HTTP Basic Authentication.
- Used BCrypt to encode passwords.
- Enabled method security using `@EnableMethodSecurity`.
- Restricted endpoint access using `@PreAuthorize`.
- Restricted customer CRUD operations to ADMIN.
- Added a customer-only profile endpoint.
- Connected CustomerUserStore to the controllers.
- Initialized customer records C001 and C002.
- Added customer feedback ownership checks.

### Postman Testing Results

| User | Request | Actual Result |
|---|---|---|
| customer1 | GET /customers/profile | 200 OK |
| customer2 | GET /customers/profile | 200 OK |
| admin | GET /customers | 200 OK |
| customer1 | GET /customers | 403 Forbidden |
| maintainer | GET /customers | 403 Forbidden |
| maintainer | GET /feedbacks | 200 OK |
| customer1 | GET /feedbacks | 403 Forbidden |
| customer1 | POST /feedbacks (C001) | 201 Created |
| maintainer | POST /feedbacks | 403 Forbidden |
| customer1 | POST /feedbacks (C002) | 403 Forbidden |
| No authentication | GET /feedbacks | 401 Unauthorized |
| customer1 | DELETE /feedbacks/{id} | 403 Forbidden |
| maintainer | DELETE /feedbacks/{id} | 403 Forbidden |
| admin | DELETE /feedbacks/{id} | 202 Accepted |
| customer1 | GET /customers/C001/feedback | 200 OK |
| customer1 | GET /customers/C002/feedback | 403 Forbidden |
| Wrong password | GET /customers/profile | 401 Unauthorized |
| customer1 | POST /customers | 403 Forbidden |
| maintainer | POST /customers | 403 Forbidden |
| customer1 | GET /customers/C001 | 403 Forbidden |
| maintainer | GET /customers/C001 | 403 Forbidden |
| customer1 | PUT /customers/C001 | 403 Forbidden |
| maintainer | PUT /customers/C001 | 403 Forbidden |
| customer1 | DELETE /customers/C001 | 403 Forbidden |
| maintainer | DELETE /customers/C001 | 403 Forbidden |

Additional check: ADMIN successfully retrieved feedback using GET /feedbacks before deleting a feedback record.

### Customer Profile Testing

- Customer1 profile request returned 200 OK.
- Customer2 profile request returned 200 OK.
- CustomerUserStore maps customer1 to C001 and customer2 to C002.

### HTTP Basic Authentication

Basic Authentication sends the username and password using Base64 encoding.

I successfully encoded and decoded sample credentials using PowerShell.

Base64 is not encryption. HTTPS is necessary to protect credentials in real applications.

### Browser Authentication

Completed the Basic Authentication browser test using the customer profile endpoint.

Browser logout behavior was not tested.

### What I Learned

- Authentication checks who the user is.
- Authorization checks what the user is allowed to do.
- RBAC controls access based on user roles.
- `@EnableMethodSecurity` enables method-level security.
- `@PreAuthorize` restricts access to methods based on permissions.
- CustomerUserStore connects authenticated usernames to customer IDs.
- Customer ownership checks prevent customers from accessing other customers' feedback.
- 401 Unauthorized means authentication is missing or invalid.
- 403 Forbidden means the user does not have permission.

### Challenges and Solutions

- Fixed missing customer records by initializing C001 and C002 in CustomerService.
- Fixed duplicated method declarations in CustomerController.
- Fixed incorrect authentication credentials.
- Fixed 405 Method Not Allowed by adding the feedback ID to the DELETE URL.
- Repeated customer and maintainer DELETE tests using the correct feedback ID.

### Remaining Verification

- ADMIN POST /feedbacks.
- ADMIN and MAINTAINER access to /customers/profile.
- ADMIN customer create, update and delete operations after the security changes.
- Confirm the exact profile response contents.
- Browser logout behavior.

### Reading Resources

- https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/basic.html
- https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html
- https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html

### Conclusion

I extended the existing Spring Security configuration to support three roles, four users and a customer-only profile endpoint.

I completed 25 Postman security tests, browser authentication testing and a Base64 encoding and decoding demonstration.

The actual testing results are documented in this file. Remaining verification is listed separately to avoid reporting untested results.

---

## Task #800 - Swagger UI and OpenAPI

### Implementation

- Added Springdoc OpenAPI dependency.
- Created OpenApiConfig.java.
- Configured public Swagger UI at /docs.
- Preserved Basic Authentication and RBAC.
- Downloaded openapi.json.

### Testing Results

| Test | Result |
|---|---|
| Maven tests | BUILD SUCCESS |
| Public /docs | 200 OK |
| Public /v3/api-docs | 200 OK |
| GET /customers without authentication | 401 Unauthorized |
| GET /customers with ADMIN | 200 OK |
| OpenAPI version | 3.1.0 |

### What I Learned

- Swagger UI allows interactive API testing.
- OpenAPI describes API endpoints and security.
- API documentation can be public while API endpoints remain protected.