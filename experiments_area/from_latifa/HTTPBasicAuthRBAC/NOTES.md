## HTTP Basic Auth and RBAC

I created four users with three roles: ADMIN, CUSTOMER and MAINTAINER. I used BCrypt to store encoded passwords.

- ADMIN can manage customers and feedback.
- MAINTAINER can read feedback.
- CUSTOMER can add feedback and view their own profile.

Authentication checks who the user is. Authorization checks what the user can do.

- 401: Missing or wrong credentials.
- 403: The user does not have permission.


## Customer Profile

I used a HashMap to link usernames to customer IDs.

The profile gets the username from Authentication without asking for a customer ID.

- customer1 → C001
- customer2 → C002
- Admin accessing the profile → 403

## Postman Tests

### 1. Authentication
- No authentication → 401 Unauthorized
- Wrong password → 401 Unauthorized
- Correct credentials → 200 OK

### 2. Customer CRUD

**ADMIN:**
- GET all customers → 200 OK
- GET customer by ID → 200 OK
- POST customer → 201 Created
- PUT customer → 200 OK
- DELETE customer → 202 Accepted

**CUSTOMER and MAINTAINER:**
- All customer CRUD operations → 403 Forbidden

### 3. Feedback

**GET /feedbacks**
- ADMIN → 200 OK
- MAINTAINER → 200 OK
- CUSTOMER → 403 Forbidden

**POST /feedbacks**
- ADMIN → 201 Created
- CUSTOMER → 201 Created
- MAINTAINER → 403 Forbidden

**DELETE /feedbacks/{id}**
- ADMIN → 202 Accepted
- CUSTOMER → 403 Forbidden
- MAINTAINER → 403 Forbidden

### 4. Customer Profile

**GET /customers/profile**
- customer1 → 200 OK (C001)
- customer2 → 200 OK (C002)
- ADMIN → 403 Forbidden
- MAINTAINER → 403 Forbidden

Both customers receive their own profiles without sending a customer ID.

## Basic Auth

The Basic Auth header uses Base64, which is not encryption. HTTPS is needed to protect credentials.

Decoded header: admin:admin123

The browser remembers Basic Auth credentials, which makes logging out difficult.

## Sources

- https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/basic.html
- https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html

## Blockers

I had an incorrect Authentication import, which caused the error:

`Cannot resolve method 'getName' in 'Authentication'`

I fixed it by importing Authentication from Spring Security.