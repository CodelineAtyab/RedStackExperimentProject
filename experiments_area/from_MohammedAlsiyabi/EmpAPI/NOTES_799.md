# NOTES - #799 Basic auth, three roles and customer profile

Project: EmpAPI (Spring Boot 3.3.5, Maven, data in memory)
Author: Mohammed Alsiyabi
Builds on: #761 (enum and first Basic Auth)

## Part 1: HTTP Basic in Postman, curl and the browser

Status codes for `GET /feedback`:

| Request | Status |
|---|---|
| No credentials | **401** (with `WWW-Authenticate: Basic realm="Realm"`) |
| `admin` with a wrong password | **401** |
| `maintainer:maintainer123` (correct user) | **200** |

Decoded header. For `admin` / `admin123`, Postman generates:

```
Authorization: Basic YWRtaW46YWRtaW4xMjM=
```

I decoded the text after `Basic ` with `echo 'YWRtaW46YWRtaW4xMjM=' | base64 -d` and found `admin:admin123`. It is the username and the password in plain text, joined by a colon.

**Is it encrypted? No.** Base64 is only an encoding, and anyone can decode it in one command. An attacker who can see the network traffic would see this header on every request and could read the username and the password. That is why Basic authentication must only be used over HTTPS in a real system.

Browser: when I open `http://localhost:8080/feedback`, the browser shows its own login pop-up (my app has no login page). After I log in with a correct user, the browser shows the JSON. The browser keeps the credentials and sends them again on every request, so there is no logout button. To log out I have to close the browser (or use a private window), because the browser remembers the credentials until then.

## Part 2: Users and roles

Four in-memory users in `SecurityConfig`. Passwords are stored encoded with `BCryptPasswordEncoder`, not as plain text.

| Username | Password | Role | Customer ID |
|---|---|---|---|
| admin | admin123 | ADMIN | none |
| maintainer | maintainer123 | MAINTAINER | none |
| customer1 | customer123 | CUSTOMER | C001 |
| customer2 | customer456 | CUSTOMER | C002 |

The customer ID is not part of the Spring user. I keep it in my own store, `UserAccountService`, which maps a username to its customer ID (`customer1 -> C001`, `customer2 -> C002`).

Rules, set with `@EnableMethodSecurity` and `@PreAuthorize`:

| Endpoint | Allowed roles |
|---|---|
| `/customers` (create, read all, read one, update, delete) | ADMIN |
| `GET /feedback`, `GET /feedback/{id}` | ADMIN, MAINTAINER |
| `POST /feedback` | ADMIN, CUSTOMER |
| `PATCH /feedback/{id}` | ADMIN (my choice, the ticket does not say) |
| `DELETE /feedback/{id}`, `DELETE /feedback` | ADMIN |
| `GET /customers/profile` | CUSTOMER |
| Anything else | any logged-in user |

`@PreAuthorize("hasRole('ADMIN')")` is on the whole `CustomerController` class, and the profile method has its own `@PreAuthorize("hasRole('CUSTOMER')")`, which takes the place of the class rule for that one method. My feedback path is `/feedback` (not `/feedbacks`).

## Part 3: Admin customer CRUD and the profile

- Admin can create, read all, read one, update and delete customers. `customer1` and `maintainer` get 403 on them.
- At startup `DataLoader` creates two customers: `C001` (Sara) and `C002` (Noor). Customers created with `POST /customers` get generated ids like `c1`, so they are separate from these two.
- `GET /customers/profile` takes no id. The method gets the `Authentication` of the logged-in user, reads `authentication.getName()`, looks up the customer ID of that user in `UserAccountService`, and returns only that customer. `customer1` gets C001 and `customer2` gets C002, and the id never comes from the request.
- **A user with no customer ID (for example `admin`) gets 403**, because the profile endpoint is only for the CUSTOMER role. I chose 403 and not 404 because the real problem is that the role is not allowed. (If a CUSTOMER user had no customer in the data, the method returns 404 with a message.)

## Test results (terminal, curl -u)

| # | Request | User | Status |
|---|---|---|---|
| 1 | GET /feedback | none | **401** |
| 2 | GET /feedback | admin:wrong | **401** |
| 3 | GET /feedback | maintainer | **200** |
| 4 | GET /feedback | customer1 | **403** |
| 5 | POST /feedback | customer1 | **201** (customerId C001) |
| 6 | POST /feedback | maintainer | **403** |
| 7 | DELETE /feedback/f1 | customer1 | **403** |
| 8 | DELETE /feedback/f1 | admin | **202** |
| 9 | GET /customers | admin | **200** (C001 and C002) |
| 10 | GET /customers | customer1 | **403** |
| 11 | GET /customers | maintainer | **403** |
| 12 | POST /customers `{"name":"Lina"}` | admin | **201** |
| 13 | PATCH /customers/C001 `{"name":"Sara2"}` | admin | **200** |
| 14 | DELETE /customers/c1 | admin | **202** |
| 15 | GET /customers/profile | customer1 | **200** (C001, Sara2) |
| 16 | GET /customers/profile | customer2 | **200** (C002, Noor) |
| 17 | GET /customers/profile | admin | **403** |
| 18 | GET /customers/profile | maintainer | **403** |

Example of the terminal output (customer2 profile):

```
HTTP/1.1 200
Content-Type: application/json

{"id":"C002","name":"Noor","message":"Your profile"}
```

`customer1` sees only C001 and `customer2` sees only C002.

## Reading summaries

**Authentication vs authorization.** Authentication answers "who are you?" and authorization answers "what may you do?". A missing or wrong password is a failed authentication: **401 Unauthorized**. A known user who is not allowed to do something is a failed authorization: **403 Forbidden**. In this task: `GET /feedback` with a wrong password is 401, and `customer1` calling `GET /customers` is 403. Source: https://docs.spring.io/spring-security/reference/servlet/authorization/index.html

**RBAC.** Permissions are attached to roles, and users get roles. If I want customers to be allowed to do something new, I change one rule for the role CUSTOMER and not every user. In this task: ADMIN manages customers and deletes feedback, MAINTAINER can read feedback, CUSTOMER can post feedback and read their own profile. Sources: https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html and https://en.wikipedia.org/wiki/Role-based_access_control

**HTTP Basic.** The client sends `Authorization: Basic base64(username:password)` on every request. It is encoded, not encrypted, so it needs HTTPS in real life. Sources: https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/basic.html and https://developer.mozilla.org/en-US/docs/Web/HTTP/Authentication

**Password storage.** The stored password is encoded with BCrypt, a one-way hash, so the real password is not in the code of the stored user. Source: https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html

**Who is the current user in a controller.** Spring Security keeps the logged-in user in the `SecurityContext`. A controller method can ask for it by adding an `Authentication` parameter and calling `getName()` (or read it from `SecurityContextHolder`). That is what my profile method does. Sources: https://docs.spring.io/spring-security/reference/servlet/authentication/architecture.html and https://docs.spring.io/spring-security/reference/servlet/integrations/mvc.html

## Blockers

No blockers. The project compiled and all 18 requests gave the expected status codes.

One thing that was harder than expected: the profile endpoint must not take an id from the caller, so I had to keep the customer ID of each user in my own store and look it up with the username from `Authentication`.