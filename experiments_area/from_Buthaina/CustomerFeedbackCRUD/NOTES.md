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

### 8. Testing Results

| Test | Result |
|---|---|
| Valid feedback type | 201 Created |
| Invalid feedback type | 400 Bad Request |
| Default browser login | Successful |
| JSESSIONID cookie | Found |
| ADMIN GET | 200 OK |
| CUSTOMER POST | Successful |
| CUSTOMER DELETE | 403 Forbidden |
| ADMIN DELETE | 202 Accepted |
| Wrong password | 401 Unauthorized |
| No authentication | 401 Unauthorized |
| Maven tests | BUILD SUCCESS |
## What I learned
- 200 means the request was successful.
- 201 means a new resource was created.
- 202 means the request was accepted.
- 400 means the request data is invalid.
- 404 means the resource was not found.
## Task #761 – Enum Refactoring and Spring Security

### 0. Enum Refactoring

I created a FeedbackType enum to restrict feedback types to three valid values:

- PRAISE
- COMPLAIN
- SUGGESTION

Using an enum prevents users from submitting unsupported feedback types and improves code consistency.

### 1. Spring Security

I added the Spring Security dependency to pom.xml and created a SecurityConfig class to configure authentication and authorization.

### 2. Authentication and Authorization

Authentication checks who the user is.

Authorization checks what the user is allowed to do.

### 3. Cookies and Sessions

After logging in through the browser, I found the JSESSIONID cookie using the browser developer tools.

JSESSIONID identifies the user's session on the server.

### 4. HTTP Basic Authentication

I used Postman Basic Auth to send a username and password with HTTP requests.

### 5. Role-Based Access Control (RBAC)

I configured two roles:
- ADMIN: Can delete feedback.
- CUSTOMER: Can access authenticated endpoints but cannot delete feedback.
Passwords are encoded using BCryptPasswordEncoder.

### 6. JWT and OAuth – Reading Summary

JWT is a token format that can carry information about an authenticated user.

OAuth 2.0 is an authorization framework that allows 
applications to access protected resources with limited permissions.
Neither JWT nor OAuth was implemented in this task.

### 7. Testing Results:
| Test | Result |
| Valid feedback type | 201 Created |
| Invalid feedback type | 400 Bad Request |
| Default browser login | Successful |
| JSESSIONID cookie | Found |
| ADMIN GET | 200 OK |
| CUSTOMER POST | Successful |
| CUSTOMER DELETE | 403 Forbidden |
| ADMIN DELETE | 202 Accepted |
| Wrong password | 401 Unauthorized |
| No authentication | 401 Unauthorized |
| Maven tests | BUILD SUCCESS |

### 8. Challenges and Solutions

- I received 405 Method Not Allowed when testing DELETE.
- I corrected the URL by including the feedback ID.
- I received 401 Unauthorized when testing an invalid enum.
- I corrected the Basic Auth credentials and received 400 Bad Request.

### 9. Outstanding Checks
- Confirm ADMIN POST and CUSTOMER GET status codes.
- Verify the invalid enum error message.
- The enum changes were not committed separately before the security changes.
