DTOs (Data Transfer Objects)

What is a DTO?

A DTO means Data Transfer Object. It is a simple Java class used to transfer data between 
the client and the server.

It contains fields, constructors, getters, and setters. It does not contain business logic.

Why are Request and Response DTOs separate?

Request DTOs and Response DTOs are kept separate because they have different purposes.

Request DTO: Receives information from the client. 
For example, CustomerRequest receives the customer's name.

Response DTO: Sends information back to the client. 
For example, CustomerResponse sends the customer ID, name, and a success message.

Keeping them separate gives us more control over what the client can send and what the server returns. It also helps protect internal model data and makes the API easier to maintain.
## Postman Testing

### Customer
- POST /customers - 201 Created
- GET /customers - 200 OK

### Feedback
- POST /feedback - 201 Created
- GET /feedback - 200 OK
- GET /feedback/1 - 200 OK