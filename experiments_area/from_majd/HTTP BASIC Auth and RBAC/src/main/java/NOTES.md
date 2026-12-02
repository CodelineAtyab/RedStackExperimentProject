# NOTES.md

## Part 3: Spring Security – HTTP Basic Authentication

### 1. Authentication vs Authorization

**Authentication** means checking who the user is.

For example, Spring Security checks the username and password:
- Username: `admin`
- Password: `admin123`

**Authorization** means checking what the user is allowed to do.

For example:
- ADMIN can create, view, and delete feedback.
- CUSTOMER can create and view feedback but cannot delete it.

**Source:** https://docs.spring.io/spring-security/reference/servlet/authentication/index.html

### 2. Role-Based Access Control (RBAC)

RBAC means Role-Based Access Control.

It means permissions are given based on a user's role instead of giving every user the same permissions.

In this project, I created two users:

| Username | Password | Role |
|---|---|---|
| admin | admin123 | ADMIN |
| customer | customer123 | CUSTOMER |

The access rules are:

| Endpoint | ADMIN | CUSTOMER |
|---|---|---|
| GET `/feedbacks` | Allowed | Allowed |
| POST `/feedbacks` | Allowed | Allowed |
| DELETE `/feedbacks/{id}` | Allowed | Forbidden |

I used:
- `hasAnyRole("ADMIN", "CUSTOMER")` to allow both roles.
- `hasRole("ADMIN")` to allow only ADMIN.

**Source:** https://docs.spring.io/spring-security/reference/servlet/authorization/architecture.html

### 3. HTTP Basic Authentication

HTTP Basic Authentication is a simple way to send a username and password with an HTTP request.

The browser or Postman sends an `Authorization` header.

Its format is:

`Authorization: Basic <encoded-credentials>`

The username and password are joined with a colon and then encoded using Base64.

For example:

`admin:admin123`

Base64 encoding is **not encryption**. It can be decoded easily, so Basic Authentication should be used over HTTPS in real applications.

In Postman, I selected:
- Authorization
- Basic Auth
- Username and password

Postman automatically created the Authorization header.

**Source:** https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/basic.html

### 4. HTTP Basic Authentication vs Session-Based Authentication

**HTTP Basic Authentication:**
- The client sends the username and password credentials with each request.
- The server checks the credentials for each request.
- It does not require a login session.

**Session-Based Authentication:**
- The user logs in once.
- The server creates a session.
- The client receives a session ID, usually stored in a cookie.
- The client sends the session ID with later requests.

The main difference is that Basic Authentication sends credentials with each request, while session-based authentication uses a session ID after login.

**Source:** https://docs.spring.io/spring-security/reference/servlet/authentication/session-management.html

### 5. JWT (JSON Web Token) – Reading Only

JWT is a token format that can carry information about a user.

A JWT has three parts:

1. **Header:** Contains information about the token type and signing algorithm.
2. **Payload:** Contains claims, such as user information and expiration time.
3. **Signature:** Helps verify that the token has not been changed.

The three parts are separated by dots:

`header.payload.signature`

JWT is commonly used for token-based authentication.

Important: JWT contents are normally encoded, not encrypted. Sensitive information should not be placed in a readable JWT payload.

I only read about JWT for this task. I did not implement it.

**Source:** https://www.rfc-editor.org/rfc/rfc7519

### 6. OAuth 2.0 – Reading Only

OAuth 2.0 is an authorization framework. It allows an application to access resources on behalf of a user without asking the application to store the user's password.

The main actors are:

1. **Resource Owner:** The user who owns the data.
2. **Client:** The application requesting access.
3. **Authorization Server:** The server that authenticates the user and issues access tokens.
4. **Resource Server:** The server that stores the protected resources and accepts valid access tokens.

**What problem does OAuth solve?**

For example, an application may need permission to access some of a user's information from another service.

Instead of sharing the user's password with that application, OAuth allows the user to grant limited access using an access token.

I only read about OAuth 2.0 for this task. I did not implement it.

**Source:** https://www.rfc-editor.org/rfc/rfc6749

### 7. Postman Testing Results

I tested the security rules using Postman and Basic Auth.

| Test | Expected Status | Result |
|---|---:|---|
| ADMIN GET `/feedbacks` | 200 OK | Passed |
| CUSTOMER GET `/feedbacks` | 200 OK | Passed |
| ADMIN POST `/feedbacks` | 201 Created | Passed |
| CUSTOMER POST `/feedbacks` | 201 Created | Passed |
| ADMIN DELETE `/feedbacks/{id}` | 204 No Content | Passed |
| CUSTOMER DELETE `/feedbacks/{id}` | 403 Forbidden | Passed |
| GET without credentials | 401 Unauthorized | Passed |
| GET with wrong password | 401 Unauthorized | Passed |

### 8. What I Learned

- Authentication checks who the user is.
- Authorization checks what the user can do.
- Roles can control access to API endpoints.
- HTTP Basic Authentication sends credentials using the Authorization header.
- Base64 is encoding, not encryption.
- HTTP Basic Authentication and session-based authentication work differently.
- JWT and OAuth are useful concepts for authentication and authorization, but they were only studied, not implemented, in this task.