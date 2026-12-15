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
| ADMIN POST | Pending |
| CUSTOMER GET | Pending |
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
