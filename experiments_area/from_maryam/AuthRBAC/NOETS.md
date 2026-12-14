Browser Authentication Test:
1. Opened url in Chrome.
2. Browser displayed a Basic Authentication login popup.
3. Entered admin credentials.
4. Successfully accessed the endpoint.

Authorization Header – Base64 Decoded: 
Authorization Header: Basic Y3VzdG9tZXIxOmN1c3RvbWVyMTIzCg
Decoded Value: customer1:customer123


Is Basic Authentication Encrypted?
Basic Authentication is not encrypted. It uses Base64 to encode the username(customer) and password (customer123).
Base64 is not secure, so someone can anyone see the credentials if HTTPS is not used.

Authentication vs Authorization:

Authentication is the process of verifying the identity of a user, service, or device before allowing access to protected resources.
It answers the question: Who are you?

Authorization determines which resources and operations an authenticated user or service is permitted to access.
It answers the question: What are you allowed to do?


Source: https://www.geeksforgeeks.org/computer-networks/difference-between-authentication-and-authorization/

Role-Based Access Control (RBAC)
restricts network access based on a person's role within an organization and has become one of the main methods for advanced access control. 
The roles in RBAC refer to the levels of access that employees have to the network.
in another world : controls network access based on each employee's role in the organization. Each role has different access permissions

Source:https://www.fortra.com/blog/what-role-based-access-control-rbac-examples-benefits-and-more

The application uses three roles:
ADMIN: Can manage customers and has full access to the permitted feedback operations.
MAINTAINER: Can view feedback.
CUSTOMER: Can create feedback and access their own profile.

Difference Between 401 and 403:
401 Unauthorized error means >> tells the client that the request had no valid authentication credentials. 
The server is not refusing the action — it simply can’t establish an identity to evaluate.

403 Forbidden error means >> says authentication succeeded — the server knows the caller’s identity — but the identity doesn’t have permission for this resource or action. 
Re-authenticating with the same account cannot fix it.

Source: https://www.authgear.com/post/http-401-vs-403/


User Without a Customer ID:
If an authenticated user does not have a customer ID mapping, the application cannot retrieve a customer profile.
so it must have the customer id 
.............................................................................................................................
Part 2: customer profile testing with three different users.
admin >> ADMIN >> 200 OK >> ADMIN can access all feedbacks.
maintainer >> MAINTAINER >> 200 OK >> MAINTAINER can access all feedbacks.
customer1 >> CUSTOMER >> 403 Forbidden >> CUSTOMER cannot access all feedbacks.
All three tests passed successfully.


Part 3: Postman Testing Results
GET >> /feedbacks >> No Auth >> 401 Unauthorized.
GET >> /feedbacks >> customer1 / wrong123 >> 401 Unauthorized.
GET >> /customers >> customer1 / customer123 >> 403 Forbidden.
GET >> /feedbacks >> maintainer / maintainer123 >> 200 OK.
POST >> /feedbacks >> customer1 / customer123 >> 201 Created.
DELETE >> /feedbacks/1 >> customer1 / customer123 >> 403 Forbidden.
DELETE >> /feedbacks/1 >> admin / admin123 >> 202 Accepted.
GET >> /customers/profile >> customer1 / customer123 >> 200 OK (C001).
GET >> /customers/profile >> customer2 / customer456 >> 200 OK (C002).
GET >> /customers/profile >> admin / admin123 >> 403 Forbidden.

.....................................................................................................................................

The most challenging part was connecting the authenticated username to the correct customer ID and ensuring that each customer could only access their own profile.