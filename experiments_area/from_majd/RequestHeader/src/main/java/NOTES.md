# Request Header – Learning Notes

## 1. What does `@RequestHeader` do?

`@RequestHeader` is a Spring annotation that allows a controller method to read a value from an HTTP request header.

In this task, I used:

```java
@RequestHeader(value = "X-Customer-Id", required = false) String customerId
```

This reads the customer ID from the `X-Customer-Id` header and stores it in the `customerId` variable.

I used `required = false` so that Spring would allow the request to reach my controller even when the header is missing. This lets my own `if` statement return the custom error message.

Official Spring documentation:
https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-methods/requestheader.html

## 2. Postman automatic headers

Three automatic headers observed in Postman:

- [Fill in the first automatic header]
- [Fill in the second automatic header]
- [Fill in the third automatic header]

## 3. Header names and lowercase letters

HTTP header names are case-insensitive.

I tested both `X-Customer-Id` and `x-customer-id`.

Both worked successfully, and the POST request returned `201 Created`.

## 4. Missing required header: Spring default vs. custom check

If `@RequestHeader` uses its default `required = true`, Spring handles a missing header before the controller method runs. It returns a `400 Bad Request` response.

In my implementation, I used `required = false` so I could check for a missing or blank header myself.

My controller returns:

- Status: `400 Bad Request`
- Message: `X-Customer-Id header is required`

The Spring default response body observed during testing:

[Fill in the response observed when testing with required = true.]

## 5. Customer ID in the header vs. request body

The request DTO contains only:

- `comment`
- `type`

The customer ID is read from the request header, not from the JSON body.

I tested sending a fake `belongsToId` in the JSON body while sending a real customer ID in the header.

The created feedback used the customer ID from the header. The fake body value did not override it.

## 6. Postman tests

| Test | Expected result | Result |
|---|---|---|
| Valid POST | 201 Created | Passed |
| GET all feedbacks | 200 OK | Passed |
| Missing header | 400 Bad Request | Passed |
| Blank header | 400 Bad Request | Passed |
| Unknown customer ID | 400 Bad Request | Passed |
| Missing comment | 400 Bad Request | Passed |
| Blank comment | 400 Bad Request | Passed |
| Missing type | 400 Bad Request | Passed |
| Lowercase header name | Accepted | Passed |
| Body ID vs. header ID | Header ID is used | Passed |

## 7. Learning reflection

The hardest part was understanding how to read a request header and distinguish it from data sent in the JSON body.

I learned how `@RequestHeader` works, how to handle missing and blank headers, and how to verify that the customer ID comes from the header.