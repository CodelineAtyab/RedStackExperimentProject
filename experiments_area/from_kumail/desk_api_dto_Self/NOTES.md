# Notes: HTTP Basic Authentication, RBAC, and Customer Profile

## Part 1: HTTP Basic in Postman and Browser

- **Postman (`GET /feedbacks`):**
  - No credentials: `401 Unauthorized`
  - Wrong password: `401 Unauthorized`
  - Correct credentials (`admin` / `admin123` or `maintainer` / `maintainer123`): `200 OK`
- **Decoded `Authorization: Basic ...` header:**
  - Example for `admin:admin123`: `Authorization: Basic YWRtaW46YWRtaW4xMjM=`
  - Base64-decoding `YWRtaW46YWRtaW4xMjM=` gives `admin:admin123` (`username:password`).
  - **Is it encrypted?** No. Base64 is encoding, not encryption. Anyone who intercepts the HTTP request on the network can decode the header and read the plaintext username and password. That is why HTTP Basic must only be used over HTTPS/TLS in production.
- **Browser (`GET /feedbacks`):**
  - Opening `GET /feedbacks` in a browser triggers a native browser sign-in pop-up.
  - After logging in with `admin` / `admin123` (or `maintainer` / `maintainer123`), the browser displays the JSON response.
  - **Logging out:** HTTP Basic has no built-in server-side logout because the browser caches the credentials for the session/origin and automatically resends the `Authorization: Basic ...` header on every request until the browser/tab session is closed or invalid credentials are forced.

## Part 2 & 3: Roles, RBAC, and Customer Profile

- **Users configured in `InMemoryUserStore` (BCrypt-encoded passwords):**
  - `admin` (`ADMIN`, no customer ID)
  - `maintainer` (`MAINTAINER`, no customer ID)
  - `customer1` (`CUSTOMER`, customer ID `C001`)
  - `customer2` (`CUSTOMER`, customer ID `C002`)
- **Profile behavior for a user with no customer ID:**
  - `GET /customers/profile` is restricted to `ROLE_CUSTOMER` via `@PreAuthorize("hasRole('CUSTOMER')")`, so `admin` and `maintainer` receive `403 Forbidden`. If a `CUSTOMER` user had no linked customer ID in `InMemoryUserStore`, the endpoint also returns `403 Forbidden`.

## Reading Summary

- **Authentication vs Authorization (and 401 vs 403):**
  - **Authentication** verifies *who you are* (credentials). Missing or invalid credentials return `401 Unauthorized`.
  - **Authorization** checks *what you are allowed to do* once authenticated. A valid user lacking the required role returns `403 Forbidden`.
- **RBAC (Role-Based Access Control):**
  - Attaching permissions to roles (`ADMIN`, `MAINTAINER`, `CUSTOMER`) instead of individual usernames keeps access rules maintainable and scalable—adding or removing a user only requires assigning a role rather than updating every endpoint rule.
- **Reading the current user in a controller:**
  - Spring Security injects `Authentication` directly into controller methods (or via `SecurityContextHolder.getContext().getAuthentication()`), allowing `GET /customers/profile` to read `authentication.getName()` without accepting any customer ID from the caller.
- **Sources:**
  - [Spring Security Method Security](https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html)
  - [Spring Security HTTP Basic Authentication](https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/basic.html)
  - [MDN: HTTP authentication](https://developer.mozilla.org/en-US/docs/Web/HTTP/Authentication)

## Blockers / Reflection

- No blockers. One thing that required care was ensuring `SecurityConfig` did not keep conflicting `requestMatchers` from the previous task that would block `MAINTAINER` on `GET /feedbacks` before `@PreAuthorize` was evaluated.
