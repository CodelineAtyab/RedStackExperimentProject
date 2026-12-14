

#Part 1: HTTP Basic Authentication

I tested GET /feedbacks using Postman.

- No credentials: 401 Unauthorized.
- Wrong password: 401 Unauthorized.
- Correct credentials: 200 OK.

Authorization header:Authorization: Basic YWRtaW46YWRtaW4xMjM=

After decoding Base64: admin:admin123


#Browser Testing
When I opened /feedbacks in the browser login appeared. 
After entering the correct credentials the feedback list appeared.


#Part 2: Role-Based Access Control

I created four in-memory users with encoded passwords:

- admin: ADMIN
- maintainer: MAINTAINER
- customer1: CUSTOMER, C001
- customer2: CUSTOMER, C002

I used @EnableMethodSecurity and @PreAuthorize to control access based on roles.

#Feedback Testing

- ADMIN GET: 200 OK.
- MAINTAINER GET: 200 OK.
- CUSTOMER GET: 403 Forbidden.
- ADMIN POST: 201 Created.
- CUSTOMER POST: 201 Created.
- MAINTAINER POST: 403 Forbidden.
- ADMIN DELETE: 202 Accepted.
- CUSTOMER DELETE: 403 Forbidden.
- MAINTAINER DELETE: 403 Forbidden.

#Part 3a: Customer CRUD

ADMIN can manage customers.

- Create customer: 201 Created.
- Read all customers: 200 OK.
- Read one customer: 200 OK.
- Update customer: 200 OK.
- Delete customer: 202 Accepted.

CUSTOMER and MAINTAINER receive 403 Forbidden for all customer CRUD operations.

#Part 3b: Customer Profile

I created GET /customers/profile.

The endpoint does not receive customer ID from the caller. It gets the authenticated username using Authentication and finds the customer ID from the stored username mapping.

Testing results:

- customer1: 200 OK, C001.
- customer2: 200 OK, C002.
- admin: 403 Forbidden.
- maintainer: 403 Forbidden.
- No authentication: 401 Unauthorized.



Authentication checks who the user is using their username and password.

Authorization checks what the authenticated user is allowed to access.

Role-Based Access Control assigns permissions to roles instead of individual users. This makes managing permissions easier.

401 means the credentials are missing or incorrect.

403 means the user is authenticated but does not have permission to access the resource.

#Blockers
no blockers