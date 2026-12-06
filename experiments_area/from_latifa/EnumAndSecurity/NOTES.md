## Part 1 – Feedback Type Enum

- Created `FeedbackType` enum with PRAISE, COMPLAIN and SUGGESTION.
- Replaced String feedback types with the enum in DTOs, model and service.
- Invalid feedback type returned `400 Bad Request`.
- Updated the existing tests.

**What I learned:**

Enums provide a fixed list of allowed values and prevent invalid types.

## Part 2 – Default Spring Security

- Added the Spring Security dependency.
- Default username was `user`.
- Spring generated a password in the console.
- Browser showed the default login page.
- After login, the browser stored a `JSESSIONID` cookie.
- Postman without credentials returned `401 Unauthorized`.
- Postman with Basic Auth returned `200 OK`.

**What I learned:**

A session stores user information on the server. The browser uses the `JSESSIONID` cookie to identify the session.

## Part 3 – Custom Spring Security

- Created `SecurityConfig.java`.
- Added two in-memory users: `admin` (ADMIN) and `customer` (CUSTOMER).
- Both users can GET and POST feedback.
- Only ADMIN can DELETE feedback.

**What I learned:**

- Authentication checks who the user is.
- Authorization checks what the user can do.
- RBAC uses roles to control access.
- HTTP Basic sends Base64-encoded credentials in the Authorization header. It is not encryption.
- Session authentication uses a server-side session and cookie.

## Sources

- Spring Security: https://docs.spring.io/spring-security/reference/
- Cookies: https://developer.mozilla.org/en-US/docs/Web/HTTP/Guides/Cookies


## Blockers

No blockers.