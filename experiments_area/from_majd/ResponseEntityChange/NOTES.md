# Issue #709 — ResponseEntity and HTTP Status Codes

## 1. Controllers and Endpoints

All controller methods return `ResponseEntity`.

### CustomerController

| HTTP Method | Endpoint | Description |
|---|---|---|
| GET | `/customers` | Retrieve all customers |
| GET | `/customers/{id}` | Retrieve a customer by ID |
| POST | `/customers` | Register a new customer |

### FeedbackController

| HTTP Method | Endpoint | Description |
|---|---|---|
| GET | `/feedback` | Retrieve all feedback |
| GET | `/feedback/{id}` | Retrieve feedback by ID |
| POST | `/feedback` | Create new feedback |

## 2. HTTP Status Codes

The following `HttpStatus` constants are used:

| Constant | Code | Purpose |
|---|---:|---|
| `HttpStatus.OK` | 200 | Successful GET request |
| `HttpStatus.CREATED` | 201 | Successful POST request |
| `HttpStatus.ACCEPTED` | 202 | Request accepted for processing |
| `HttpStatus.BAD_REQUEST` | 400 | Invalid request body |
| `HttpStatus.NOT_FOUND` | 404 | Requested resource does not exist |

### Implemented behavior

**GET requests**
- Return `HttpStatus.OK` when the requested customer or feedback exists.
- Return `HttpStatus.NOT_FOUND` when the requested ID does not exist.
- GET all returns `HttpStatus.OK`, even when the collection is empty.

**POST requests**
- Return `HttpStatus.CREATED` when a customer or feedback object is successfully created.
- Return `HttpStatus.BAD_REQUEST` when the required field is missing, null, or blank.
- Customer requires a name.
- Feedback requires a message.

## 3. DELETE: 200 vs 202 vs 204

Although DELETE was not implemented in this version, these status codes have different meanings:

- **200 OK:** The deletion has completed successfully, and the server returns a response body, such as a confirmation message.
- **202 Accepted:** The request has been accepted, but the deletion has not necessarily been completed. It may be processed later.
- **204 No Content:** The deletion has completed successfully, and the server has no response body to send.

### Which should be used in a real API?

For a synchronous DELETE operation, 200 is appropriate when returning a confirmation message, while 204 is appropriate when returning no response body.

202 is appropriate when the deletion is asynchronous or has been accepted for later processing.

**Reference:** RFC 9110, Sections 15.3.1, 15.3.3 and 15.3.5.

https://www.rfc-editor.org/rfc/rfc9110.html

## 4. Difference Between 400 and 404

These statuses represent different situations:

- **400 Bad Request:** The request contains invalid information. For example, a customer is submitted without a required name.
- **404 Not Found:** The requested resource cannot be found. For example, a GET request uses an ID that does not belong to an existing customer.

In short:

- Invalid information inside the request body → 400.
- Non-existent resource ID in the URL → 404.

## 5. Postman Testing

The Customer and Feedback GET and POST endpoints were tested using Postman after correcting the controller package placement.

| Controller | Operations | Result |
|---|---|---|
| CustomerController | GET and POST | Tested successfully |
| FeedbackController | GET and POST | Tested successfully |

Expected status codes for the individual scenarios are documented in Section 2.

## 6. Enum Testing — Pending

The invalid enum value test has not yet been completed.

The issue mentions testing a request containing:

```json
{
    "type": "ANGRY"
}
```

The expected behavior is that Spring rejects an invalid enum value during JSON deserialization, before the controller method executes.

This requirement remains pending because enum handling has not yet been implemented in the Feedback model.

## 7. Blockers and Difficulties

### Difficulty encountered

Initially, the CustomerController endpoints returned 404 because the controller was not being discovered by Spring Boot.

The issue was resolved by placing the controller inside the package hierarchy scanned by the main `@SpringBootApplication` class.

The main application package is:

`com.example.Service`

The controller package is:

`com.example.Service.Controller`

After correcting the placement, the endpoints became accessible.

### Remaining work

- Enum handling and invalid enum testing have not been completed.
- PUT and DELETE have not been implemented in this version.

