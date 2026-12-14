Part 1 - Enum
I created FeedbackType with PRAISE, COMPLAIN and SUGGESTION. I changed the request, model and response to use the enum instead of String.

Invalid feedback types should return 400 Bad Request with a clear message.

I ran ./mvnw.cmd clean test. All 28 tests passed with no failures or errors.

Part 2 - Default Spring Security
I added the Spring Security dependency in pom.xml. The default username was user, and the password was generated in the terminal.

After signing in, I access /feedbacks. I found the JSESSIONID cookie in Chrome Developer Tools. After deleting it, I was asked to sign in again. 

A cookie is created by the server and stored by the browser. The browser sends it with later requests. A session stores user information on the server. JSESSIONID identifies the session. 

Postman results
- GET without authentication: 401
- GET with correct password: 200
- GET with wrong password: 401
- POST with Basic Auth: 403
  
  
- Part 3 - Basic Auth and Roles
  I created SecurityConfig.java with two in-memory users:
- admin / admin123 - ADMIN
- customer / customer123 - CUSTOMER
  Both roles can view and create feedback. Only ADMIN can delete feedback. I used stateless authentication and disabled CSRF.
  
- Postman results
- POST customer as ADMIN: 201
- GET feedback as ADMIN: 200
- GET feedback as CUSTOMER: 200
- POST feedback as ADMIN: 201
- POST feedback as CUSTOMER: 201
- DELETE feedback as ADMIN: 202
- DELETE feedback as CUSTOMER: 403
- GET without authentication: 401
- GET with wrong password: 401
- DELETE without authentication: 401
  
  
Security Concepts
  Authentication checks who the user is. Authorization checks what the user can do.

RBAC gives permissions based on roles. For example, ADMIN can delete feedback but CUSTOMER cannot.

Basic Auth sends credentials in the Authorization header.

Authorization: Basic YWRtaW46YWRtaW4xMjM=

The decoded value is admin:admin123. Base64 is not encryption, so HTTPS is important.

JWT and OAuth were reading topics only.

No blockers