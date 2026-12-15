# NOTES - #710 Customer id in a request header

Project: EmpAPI (Spring Boot, Maven, data in memory)
Author: Mohammed Alsiyabi
Related tickets: #682 (DTOs) and #709 (status codes)

## 1. What I changed

- `FeedbackRequest` now has only `text` and `rating`. The customer id field is removed. (In my project `text` is the comment and `rating` is the second field.)
- `FeedbackResponse` is not changed. It still returns `customerId`.
- In `FeedbackController.addFeedback` the customer id is now read from the header `X-Customer-Id`. `text` and `rating` are read from the body. The customer id is not read from the body anywhere in this method.
- The header is used to find the customer and to create the feedback.
- My endpoint path is `/feedback` (not `/feedbacks`).

The order of the checks in the POST method:
1. Header missing or blank -> 400 `X-Customer-Id header is required`
2. `text` blank or `rating` missing -> 400
3. Customer from the header does not exist -> 400 `customer <id> does not exist`
4. Everything OK -> 201 with the created feedback

## 2. Three headers Postman sends by itself

1. `Host`
2. `User-Agent`
3. `Postman-Token`

(Others I saw in the hidden headers: `Accept`, `Accept-Encoding`, `Connection`, `Content-Length`, `Content-Type`.)

## 3. How I read a header in Spring 

I put `@RequestHeader` before a method parameter and give it the header name. Spring takes the value of that header from the request and puts it in the parameter. It works like `@PathVariable` (value from the URL) and `@RequestBody` (value from the body), but the value comes from the headers.

```java
@RequestHeader(value = "X-Customer-Id", required = false) String customerId
```

If the parameter type is not `String`, Spring converts the value automatically. `required` decides who answers when the header is missing: with `required = true` (the default) Spring answers by itself, and with `required = false` the value is `null` and my own code answers.

Source: Spring Framework reference, `@RequestHeader`
https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-methods/requestheader.html

## 4. Header name in lowercase

I sent `x-customer-id: c1` (all lowercase). The result was **201 Created** and the feedback was linked to `c1`. So header names are **not case-sensitive**. This is the rule in HTTP: header field names are case-insensitive (RFC 9110, section 5.1).

## 5. What Spring returns by itself when the header is missing

First I used the header as required (the default), like this:

```java
@RequestHeader("X-Customer-Id") String customerId
```

I sent the POST without the header. Spring answered by itself, before my method ran:

- Status: **400 Bad Request**
- Body (Spring's default error, no useful message):

```
{"timestamp":"2026-11-30T11:34:12.371+00:00","status":400,"error":"Bad Request","path":"/feedback"}
```

To give my own message I changed the parameter to `required = false`. Now a missing header gives `null` in my method, and I check it with `if (customerId == null || customerId.isBlank())` and return 400 with the message `X-Customer-Id header is required`. This also covers a blank header, which `required = true` alone does not catch.

## 6. Extra observation (header and body with different customer ids)

I sent the header `X-Customer-Id: c1` and the body `{"customerId":"c2","text":"Which customer?","rating":3}`.

Result: **201 Created** and the feedback was linked to **c1** (the header customer). `GET /feedback` showed `"customerId":"c1"` for it.

Why: my method takes the customer id only from the header. `FeedbackRequest` has no customer id field anymore, so the `customerId` in the body has nowhere to go and Spring ignores it. The header wins.

## 7. Testing results (terminal, curl)

I created two customers first: `c1` (Sara) and `c2` (Noor). Every POST below was sent with the header shown.

| Request | Header sent | Body | Status | Message |
|---|---|---|---|---|
| POST /feedback | `X-Customer-Id: c1` | `{"text":"Great","rating":5}` | **201** | Created (id f1, customerId c1) |
| POST /feedback | (no header) | `{"text":"Great","rating":5}` | **400** | X-Customer-Id header is required |
| POST /feedback | `X-Customer-Id:` (blank) | `{"text":"Great","rating":5}` | **400** | X-Customer-Id header is required |
| POST /feedback | `X-Customer-Id: nope` | `{"text":"Great","rating":5}` | **400** | customer nope does not exist |
| POST /feedback | `X-Customer-Id: c1` | `{"text":"","rating":5}` | **400** | text is required |
| POST /feedback | `X-Customer-Id: c1` | `{"text":"Great"}` | **400** | rating is required |
| POST /feedback | `x-customer-id: c1` (lowercase) | `{"text":"Lowercase","rating":4}` | **201** | Created (id f2, customerId c1) |
| POST /feedback | `X-Customer-Id: c1` | `{"customerId":"c2","text":"Which customer?","rating":3}` | **201** | Created (id f3, customerId c1) |
| GET /feedback | - | - | **200** | list with f1, f2, f3, all with the right customerId |

Example of the terminal output (missing header):

```
HTTP/1.1 400
Content-Type: application/json

{"id":null,"customerId":null,"text":null,"rating":0,"message":"X-Customer-Id header is required"}
```

I got 201 for a valid request, 400 for a missing header, 400 for an unknown customer id and 400 for a bad body. I saw no 500 error.
