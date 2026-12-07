# Employees API Notes

## HTTP methods

- GET reads employee information from the server.
- POST sends employee data to the server to create an employee.
- PUT replaces the data for the employee ID in the URL.
- DELETE removes one employee or, with confirmation, all employees.
- QUERY reads data using a request body and is designed for safe, repeatable queries. This project does not implement QUERY.

## Postman requests and responses

| Request | Result |
|---|---|
| `POST /employees` with `{"id":"1","name":"Sara"}` | `200 OK` — returned `{"id":"1","name":"Sara"}` |
| `POST /employees` with `{"id":"2","name":"Ali"}` | `200 OK` — returned `{"id":"2","name":"Ali"}` |
| `GET /employees` | `200 OK` — returned both employees as a JSON array |
| `GET /employees/2` | `200 OK` — returned `{"id":"2","name":"Ali"}` |
| `PUT /employees/2` with `{"id":"2","name":"Ali Khan"}` | `200 OK` — returned `{"id":"2","name":"Ali Khan"}` |
| `DELETE /employees/1` | `200 OK` — returned `{"message":"Employee 1 deleted"}` |
| `DELETE /employees` | `400 Bad Request` — returned a confirmation message; no employees deleted |
| `DELETE /employees?confirm=true` | `200 OK` — returned `{"message":"All employees deleted"}` |
| `GET /employees` after deleting all | `200 OK` — returned `[]` |

# issue #645 NOTES

## 1.1 Networking

- **Private IP:** Used inside a local network, e.g. `192.168.100.130`. **Public IP:** Routable on the internet, e.g. `8.8.8.8`.
- **Static IP:** Intended to stay the same. **Dynamic IP:** Assigned temporarily and may change. My router usually gives my laptop a dynamic private IP.
- **DHCP:** The router is usually the DHCP server that assigns network settings; my laptop is the client that requests them.
- **Server addresses:** `127.0.0.1` and `localhost` are for this computer. A private IP reaches the network interface using that address. `0.0.0.0` listens on all IPv4 interfaces.
- A colleague’s `localhost` points to their own computer. A changing private IP can make a shared link outdated.

## 1.2 SDLC

- **Requirement gathering and planning:** Find what users need, then plan the work and resources.
- **SRS:** Describes functional and non-functional requirements; analysts and stakeholders help prepare it.
- **SDS/SDD:** Describes how the system will be designed to meet the SRS.
- **SLA:** An agreement about service levels, such as 99.9% uptime.
- **Phases:** Design plans the structure; develop writes the code; test checks it; deploy releases it; maintain fixes and updates it.
- This issue is in development and testing. Requirements came from the issue and acceptance criteria.

## 1.3 Agile, Scrum, and Kanban

- **Agile:** Deliver in small steps and adapt using feedback.
- **Scrum:** Uses a backlog, sprints, planning, daily stand-ups, reviews, and retrospectives.
- **Kanban:** Uses a board and columns to show work, with limits on work in progress.

| Aspect | Scrum | Kanban |
|---|---|---|
| Cadence | Fixed sprints | Continuous flow |
| Events | Sprint events and defined roles | Focus on flow; no required sprint events |
| Work | Planned for a sprint | Continuously reprioritized |

## 1.4 Active Directory, IAM, and LDAP

- **IAM:** Manages identities and access: who a user is and what they may do.
- **LDAP:** A protocol for looking up information in a directory.
- **Active Directory:** Microsoft’s directory service for users, groups, and computers.
- IAM is the overall practice; Active Directory stores identities and resources; applications can use LDAP to access directory information.

## Part 2: Spring Boot

### Address test results

| `server.address` | Result |
|---|---|
| `127.0.0.1` | `127.0.0.1` and `localhost` worked on my computer; private IP and other devices were refused. |
| `localhost` | `localhost` worked on my computer; private IP and other devices were refused. |
| `192.168.100.130` | Private IP worked on my computer and another Wi-Fi device; `localhost` and `127.0.0.1` were refused. |
| `0.0.0.0` | `localhost`, `127.0.0.1`, private IP, and another Wi-Fi device worked. |

I recommend `server.address=0.0.0.0` so the server listens on all IPv4 interfaces and colleagues on the same Wi-Fi can connect using my private IP.

### Feedback

- Unknown `customerId`: return `404 not found` with a clear message.
- **Blockers:** No blockers.
- Nothing harder than expected

### Feedback/customer link

- Feedback includes a `customerId` field in the response JSON.
- The feedback service checks the customer ID through `CustomerService` before creating feedback.
- An unknown customer ID returns `404 Not Found` with a message.
- Deleting a customer also deletes that customer's feedback.

## Sources

- [Cloudflare: IP addresses](https://www.cloudflare.com/learning/dns/glossary/what-is-my-ip-address/)
- [Cloudflare: DHCP](https://www.cloudflare.com/learning/network-layer/what-is-dhcp/)
- [Atlassian: SDLC](https://www.atlassian.com/agile/software-development/sdlc/)
- [GeeksforGeeks: SRS](https://www.geeksforgeeks.org/software-engineering/software-engineering-parts-of-a-srs-document/)
- [Atlassian: Scrum vs. Kanban](https://www.atlassian.com/agile/kanban/kanban-vs-scrum)
- [Cloudflare: IAM](https://www.cloudflare.com/learning/access-management/what-is-identity-and-access-management/)
- [LDAP](https://en.wikipedia.org/wiki/Lightweight_Directory_Access_Protocol)
- [Microsoft Learn: Active Directory Domain Services](https://learn.microsoft.com/en-us/windows-server/identity/ad-ds/active-directory-domain-services)


# issue #682 NOTES

## DTOs

A DTO (Data Transfer Object) carries data between the client and the API.
Request DTOs describe what the client can send; response DTOs describe what
the API returns. Keeping them separate means API fields can differ from
internal model fields.

Clients can no longer set customer or feedback IDs when creating records;
the server generates those IDs.

Blockers: No blockers.

# Issue #708 — Service tests

- `CustomerService` (5): empty customer list, unknown customer lookup, create customer and assign ID, update unknown ID, delete unknown ID.
- `FeedbackService` (7): empty feedback list, unknown feedback lookup, create feedback for an existing customer, update unknown ID, delete unknown ID, find feedback by customer, delete feedback by customer.
- `EmployeeService` (6): empty employee list, unknown employee lookup, create employee, update unknown ID, delete unknown ID, delete all with confirmation.
- Changed `FeedbackService` to constructor injection so unit tests can supply `CustomerService`.
- Maven: 19 tests run, 0 failures, 0 errors. `BUILD SUCCESS`.

Blockers: No blockers.

Issue #710 — Customer ID header

- Spring reads a named request header with `@RequestHeader` on a controller method parameter.
- Source: https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-methods/requestheader.html


- Headers Postman sent automatically: Content-Type, User-Agent, Accept, Postman-Token.
- Lowercase `x-customer-id` result: 201 created.
- Missing-header response before my custom check: 400 Bad request.
- After making the header optional and adding my check: 400 Bad Request with `X-Customer-Id header is required`.
- Postman tests: request—201; missing header—400; unknown customer ID—400; blank message—400; lowercase header—201; GET feedback list—200.

Blockers: No blockers.

# Issue #761 — Feedback enum and security

## Part 2: Default Spring Security behaviour

- Browser before login:Spring Security shows a login form when the browser requests `/feedback`.
- Browser after login: After logging in as `user` with the generated password, the browser can access `/feedback` and see the feedback response.
- Cookie name:`JSESSIONID` 
- Postman GET without credentials: status `401 Unauthorized`.
- Postman GET with Basic Auth user and generated password: status `200 OK`.
- Removing the cookie or logging out: Removing the session cookie -> the browser is no longer recognized as logged in. Logging out ends the session; a later request requires login again.

### Cookies and sessions

A cookie is a small value a website asks the browser to store. The browser sends it back with later requests to that website.

A session is data the server keeps for a client, such as whether the client has logged in. The cookie usually contains a session identifier, which the server uses to find the session.

Session-based authentication works by having the user log in, after which the server creates an authenticated session and sends the browser a cookie with its identifier. The browser sends that cookie on later requests, and the server uses it to recognize the logged-in user.

Sources:
- [Spring Boot: Spring Security](https://docs.spring.io/spring-boot/reference/web/spring-security.html)
- [MDN: HTTP cookies](https://developer.mozilla.org/en-US/docs/Web/HTTP/Cookies)


# Part 3: Basic Auth and roles

### Authentication and authorization

Authentication checks **who you are**. Authorization checks **what you may do**. Missing or incorrect credentials return **401 Unauthorized**. A customer trying to delete feedback gets **403 Forbidden**.

### RBAC

RBAC assigns permissions to roles. In this API, both `ADMIN` and `CUSTOMER` can GET and POST feedback. Only `ADMIN` can DELETE feedback.

### HTTP Basic and sessions

HTTP Basic sends a Base64-encoded username and password with each request. Base64 is not encryption, so HTTPS is needed to protect the credentials.

Session-based authentication sends a session cookie after login. The server uses it to find the user’s session.

Basic Auth is easy to test, but sends credentials with every request. Sessions avoid resending the password, but require the server to keep session data and the client to keep the cookie.

### JWT and OAuth

**JWT:** A token with a header, payload, and signature. Its payload is encoded, not automatically secret. JWT is not implemented in this task.

**OAuth:** Lets an application request limited access to someone’s resources without receiving their password. The client requests access, the resource owner owns the data, and the authorization server grants access. OAuth is not implemented in this task.

Sources:
- [Spring Security: Authorize HTTP requests](https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html)
- [RFC 7519: JWT](https://www.rfc-editor.org/rfc/rfc7519)
- [RFC 6749: OAuth 2.0](https://www.rfc-editor.org/rfc/rfc6749)



## Part 3 Postman results

| Method and URL | Authorization | Status |
|---|---|---:|
| GET /feedback | None | 401 |
| GET /feedback | Basic Auth: wrong password | 401 |
| GET /feedback | Basic Auth: customer | 200 |
| GET /feedback | Basic Auth: admin | 200 |
| POST /feedback | Basic Auth: customer | 201 |
| POST /feedback | Basic Auth: admin | 201 |
| DELETE /feedback/{id} | Basic Auth: customer | 403 |
| DELETE /feedback/{id} | Basic Auth: admin | 202 |

Blockers: No blockers.

# Issue #799 — Basic Auth, roles, and customer profile

## Part 1: HTTP Basic

| Request | Authorization | Status |
|---|---|---:|
| GET /feedbacks | None | 401 |
| GET /feedbacks | Wrong password | 401 |
| GET /feedbacks | admin / admin123 | 200 |

Example Authorization header: `Basic YWRtaW46YWRtaW4xMjM=`

Decoded value: `admin:admin123`

HTTP Basic encodes the username and password with Base64. Base64 is not encryption; someone monitoring unprotected network traffic could decode the credentials. HTTPS encrypts traffic between the client and server.

In a browser, `/feedbacks` may display a login prompt. The browser may remember the credentials, and Basic Auth has no standard logout endpoint.

## Part 2: Roles and authorization

| Username | Password | Role | Customer ID |
|---|---|---|---|
| admin | admin123 | ADMIN | — |
| maintainer | maintainer123 | MAINTAINER | — |
| customer1 | customer123 | CUSTOMER | C001 |
| customer2 | customer456 | CUSTOMER | C002 |

The users and customer ID mappings are stored in memory. Passwords are encoded before storage.

Authentication checks who is calling. Authorization checks what that caller may do. `401` means credentials are missing or invalid. `403` means the user authenticated but their role is not allowed.

Role-based access control assigns permissions to roles, allowing users with the same role to share access rules.

## Part 3: Access and profile

| Request | User | Expected result |
|---|---|---|
| GET /feedbacks | customer1 | 403 Forbidden |
| GET /feedbacks | maintainer | 200 OK |
| POST /feedbacks | customer1 | 201 Created |
| DELETE /feedbacks/{id} | customer1 | 403 Forbidden |
| DELETE /feedbacks/{id} | admin | 202 Accepted |
| Customer CRUD | admin | Allowed |
| Customer CRUD | customer or maintainer | 403 Forbidden |
| GET /customers/profile | customer1 | 200 OK; returns C001 |
| GET /customers/profile | customer2 | 200 OK; returns C002 |
| GET /customers/profile | admin | 403 Forbidden |

The profile endpoint takes no ID from the request. It uses the authenticated username to find the customer ID in the in-memory map, then returns that customer. A user without a customer ID receives `403 Forbidden`.

## Sources

- [Spring Security HTTP Basic](https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/basic.html)
- [Spring Security method security](https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html)
- [RFC 7617](https://www.rfc-editor.org/rfc/rfc7617)

Blockers: No blockers.

# Issue #800 — Swagger UI and OpenAPI

## Swagger request results

| Request | Authorization | Status |
|---|---|---:|
| GET /feedbacks | maintainer Basic Auth | 200 |
| GET /feedbacks | None | 401 |
| GET /feedbacks | customer1 Basic Auth | 403 |

- OpenAPI JSON saved as `openapi.json`.

Blockers: No blockers.