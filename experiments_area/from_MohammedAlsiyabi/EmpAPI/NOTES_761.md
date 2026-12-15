# NOTES - #761 Enum and Spring Security

Project: EmpAPI (Spring Boot 3.3.5, Maven, data in memory)
Author: Mohammed Alsiyabi

## Part 1: Feedback type as an enum

My feedback had no type field, so I added one as an enum from the start.

- Created `enums/FeedbackType.java` with `PRAISE`, `COMPLAIN`, `SUGGESTION`.
- `Feedback` (model), `FeedbackRequest`, `FeedbackResponse` and `FeedbackService.update` use `FeedbackType`. There is no text type anywhere, and no type is compared as text.
- `type` is required for POST and PATCH. A missing type returns 400 `type is required`.
- A wrong value like `"banana"` is rejected by Spring while it reads the JSON, before my method runs. I added an `@ExceptionHandler(HttpMessageNotReadableException.class)` method in `FeedbackController` so the 400 has a clear message.
- I updated `FeedbackServiceTest` (the `Feedback` constructor now needs a type). `mvn test`: **11 tests, 0 failures**.

Results:

| Request | Status | Message |
|---|---|---|
| POST /feedback with `"type":"PRAISE"` | 201 | Created, `"type":"PRAISE"` |
| POST /feedback with `"type":"banana"` | 400 | Invalid request body: type must be PRAISE, COMPLAIN or SUGGESTION and rating must be a number |
| POST /feedback without type | 400 | type is required |
| GET /feedback | 200 | list with the type |

## Part 2: Default Spring Security behaviour

I added only `spring-boot-starter-security` and no config. Result:

- Every request needs a login. Without credentials: **401** with the header `WWW-Authenticate: Basic realm="Realm"`.
- The default user is `user`. Spring prints a generated password in the console at startup. (I set `spring.security.user.password` in `application.properties` to make testing easier.)
- With `-u user:<password>`: `GET /feedback` returned **200** with `[]`.
- `POST /customers` with the right user and password still returned **401**. The reason is CSRF protection: Spring blocks POST, PUT, PATCH and DELETE that do not have a CSRF token, and this check runs before the Basic authentication check, so the request is still anonymous when it is rejected. Postman and curl do not send a CSRF token.
- The cookie is called **`JSESSIONID`**. I saw it in the `Set-Cookie: JSESSIONID=...; Path=/; HttpOnly` header of the 401 responses. `HttpOnly` means JavaScript cannot read it.
- In a browser, the default setup shows Spring's login page. After a successful login the browser stores `JSESSIONID` and sends it with the next requests, so I do not have to log in again. If I delete the cookie or log out at `/logout`, the server no longer knows me and I have to log in again.

Decoding the Basic header: `echo -n 'user:mohammed' | base64` gave `dXNlcjptb2hhbW1lZA==`, and `base64 -d` on it gives back `user:mohammed`. So it is only encoded, not encrypted.

## Part 3: HTTP Basic with two roles

`config/SecurityConfig.java` has:
- Two in-memory users: `admin` / `admin123` (role ADMIN) and `customer` / `customer123` (role CUSTOMER). Passwords have the `{noop}` prefix, which means plain text, for practice only.
- `httpBasic`, CSRF disabled (so POST works), and stateless sessions (no cookie).
- Rules: GET and POST `/feedback` for ADMIN and CUSTOMER, DELETE `/feedback/**` for ADMIN only, DELETE `/customers/**` for ADMIN only (I added this one myself), everything else needs a login.

Results (terminal, `curl -u`):

| Request | User | Status |
|---|---|---|
| POST /customers | admin:admin123 | **201** |
| GET /feedback | no credentials | **401** |
| GET /feedback | admin:wrong | **401** |
| GET /feedback | customer:customer123 | **200** |
| POST /feedback | admin:admin123 | **201** |
| POST /feedback | customer:customer123 | **201** |
| DELETE /feedback/f1 | customer:customer123 | **403** Forbidden |
| DELETE /feedback/f1 | admin:admin123 | **202** (Feedback f1 deleted) |

Now there is no `Set-Cookie` header in the responses, because I made the sessions stateless: the credentials are sent on every request.

## Reading summaries

**Cookie.** A small piece of data the server creates and sends in a `Set-Cookie` header. The browser stores it and sends it back on every later request to the same site in a `Cookie` header. Source: https://developer.mozilla.org/en-US/docs/Web/HTTP/Cookies

**Session.** The server remembers who I am. After login it creates a session in its memory and gives the browser a cookie with only a session id (`JSESSIONID`), not my data. On every request the server uses that id to find my session. Source: https://docs.spring.io/spring-security/reference/servlet/authentication/session-management.html

**Session-based login from first login to later requests.** 1) I send my username and password. 2) The server checks them and creates a session. 3) The server sends `Set-Cookie: JSESSIONID=...`. 4) The browser sends this cookie with every request. 5) The server finds the session and knows who I am. Logout deletes the session.

**Authentication vs authorization.** Authentication answers "who are you?" and a failure is **401 Unauthorized** (no credentials or a wrong password). Authorization answers "what may you do?" and a failure is **403 Forbidden** (I am known, but not allowed). Example from this task: `GET /feedback` with a wrong password is 401, and `customer` calling `DELETE /feedback/f1` is 403. Source: https://docs.spring.io/spring-security/reference/servlet/authorization/index.html

**RBAC (role-based access control).** Permissions are given to roles, and users get roles, instead of giving permissions to each user. It is easier to manage: to change what customers can do, I change one rule for the role. In this task: `ADMIN` can read, create and delete feedback; `CUSTOMER` can only read and create. Sources: https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html and https://en.wikipedia.org/wiki/Role-based_access_control

**HTTP Basic.** The client sends `Authorization: Basic <base64 of username:password>` on every request. It is only Base64, which is encoding and not encryption (I decoded it myself), so it must be used with HTTPS. Sources: https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/basic.html and https://developer.mozilla.org/en-US/docs/Web/HTTP/Authentication

**Basic vs session.** Basic keeps no state on the server: the username and password travel on every request. It is simple, but the password is sent every time and there is no real logout. A session keeps the state on the server and the client only sends a cookie with an id: the password is sent once and logout is possible, but the server must store sessions and cookies need CSRF protection.

**JWT.** A signed token the server gives after login. It has three parts separated by dots: header (algorithm), payload (claims like user and role) and signature. The client sends it in `Authorization: Bearer <token>`. Unlike a session, the server does not store anything: it checks the signature. The payload can be read by anyone, only the signature protects it. Source: https://jwt.io/introduction

**OAuth.** It solves the problem of letting an app access my data on another service without giving it my password. The **resource owner** is me, the **client** is the app that wants access, and the **authorization server** logs me in and gives the client an access token. Source: https://oauth.net/2/

I did not write any JWT or OAuth code.

## Blockers

1. Test compile error after adding the enum:
```
constructor Feedback in class com.example.empapi.model.Feedback cannot be applied to given types;
required: java.lang.String,java.lang.String,int,com.example.empapi.enums.FeedbackType
found:    java.lang.String,java.lang.String,int
```
Fix: I added `FeedbackType.PRAISE` as the fourth argument in `FeedbackServiceTest`.

2. App did not start after I removed the security dependency but left `SecurityConfig.java` in the project:
```
java.lang.NoClassDefFoundError: org/springframework/security/core/userdetails/UserDetailsService
```
Fix: I moved `SecurityConfig.java` out of the project until Part 3 and ran `mvn clean`.

3. `POST` returned 401 with the default security even with the right password. Cause: CSRF protection. Fix: `csrf.disable()` in `SecurityConfig`.

The hardest part was understanding why the POST gave 401 and not 403.