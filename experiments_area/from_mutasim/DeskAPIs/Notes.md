# #761 — Enum Refactor and Spring Security

PR: [#851](https://github.com/CodelineAtyab/RedStackExperimentProject/pull/851)

## Run the Application

Run the tests:

```bash
mvn clean test
```

Start the application:

```bash
mvn spring-boot:run
```

Base URL: `http://localhost:8080`

## Authentication

In Postman, select **Authorization → Basic Auth**.

| Role | Username | Password |
|---|---|---|
| ADMIN | admin | admin123 |
| CUSTOMER | customer | customer123 |

These credentials are for practice only.

## Role Permissions

| Request | ADMIN | CUSTOMER |
|---|---|---|
| GET /feedbacks | Allowed | Allowed |
| POST /feedbacks | Allowed | Allowed |
| DELETE /feedbacks/{id} | Allowed | Forbidden |
| DELETE /feedbacks | Allowed | Forbidden |

## Postman Testing

### 1. POST /customers — 201 Created

Authorization: ADMIN

Request:

```json
{
    "name": "Ahmed"
}
```

Expected response:

```json
{
    "id": "c1",
    "name": "Ahmed",
    "message": "Customer created",
    "messageType": "Success"
}
```

### 2. POST /feedbacks — 201 Created

Authorization: ADMIN or CUSTOMER

Headers:

| Key | Value |
|---|---|
| X-Customer-Id | c1 |
| Content-Type | application/json |

Request:

Request:
```json
{
    "comment": "Excellent service",
    "type": "PRAISE"
}
```

Expected response:

```json
{
    "id": "f1",
    "customerId": "c1",
    "comment": "Excellent service",
    "type": "PRAISE",
    "message": "Feedback created",
    "messageType": "Success"
}
```

### 3. Invalid Feedback Type — 400 Bad Request

Authorization: ADMIN

Header: `X-Customer-Id: c1`

Request:

```json
{
    "comment": "Bad service",
    "type": "ANGRY"
}
```

Spring Boot should reject this request because ANGRY is not a valid enum value.

### 4. Security Tests

| Method | Endpoint | Authorization | Expected Status |
|---|---|---|---|
| GET | /feedbacks | ADMIN | 200 |
| GET | /feedbacks | CUSTOMER | 200 |
| POST | /feedbacks | ADMIN | 201 |
| POST | /feedbacks | CUSTOMER | 201 |
| GET | /feedbacks | No Auth | 401 |
| GET | /feedbacks | Wrong password | 401 |
| DELETE | /feedbacks/f1 | CUSTOMER | 403 |
| DELETE | /feedbacks/f1 | ADMIN | 202 |

POST requests require a valid customer ID header and body.

## Default Spring Security

Before adding `SecurityConfig`, Spring Security provides a default login page, a username called `user` and a generated password in the console.

| Test | Expected Result |
|---|---|
| Browser before login | Default login page |
| Browser after login | Access granted |
| Session cookie | JSESSIONID |
| Postman without credentials | 401 |
| Postman with correct credentials | 200 |
| POST without CSRF token | 403 |


## Status
- Enum refactoring implemented.
- Previous #710 functionality preserved.
- HTTP Basic authentication implemented.
- ADMIN and CUSTOMER roles implemented.
- Final Maven test results and Postman Verified.
