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
