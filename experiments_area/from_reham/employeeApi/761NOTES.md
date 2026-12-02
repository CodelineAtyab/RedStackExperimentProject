# Issue #761 – Enum and Spring Security

## 1. Enum

- Enum is used when we have a fixed list of values.
- I created `FeedbackType`.
- It has three values: PRAISE, COMPLAIN and SUGGESTION.
- I changed the feedback type from String to Enum.
- Invalid values return 400 Bad Request.

## 2. Spring Security

- Spring Security protects our application.
- It checks who is trying to access the API.
- It can also control what each user can do.

## 3. Authentication

- Authentication means checking the user's identity.
- It checks the username and password.
- If the login details are wrong, access is rejected.

## 4. Authorization

- Authorization means checking what the user is allowed to do.
- Admin can delete feedback.
- Customer can view and add feedback.
- Customer cannot delete feedback.

## 5. Basic Authentication

- Basic Auth sends the username and password with each request.
- In Postman, we can select Basic Auth and enter the login details.

## 6. Cookies and Sessions

- A cookie stores small information in the browser.
- A session remembers the user's login on the server.
- JSESSIONID is a cookie used to identify a session.
- It helps the server recognize a logged-in user.

## 7. Roles

I created two users:

- admin / admin123
- customer / customer123

They have different permissions.

## 8. JWT

- JWT means JSON Web Token.
- It is a token used to identify an authenticated user.
- The client sends the token with requests.
- The server checks the token.

## 9. OAuth

- OAuth 2.0 allows an application to access resources with permission.
- It is commonly used when applications need to access another service.

## 10. Postman Testing

- GET without credentials: 401.
- GET with wrong password: 401.
- GET with admin: 200.
- GET with customer: 200.
- POST with admin: 201.
- POST with customer: 201.
- DELETE with admin: 202.
- DELETE with customer: 403.

## 11. What I learned
s
- How to use enums.
- How to add Spring Security.
- The difference between authentication and authorization.
- How to use Basic Auth in Postman.
- How roles control access to API endpoints.

