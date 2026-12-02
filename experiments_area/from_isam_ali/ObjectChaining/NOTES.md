# NOTES: HTTP Basic, three roles and the customer profile (#799)

This ticket builds on #761 (enum, default login test, first Basic Auth). Nothing from #761 is repeated here, except that `SecurityConfig` was changed.

## Part 1: HTTP Basic in Postman and in the browser

### Postman
| Request | Authorization setting | Status I got |
|---|---|---|
| `GET /feedback` | No Auth | 401 |
| `GET /feedback` | Basic Auth `admin` + wrong password | 401 |
| `GET /feedback` | Basic Auth `admin` / `admin123` | 200 (body `[]`) |

### The `Authorization` header
I decoded the header in PowerShell and got `admin:admin123`. Postman builds it from the Basic Auth tab. It looks like `Authorization: Basic <text>`, and the text is `username:password` encoded with Base64. Decoded:

| Header text | Decoded |
|---|---|
| `YWRtaW46YWRtaW4xMjM=` | `admin:admin123` |
| `bWFpbnRhaW5lcjptYWludGFpbmVyMTIz` | `maintainer:maintainer123` |
| `Y3VzdG9tZXIxOmN1c3RvbWVyMTIz` | `customer1:customer123` |
| `Y3VzdG9tZXIyOmN1c3RvbWVyNDU2` | `customer2:customer456` |

**Is it encrypted?** No. Base64 is only an encoding, and anyone can decode it in one step. An attacker who can see the network traffic sees the user name and the password in clear text on every request. That is why Basic must only be used over HTTPS, where the whole request is encrypted.

### Browser
I opened `http://localhost:8080/feedback` in the browser. A pop-up asked for a user name and password (the server answers 401 with a `WWW-Authenticate: Basic` header, and the browser reacts to it). I entered the `admin` credentials and saw `[]`.

I closed the tab and opened the address again. The browser did **not** ask me to log in again, it remembered the credentials.

**Log out:** HTTP Basic has no logout. The server keeps no session (stateless), so there is nothing for it to end. The browser itself stores the credentials and sends them again with every request to the same site. Closing only the tab does not clear them. They stay until the whole browser is closed, or I use a private window. This is different from the session login in #761, where the server could delete the session.

## Part 2: Roles

### Users (in memory, passwords stored encoded with BCrypt)
| Username | Password | Role | Customer ID |
|---|---|---|---|
| `admin` | `admin123` | `ADMIN` | none |
| `maintainer` | `maintainer123` | `MAINTAINER` | none |
| `customer1` | `customer123` | `CUSTOMER` | `C001` |
| `customer2` | `customer456` | `CUSTOMER` | `C002` |

The users live in my own class `AppUserDetailsService`, not in Spring's `InMemoryUserDetailsManager`. The reason: Spring's version keeps only the user name, password and roles, so it would lose the customer ID. My `AppUser` class extends Spring's `User` and adds a `customerId` field. The password is encoded with a `BCryptPasswordEncoder` bean when the store is created, so no plain-text password is stored.

### Rules (`@EnableMethodSecurity` and `@PreAuthorize` on the controllers)
| Request | Who may call it |
|---|---|
| `/customers` (create, read all, read one, update, delete) | `ADMIN` only |
| `GET /feedback` and `GET /feedback/{id}` | `ADMIN`, `MAINTAINER` |
| `POST /feedback` | `ADMIN`, `CUSTOMER` |
| `DELETE /feedback/{id}` | `ADMIN` only |
| `GET /customers/profile` | `CUSTOMER` only |
| no credentials or wrong password | 401 |
| logged in, but the role is not allowed | 403 |

`SecurityConfig` makes every request need a login (`anyRequest().authenticated()`), which gives the 401. The role check is done by `@PreAuthorize` on the controller, which gives the 403.

Choices I made where the ticket does not say:
- `PUT /feedback/{id}` is `ADMIN` only, because it changes data.
- `GET /feedback/{id}` follows the same rule as `GET /feedback` (`ADMIN`, `MAINTAINER`).
- `GET /customers/{id}/feedback` is under the customer controller, so it is `ADMIN` only.
- `EmployeeController` is not in the ticket, so any logged-in user can still use it. It should probably be `ADMIN` only.
- `POST /feedback` takes the customer ID from the `X-Customer-Id` header (#710), so a `CUSTOMER` could send another customer's ID there. The ticket does not cover this.

### Tests for Part 2
Basic Auth on every request. `POST /feedback` has the header `X-Customer-Id: C001` and the body `{"message":"Great","type":"PRAISE"}`.

| # | Request | Credentials | Result |
|---|---|---|---|
| 1 | `GET /feedback` | `admin` | 200 (seen) |
| 2 | `GET /feedback` | `maintainer` | 200 (expected) |
| 3 | `GET /feedback` | `customer1` | 403 (seen) |
| 4 | `POST /feedback` | `customer1` | 201 (expected) |
| 5 | `POST /feedback` | `maintainer` | 403 (expected) |
| 6 | `DELETE /feedback/f1` | `customer1` | 403 (expected) |
| 7 | `DELETE /feedback/f1` | `admin` | 202 (expected) |
| 8 | `GET /customers` | `admin` | 200, list with `C001` and `C002` (expected) |
| 9 | `GET /customers` | `customer1` | 403 (expected) |
| 10 | `GET /customers` | none | 401 (expected) |

<!-- "seen" = I ran it and got this. "expected" = what the code should give, not run yet. Remove "(expected)" from a row after you run it and get the same code. -->

## Part 3: Customers and the profile

### 3a. Admin customer controller
`CustomerController` has `@PreAuthorize("hasRole('ADMIN')")` on the class, so every method is `ADMIN` only. It now has full CRUD:

| Request | Success | Errors |
|---|---|---|
| `GET /customers` | 200 | |
| `GET /customers/{id}` | 200 | 404 |
| `POST /customers` | 201 | 400 (name blank) |
| `PUT /customers/{id}` | 200 | 400 (name blank), 404 |
| `DELETE /customers/{id}` | 202 | 404 |

To make this possible I moved `update` and `deleteOne` into `CustomerService` (they were still a TODO). The service also creates two customers at start-up with `@PostConstruct` (`C001` "Customer One" and `C002` "Customer Two"), so the two customer users have a matching customer. New customers get `C003`, `C004`, ...

### 3b. The profile
`GET /customers/profile` has its own `@PreAuthorize("hasRole('CUSTOMER')")`, which takes the place of the class-level `ADMIN` rule for this one method.
- The caller sends **no ID**. The method has no `@PathVariable`, `@RequestParam`, header or body for it. A query like `?id=C002` is simply ignored.
- The method gets the logged-in user from Spring Security with `@AuthenticationPrincipal AppUser user`, reads `user.getCustomerId()` (`C001` or `C002`), looks that customer up in `CustomerService`, and returns only that customer.
- `customer1` gets `C001`, `customer2` gets `C002`, and neither can see the other.

**A user with no customer ID:** `admin` and `maintainer` get **403**, because the profile endpoint is for the `CUSTOMER` role only and `@PreAuthorize` refuses them before my method runs. A `CUSTOMER` whose customer was deleted by the admin gets **404** with `Customer C001 not found`. I chose 403 for the wrong role and 404 for the missing customer.

### Tests for Part 3
| # | Request | Credentials | Result |
|---|---|---|---|
| 1 | `POST /customers` `{"name":"Sara"}` | `admin` | 201, id `C003` (expected) |
| 2 | `PUT /customers/C003` `{"name":"Sara Ali"}` | `admin` | 200 (expected) |
| 3 | `PUT /customers/C003` `{"name":"X"}` | `customer1` | 403 (expected) |
| 4 | `DELETE /customers/C003` | `maintainer` | 403 (expected) |
| 5 | `DELETE /customers/C003` | `admin` | 202 (expected) |
| 6 | `DELETE /customers/C003` again | `admin` | 404 (expected) |
| 7 | `GET /customers/profile` | `customer1` | 200, id `C001` (expected) |
| 8 | `GET /customers/profile` | `customer2` | 200, id `C002` (expected) |
| 9 | `GET /customers/profile?id=C002` | `customer1` | 200, still id `C001` (expected) |
| 10 | `GET /customers/profile` | `admin` | 403 (expected) |
| 11 | `GET /customers/profile` | none | 401 (expected) |

## Reading

### Authentication vs authorization, 401 vs 403
- **Authentication** answers "who are you?" If the user name or password is missing or wrong, the answer is **401 Unauthorized**.
- **Authorization** answers "what may you do?" If the server knows who I am but the role does not allow the action, the answer is **403 Forbidden**.
- Example: no password on `GET /customers` gives 401. `customer1` with the right password on `GET /customers` gives 403.

### RBAC
Role-based access control gives permissions to roles, and roles to users. When something changes (for example the maintainer may also read customers), I change one rule for the role instead of editing every user. It is also easier to see who can do what: the rules mention `ADMIN`, `MAINTAINER` and `CUSTOMER`, not four individual users.

### HTTP Basic and HTTPS
The header holds `username:password` in Base64, which is not encryption. Without HTTPS anyone on the network can read it. With HTTPS the whole request is encrypted, so Basic is acceptable for simple cases, but the password is still sent on every request.

### How a controller reads the current user
Spring Security puts the logged-in user in the security context for the request. A controller can get it with an `@AuthenticationPrincipal` parameter, with an `Authentication` parameter, or with `SecurityContextHolder.getContext().getAuthentication()`. I used `@AuthenticationPrincipal AppUser user`, which gives my own user class, including the customer ID.

Sources: MDN, "HTTP authentication" (https://developer.mozilla.org/en-US/docs/Web/HTTP/Authentication); Spring Security reference, "Basic Authentication" (https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/basic.html), "Method Security" (https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html) and "Integrating with Spring MVC" (https://docs.spring.io/spring-security/reference/servlet/integrations/mvc.html).

## Blockers
No blockers.
Harder than expected: Spring's `InMemoryUserDetailsManager` forgets everything except user name, password and roles, so the customer ID could not be kept in it. I wrote my own user class (`AppUser`) and my own user store (`AppUserDetailsService`).

## Postman results
Collection: `postman/desk-api-799.postman_collection.json` (32 requests, every request has its own Authorization setting and checks its status code).

| # | Request | Credentials | Expected |
|---|---|---|---|
| A1 | `GET /feedback` | none | 401 |
| A2 | `GET /feedback` | `admin` + wrong password | 401 |
| A3 | `GET /feedback` | `admin` | 200 |
| C1-C5 | customers: list, create, get, update, get unknown | `admin` | 200, 201, 200, 200, 404 |
| C6 | `GET /customers` | none | 401 |
| C7-C11 | customers: list / create / update / delete | `customer1` or `maintainer` | 403 |
| C12-C13 | `DELETE /customers/{id}` twice | `admin` | 202, then 404 |
| F1-F2 | `GET /feedback` | `admin`, `maintainer` | 200 |
| F3 | `GET /feedback` | `customer1` | 403 |
| F4-F5 | `POST /feedback` with `X-Customer-Id: C001` | `customer1`, `admin` | 201 |
| F6 | `POST /feedback` | `maintainer` | 403 |
| F7-F8 | `DELETE /feedback/{id}` | `customer1`, `maintainer` | 403 |
| F9-F10 | `DELETE /feedback/{id}` | `admin` | 202 |
| P1 | `GET /customers/profile` | `customer1` | 200, id `C001` |
| P2 | `GET /customers/profile` | `customer2` | 200, id `C002` |
| P3 | `GET /customers/profile?id=C002` | `customer1` | 200, id still `C001` |
| P4-P5 | `GET /customers/profile` | `admin`, `maintainer` | 403 |
| P6 | `GET /customers/profile` | none | 401 |

Expected profile body for `customer1`: `{"id":"C001","name":"Customer One","message":"Your profile"}`.

Unit tests: `CustomerServiceTest` now has 13 tests (update, delete and the dummy customers added), so the total is 13 + 14 + 13 + 3 = 43. Expected: `Tests run: 43, Failures: 0, Errors: 0` and `BUILD SUCCESS`.
<!-- Paste your real mvn test output and attach the Postman Runner screenshots (Authorization setting and status codes visible). -->