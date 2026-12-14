## Postman Testing
I tested the Employee, Customer and Feedback APIs using Postman.
### EmployeeController
| Request | Response |
|---|---|
| GET /employees | 200 OK |
| POST /employees | 201 Created |
| GET /employees/{id} | 200 OK |
| PUT /employees/{id} | 200 OK |
| DELETE /employees/{id} | 202 Accepted |
| DELETE /employees?confirm=true | 202 Accepted |
| POST with empty name | 400 Bad Request |
| GET with unknown ID | 404 Not Found |
### CustomerController
| Request | Response |
|---|---|
| GET /customers | 200 OK |
| POST /customers | 201 Created |
| GET /customers/{id} | 200 OK |
| PUT /customers/{id} | 200 OK |
| DELETE /customers/{id} | 202 Accepted |
| GET /customers/{id}/feedback | 200 OK |
| POST with empty name | 400 Bad Request |
| GET with unknown ID | 404 Not Found |

### FeedbackController

| Request | Response |
|---|---|
| GET /feedback | 200 OK |
| POST /feedback | 201 Created |
| GET /feedback/{id} | 200 OK |
| PUT /feedback/{id} | 200 OK |
| DELETE /feedback/{id} | 202 Accepted |
| POST with empty message | 400 Bad Request |
| POST with invalid customer ID | 400 Bad Request |
| GET with unknown ID | 404 Not Found |

## What I learned
- 200 means the request was successful.
- 201 means a new resource was created.
- 202 means the request was accepted.
- 400 means the request data is invalid.
- 404 means the resource was not found.
## Task #710 – Request Headers

I updated the Feedback API to get the customer ID from the `X-Customer-Id` header instead of the request body.

### Postman Testing

| Test | Result |
|---|---|
| Valid customer ID | 201 Created |
| Missing header | 400 Bad Request |
| Empty header | 400 Bad Request |
| Invalid customer ID | 400 Bad Request |
| Empty comment | 400 Bad Request |
| Missing feedback type | 400 Bad Request |
| Lowercase header | 201 Created |
| Different IDs in header and body | 201 Created |

### Automatic Headers

- Content-Type: Type of data.
- Content-Length: Size of data.
- Host: Server address.

### What I Learned

- How to use `@RequestHeader`.
- The difference between headers and body.
- Header names are case-insensitive.
- Spring returns 400 when a required header is missing.
- The customer ID is taken from the header.

### Challenges

Understanding how to read and validate headers.

### Evidence

All testing screenshots are saved in the `Screenshots` folder.

