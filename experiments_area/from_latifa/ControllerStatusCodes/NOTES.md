### CustomerController
- GET `/customers` – Get all customers
- GET `/customers/{id}` – Get customer by ID
- POST `/customers` – Add a customer
- PUT `/customers/{id}` – Update a customer
- DELETE `/customers/{id}` – Delete a customer
- DELETE `/customers` – Delete all customers

### FeedbackController
- GET `/feedbacks` – Get all feedback
- GET `/feedbacks/{id}` – Get feedback by ID
- POST `/feedbacks` – Add feedback
- PUT `/feedbacks/{id}` – Update feedback
- DELETE `/feedbacks/{id}` – Delete feedback
- DELETE `/feedbacks` – Delete all feedback

## HTTP Status Codes

- **200 OK:** Used when GET or update works successfully.
- **201 Created:** Used when a new customer or feedback is created.
- **202 Accepted:** Used when a delete request is accepted.
- **400 Bad Request:** Used when required information is missing or the customer ID in the request body does not exist.
- **404 Not Found:** Used when the ID in the URL does not exist.

## 202 vs 200 vs 204
For this task, I used 202 for DELETE as requested.
In a real API, I would choose 204 No Content when the deletion is completed successfully and there is no response body. 
I would use 200 OK if I wanted to return a message with the response.

Source: https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status

## 400 vs 404
400 means something is wrong with the request, such as missing information or an incorrect customer ID in the body.
404 means the customer or feedback ID in the URL does not exist.

## Invalid Feedback Type
I tested `"type": "ANGRY"`.
Spring returned 400 Bad Request because ANGRY is not included in the FeedbackType enum. The request was rejected before reaching the controller method.

## Testing
I tested the customer and feedback endpoints in Postman, including successful requests and error cases.

## Blockers
No blockers.

