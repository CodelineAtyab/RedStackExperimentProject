# Notes - Reading Customer ID from Request Header (`X-Customer-Id`)

## 1. Three Headers Postman Sends Automatically
When sending a request in Postman, opening the **Headers** tab (including hidden/auto-generated headers) shows headers Postman adds by itself, such as:
- `Content-Type: application/json` (added automatically when sending raw JSON)
- `User-Agent: PostmanRuntime/...`
- `Accept: */*`
- (Also `Host`, `Accept-Encoding: gzip, deflate, br`, `Connection: keep-alive`)

## 2. How to Read a Request Header in Spring
In Spring MVC, a controller method can read an HTTP request header by adding the `@RequestHeader` annotation to a method parameter. For example:
```java
@RequestHeader(value = "X-Customer-Id", required = false) String customerId
```
Spring extracts the value of the `X-Customer-Id` header from the incoming HTTP request and binds it to the `customerId` parameter, just like `@PathVariable` binds values from the URL path and `@RequestBody` binds values from the JSON body.

- Source: [Spring Framework Docs - @RequestHeader](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-methods/requestheader.html)

## 3. Case Sensitivity Test (`x-customer-id` in lowercase)
When sending `x-customer-id` in lowercase instead of `X-Customer-Id`, the request **still succeeded with `201 Created`** and linked the feedback to the customer. HTTP header names are case-insensitive per the HTTP specification, and Spring's `@RequestHeader` matches header names case-insensitively.

## 4. Default Spring Behavior vs Custom Check for Missing Header
- **Before (`required = true`, the default):** When `X-Customer-Id` was missing, Spring intercepted the request before entering `registerFeedback` (`MissingRequestHeaderException`) and returned `400 Bad Request` with Spring's default error JSON body:
  ```json
  {
    "timestamp": "...",
    "status": 400,
    "error": "Bad Request",
    "path": "/feedbacks"
  }
  ```
- **After (`required = false`):** By setting `@RequestHeader(value = "X-Customer-Id", required = false) String customerId`, Spring passes `null` when the header is omitted. Then our own `if (customerId == null || customerId.isBlank())` check runs and returns `400 Bad Request` with our custom `FeedbackResponse` message `"X-Customer-Id header is required"` (which also handles blank headers).

## 5. Extra Observation (Customer ID in Body vs Header)
When sending a valid `X-Customer-Id` header (e.g., `c1`) along with a different customer id in the JSON body (e.g., `"customerId": "c2"` or `"belongsToId": "c2"`), the created feedback is linked to **`c1` (the header value)**.
**Why:** `FeedbackRequest` no longer has a customer id field (`message` only), and `registerFeedback` only reads the customer id from `@RequestHeader("X-Customer-Id")`. Jackson ignores unknown fields in the JSON body by default, so the extra body field has no effect.

## 6. Blockers / What Was Harder Than Expected
No blockers.
One thing that was harder than expected: `updateFeedback` (`PUT /feedback/{id}`) also shared the `FeedbackRequest` DTO and previously read `request.customerId`, so removing `customerId` from `FeedbackRequest` would have broken compilation unless `updateFeedback` was adjusted to keep the existing `foundFeedback.customerId` instead of reading it from `FeedbackRequest`.


---

# Notes - FeedbackType Enum & Default Spring Security (Part 1 & Part 2)

## 1. Part 2: Default Spring Security Behaviour Test
After adding `spring-boot-starter-security` to `pom.xml` (with no custom `SecurityConfig` yet) and starting the app on port `8081`:
- **Console output:** Spring printed a generated password for the default user `user`:
  `Using generated security password: f9397cbb-62b5-4c3d-a660-dc90d1f84dea`
- **Browser-like request (`Accept: text/html`) before login:** Calling `GET http://localhost:8081/feedbacks` (or `http://localhost:8081/` for `index.html`) returned **`302 Found`** with `Location: http://localhost:8081/login` (the default Spring Security login form) and set a session cookie:
  `Set-Cookie: JSESSIONID=...; Path=/; HttpOnly`
  After logging in with `user` and the generated password, opening `/feedbacks` returned `200 OK` with `[]` while the `JSESSIONID` cookie remained stored in the browser. Removing the cookie (or logging out via `/logout`) invalidates the session and redirects back to `/login`.
- **Postman / API request (`Accept: */*`) without credentials:** `GET http://localhost:8081/feedbacks` returned **`401 Unauthorized`** with `WWW-Authenticate: Basic realm="Realm", charset="UTF-8"`.
- **Postman / API request with Basic Auth (`user` + generated password):**
  - `GET http://localhost:8081/feedbacks` returned **`200 OK`** (`[]`).
  - `POST http://localhost:8081/feedbacks` without a CSRF token was rejected (returns **`403 Forbidden`** when authenticated via session cookie, or **`401 Unauthorized`** with Basic Auth before `CsrfFilter` sees an authenticated session) because Spring Security's CSRF protection is enabled by default for state-changing requests (`POST`, `PUT`, `DELETE`).

## 2. Cookies and Sessions
- **Cookie:** A small piece of key-value data created by the server (via the `Set-Cookie` HTTP response header), stored by the browser, and automatically sent back to the same server on subsequent requests (via the `Cookie` HTTP request header).
- **Session:** Server-side state (stored in server memory or a session store) that tracks an authenticated user across multiple HTTP requests, since HTTP itself is stateless. The `JSESSIONID` cookie only holds the opaque session ID—not the user's password or full profile—so the server can look up the matching session on each request.
- **Session-based auth flow:** On first login (`POST /login`), the server verifies credentials, creates a session in memory with the user's `SecurityContext`, and sends `Set-Cookie: JSESSIONID=...`. On later requests, the browser sends `Cookie: JSESSIONID=...`, and the server restores the authenticated user from that session.
- **Sources:**
  - [MDN Web Docs - Using HTTP cookies](https://developer.mozilla.org/en-US/docs/Web/HTTP/Guides/Cookies)
  - [Spring Security Reference - Servlet Architecture & Session Management](https://docs.spring.io/spring-security/reference/servlet/authentication/session-management.html)

## 3. Blockers / What Was Harder Than Expected
No blockers.
One thing that was harder than expected: CSRF protection is enabled by default in Spring Security, so `POST` requests fail without a CSRF token even after authenticating. Also, handling invalid enum values (like `"banana"`) cleanly required an `@ExceptionHandler(HttpMessageNotReadableException.class)` so Jackson's enum deserialization error returns a clear `400 Bad Request` JSON body instead of a generic error.
