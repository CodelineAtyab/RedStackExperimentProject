## 1. What is a DTO?
DTO stands for Data Transfer Object. It is a simple Java class used to transfer data between the client and the API.
- **Request DTO:** Receives data from the client.
- **Response DTO:** Sends data back to the client.

## 2. Why Use Separate DTOs?
Request and response DTOs control what the client can send and receive. They also keep the model separate from the API.

## 3. DTOs Created
I created four DTO classes inside the `dto` package:
- CustomerRequest
- CustomerResponse
- FeedbackRequest
- FeedbackResponse

The controllers convert request DTOs into model objects and return response DTOs instead of the models.

## 4. Method Chaining
I used method chaining in `CustomerResponse` and `FeedbackResponse`.
The methods return `this`, so I can set values and return the same object.

## 5. HTTP Status Codes
I used `ResponseEntity` to return the correct status codes:
- **200 OK:** Request completed successfully.
- **201 Created:** Customer or feedback created successfully.
- **404 Not Found:** Customer or feedback does not exist.

## 6. Postman Testing
I tested the following endpoints:

**Customers:**
- POST `/customers` – Create a customer.
- GET `/customers` – Get all customers.
- GET `/customers/c1` – Get a customer by ID.
- GET `/customers/99` – Test a customer that does not exist.

**Feedbacks:**
- POST `/feedbacks` – Create feedback.
- GET `/feedbacks` – Get all feedback.
- GET `/feedbacks/1` – Get feedback by ID.
- GET `/feedbacks/99` – Test feedback that does not exist.
- POST `/feedbacks` with an unknown customer ID – Test the customer check.

## 7. What the Client Can No Longer Send or See
The client cannot send the customer ID when creating a customer because the application generates it. The client also receives only the fields defined in the response DTOs, not the complete model objects.

## 8. Blockers
No blockers.
The hardest part was converting between request DTOs, model objects and response DTOs.

## 9. Sources
- Trainer's example: `desk-api`, commit `43687de`.
- Issue #681 – Object Chaining (Part 1).
- Issue #595 – ResponseEntity and HTTP Status Codes.