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

- Extended Spring Security to support three roles: ADMIN, MAINTAINER and CUSTOMER.
- Used HTTP Basic Authentication.
- Restricted access to endpoints based on user roles.
- Added a customer-only profile endpoint.
- Tested two customer accounts with IDs C001 and C002.

### Postman Testing Results

| Role | Request | Result |
|---|---|---|
| ADMIN | GET /feedbacks | 200 OK |
| MAINTAINER | GET /feedbacks | 200 OK |
| CUSTOMER | POST /feedbacks | 201 Created |
| ADMIN | POST /feedbacks | 201 Created |
| MAINTAINER | POST /feedbacks | 403 Forbidden |
| ADMIN | DELETE /feedbacks/{id} | 202 Accepted |
| CUSTOMER | GET /feedbacks/{id} | 403 Forbidden |
| Customer1 | GET /customers/profile | 200 OK – C001 |
| Customer2 | GET /customers/profile | 200 OK – C002 |
| ADMIN | GET /customers/profile | 403 Forbidden |
| MAINTAINER | GET /customers/profile | 403 Forbidden |
| Browser | GET /feedbacks | JSON displayed successfully |

### Customer Profile Testing

- Customer1 received the profile associated with C001.
- Customer2 received the profile associated with C002.
- ADMIN and MAINTAINER received 403 Forbidden when accessing the customer profile endpoint.

### HTTP Basic Authentication

Basic Authentication sends the username and password using Base64 encoding.

Base64 is not encryption. HTTPS is necessary to protect credentials in real applications.

Base64 decoding test was not performed.

### Browser Authentication

The browser displayed an authentication popup. After successful authentication, the feedback data appeared in JSON format.

Browser logout behavior was not tested.

### What I Learned

- RBAC controls access to endpoints based on user roles.
- Authentication checks the user's identity.
- Authorization checks the user's permissions.
- Different roles can receive different responses from the same endpoint.
- Customer profiles should be associated with the authenticated customer.
- 401 Unauthorized means authentication is required or invalid.
- 403 Forbidden means the user does not have the required permission.

### Challenges and Blockers

- CUSTOMER DELETE and some additional endpoint permissions remain unverified.
- Base64 decoding and browser logout tests were not performed.

### Reading Resources

- https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/basic.html
- https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html

### Conclusion

I extended the existing Spring Security configuration to support three roles and a customer-only profile endpoint. I tested role-based access using Postman and verified that customers received their associated profiles.

The actual testing results are documented in this file instead of attaching screenshots.