# NOTES: Enum for the feedback type + Spring Security (#761)

## Part 1: Enum for the feedback type

### What I changed
- New enum `org.example.enums.FeedbackType` with `PRAISE`, `COMPLAIN`, `SUGGESTION`.
- My feedback had no `type` field before (only `message` and `customerId`), so I added `FeedbackType type` to the model `Feedback` and to `FeedbackRequest`, `FeedbackUpdateRequest` and `FeedbackResponse`. `FeedbackService` needed no change, because `update` replaces the whole object and the type goes with it.
- `POST /feedback` takes `{"message":"...","type":"PRAISE"}` in the body and the customer id in the `X-Customer-Id` header. A missing `type` gives 400 `type is required`. `PUT /feedback/{id}` also takes `type`.
- No feedback type is compared as text. The three names are written as text only in the enum itself (the error message is built from `FeedbackType.values()`).

### A wrong type gives a 400 with a clear message
For a body like `{"message":"x","type":"banana"}`, Spring cannot turn the JSON into `FeedbackRequest`, so it throws `HttpMessageNotReadableException` before my controller method runs. The default answer has no helpful text, so `FeedbackController` has an `@ExceptionHandler` method, `handleUnreadableBody`. It returns 400 with `type must be one of [PRAISE, COMPLAIN, SUGGESTION]`. Any other unreadable body (empty body, broken JSON) gets 400 with `request body is missing or is not valid JSON`.

Two things I know about enums in JSON: the match is case-sensitive (`"praise"` is refused), and by default Jackson also accepts a number as the position in the enum (`"type":1` becomes `COMPLAIN`). I did not change that.

### Tests
`Feedback` needs a type in its constructor now, so I updated `FeedbackServiceTest` and added 2 tests (the type is kept on create, the type is replaced on update). I also added `FeedbackTypeTest` with 3 tests (three values, `valueOf("PRAISE")` works, `valueOf("banana")` throws `IllegalArgumentException`).

| Test class | Tests |
|---|---|
| `CustomerServiceTest` | 6 |
| `EmployeeServiceTest` | 14 |
| `FeedbackServiceTest` | 13 |
| `FeedbackTypeTest` | 3 |
| **Total** | **36** |

Command: `mvn test`. Expected: `Tests run: 36, Failures: 0, Errors: 0, Skipped: 0` and `BUILD SUCCESS`.
<!-- Paste your real mvn test output here before you submit. -->

## Part 2: Default behaviour of Spring Security
I added only the `spring-boot-starter-security` dependency and wrote no config:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```

On start-up the console prints `Using generated security password: <random text>`. The user name is `user`, and the password changes at every restart.

| Test | What I expect from the default setup |
|---|---|
| Browser: open `/feedback` before login | I am sent to a login page (`/login`) |
| Browser: log in as `user` + generated password, open `/feedback` again | The JSON list is shown |
| Browser cookies (DevTools, Application/Storage, Cookies) | A cookie named `JSESSIONID` appears after login |
| Browser: delete the cookie or log out | I have to log in again |
| Postman: `GET /feedback` without credentials | 401 |
| Postman: `GET /feedback` with Basic Auth `user` + generated password | 200 |
| Postman: `POST /feedback` with Basic Auth `user` + generated password | 403, because CSRF protection is on and Postman sends no CSRF token |

<!-- These are expectations from how the default setup works. Replace each line with what YOU saw, and check the cookie name in DevTools. This test must be done BEFORE SecurityConfig exists (or with SecurityConfig temporarily removed). -->

### Cookie
A cookie is a small piece of text that the **server asks the browser to store** (with the `Set-Cookie` header). The **browser stores it** and **sends it back automatically** (with the `Cookie` header) on every later request to the same site.

### Session
A session is the memory the **server keeps about one logged-in user**. The cookie (`JSESSIONID`) holds only a random session id, not the user's data. When a request comes with that id, the server looks the session up and knows who the user is.

### Session-based authentication, step by step
1. I log in with a user name and password.
2. The server checks them, creates a session and sends back a `JSESSIONID` cookie.
3. The browser sends the cookie with every later request.
4. The server finds the session by that id and knows who I am, without asking for the password again.
5. On logout the server deletes the session, so the cookie stops working.

Sources: MDN, "Using HTTP cookies" (https://developer.mozilla.org/en-US/docs/Web/HTTP/Cookies); Spring Security reference, "Session Management" (https://docs.spring.io/spring-security/reference/servlet/authentication/session-management.html).

## Part 3: HTTP Basic with two roles

### What I built
`SecurityConfig` (package `org.example.config`) has two in-memory users and one filter chain:

| User | Password | Role |
|---|---|---|
| `admin` | `admin123` | `ADMIN` |
| `customer` | `customer123` | `CUSTOMER` |

| Request | Who may call it |
|---|---|
| `GET /feedback`, `GET /feedback/{id}` | `ADMIN`, `CUSTOMER` |
| `POST /feedback` | `ADMIN`, `CUSTOMER` |
| `DELETE /feedback/{id}` | `ADMIN` only |
| everything else (customers, employees, `PUT /feedback/{id}`) | any logged-in user |
| no credentials or wrong password | 401 |
| `CUSTOMER` on an `ADMIN`-only endpoint | 403 |

Settings in the config: `httpBasic` (credentials in the `Authorization` header), `STATELESS` sessions (no session, no cookie), and CSRF switched off. The passwords use `{noop}`, which means plain text and is only OK for this practice task.

### Why CSRF is off
With CSRF protection on, Spring Security refuses every `POST`, `PUT` and `DELETE` that has no CSRF token, with a 403, even with the right password. That is why `POST` is refused in the default test. CSRF protection is made for browsers that keep a session cookie. My practice API is tested with Postman and sends credentials in a header on every request, so I switched it off. A real application used from browsers needs a proper decision about this.

### What I checked in Postman
In Postman I added the header `X-Customer-Id` with a real customer id (`c1`) and set **Authorization -> Basic Auth** on each request.
- As `customer` / `customer123`: I could view feedback and post feedback, but I could not delete it.
- As `admin` / `admin123`: I could delete feedback and change it.
- `PUT /feedback/{id}` is not limited to `ADMIN` in my config (it needs any logged-in user), so a `customer` can change feedback too.

Status codes (what the config should give; I confirm them with the Postman Runner run below):

| Request | Credentials | Expected status |
|---|---|---|
| `GET /feedback` | `customer` | 200 |
| `POST /feedback` (with `X-Customer-Id`) | `customer` | 201 |
| `DELETE /feedback/{id}` | `customer` | 403 |
| `DELETE /feedback/{id}` | `admin` | 202 |
| `GET /feedback` | none | 401 |
| `GET /feedback` | `admin` + wrong password | 401 |

<!-- These are EXPECTED codes. Re-run the Part 3 collection (or the curl commands) once, check each code, and fix any line that differs. Then change the heading above to "Status codes I saw". -->

### Authentication vs authorization
- **Authentication** answers "who are you?" It checks the user name and password. A failure gives **401 Unauthorized**.
- **Authorization** answers "what may you do?" It checks the permissions of a user who is already known. A failure gives **403 Forbidden**.
- Example from this task: `customer` with the right password is authenticated, but `DELETE /feedback/f1` is for `ADMIN` only, so the answer is 403. A wrong password gives 401.

### Role-based access control (RBAC)
A role is a name for a group of permissions. I give the permissions to the role, and I give the role to the users. It is easier to manage, because to change what all customers may do I change one rule, not every user. Here: `ADMIN` may read, create and delete feedback. `CUSTOMER` may read and create feedback, but not delete.

### HTTP Basic authentication
The client sends `Authorization: Basic <text>` with every request. The text is `user:password` encoded with **Base64**. For `admin:admin123` it is `YWRtaW46YWRtaW4xMjM=`, and for `customer:customer123` it is `Y3VzdG9tZXI6Y3VzdG9tZXIxMjM=`. Base64 is **not encryption**: anyone can decode it, so Basic must only be used over HTTPS.

### HTTP Basic vs session-based authentication
| | HTTP Basic | Session-based |
|---|---|---|
| What is sent on every request | user name + password (Base64) | a session id in a cookie |
| Where the state is kept | nowhere on the server, each request proves itself | on the server, in the session |
| Pros | very simple, no login page, no state | the password is sent once, easy logout |
| Cons | the password is sent every time, no real logout | the server must store sessions, cookies need CSRF thinking |

### JWT (JSON Web Token)
A JWT is a signed text that the server gives after login, and the client sends it back (usually in `Authorization: Bearer ...`). It has three parts separated by dots: **header** (the algorithm), **payload** (the claims, for example the user and the role) and **signature** (proves nobody changed it). Unlike a session, the server does not need to store anything: it only checks the signature. The downside is that a token cannot easily be cancelled before it expires. Reading only, not implemented.

### OAuth
OAuth solves the problem of letting an app use my data on another service **without giving it my password**. The **resource owner** is me (the user), the **client** is the app that wants access, and the **authorization server** logs me in and gives the client a limited access token. Reading only, not implemented.

Sources: MDN, "HTTP authentication" (https://developer.mozilla.org/en-US/docs/Web/HTTP/Authentication); Spring Security reference, "Basic Authentication" (https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/basic.html) and "Authorize HttpServletRequests" (https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html); jwt.io, "Introduction to JSON Web Tokens" (https://jwt.io/introduction); oauth.net, "OAuth 2.0" (https://oauth.net/2/).

## Blockers
No blockers.
Harder than expected: Postman showed `connect ECONNREFUSED 192.168.100.245:8081`. My `application.properties` had `server.address=localhost`, so the app listens only on my own machine and refuses the network IP. I used `localhost` in the URL instead.

## Postman results
Collections: `postman/desk-api-761-part1-enum.postman_collection.json` (run before security is on), `postman/desk-api-761-part3-security.postman_collection.json` (run with `SecurityConfig`), and `postman/desk-api-ALL.postman_collection.json` (everything in one).

Part 1  results:

| # | Request | Status |
|---|---|---|
| 2-4 | `POST /feedback` with `PRAISE`, `COMPLAIN`, `SUGGESTION` | 201, the same type in the response |
| 5 | type `banana` | 400 `type must be one of [PRAISE, COMPLAIN, SUGGESTION]` |
| 6 | type `praise` (lowercase) | 400, same message |
| 7 | type missing | 400 `type is required` |
| 8 | no `X-Customer-Id` header | 400 `X-Customer-Id header is required` |
| 13-15 | `PUT` with a new type / `banana` / no type | 200 / 400 / 400 |
| 17 | `DELETE /feedback/{id}` | 202 |

Part 3 results:

| # | Request | Credentials | Status |
|---|---|---|---|
| 1 | `GET /feedback` | none | 401 |
| 2 | `GET /feedback` | `admin` + wrong password | 401 |
| 3-4 | `GET /feedback` | `admin` / `customer` | 200 |
| 6-7 | `POST /feedback` | `admin` / `customer` | 201 |
| 8 | `POST /feedback` | none | 401 |
| 9 | `DELETE /feedback/{id}` | none | 401 |
| 10 | `DELETE /feedback/{id}` | `customer` | 403 |
| 11-12 | `DELETE /feedback/{id}` | `admin` | 202 |
