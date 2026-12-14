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
