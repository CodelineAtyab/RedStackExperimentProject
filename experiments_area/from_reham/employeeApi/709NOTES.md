# Controller Status Codes – Issue #709

## 1. Controller Methods

### CustomerController
- GET `/customers`
- GET `/customers/{id}`
- POST `/customers`
- PUT `/customers/{id}`
- DELETE `/customers/{id}`
- GET `/customers/{id}/feedback`

### EmployeeController
- GET `/employees`
- GET `/employees/{id}`
- POST `/employees`
- PUT `/employees/{id}`
- DELETE `/employees/{id}`
- DELETE `/employees?confirm=true`

### FeedbackController
- GET `/feedback`
- GET `/feedback/{id}`
- POST `/feedback`
- PUT `/feedback/{id}`
- DELETE `/feedback/{id}`

## 2. Status Codes
- 200: Request successful.
- 201: New item created.
- 202: Delete request accepted.
- 400: Missing or incorrect information.
- 404: Item not found.

## 3. Testing
Postman test results and screenshots are attached.

## 4. DELETE Status Codes
- 200: Deleted and returns a message.
- 202: Request accepted.
- 204: Deleted without a response body.


## 5. Other Observations
- 400 is for incorrect request information.
- 404 is for an ID that does not exist.
- An invalid enum value like `"ANGRY"` gives 400 because Spring cannot convert it to the expected enum.

## 6. Blockers
I had some problems with return types and status codes. I fixed them during testing.
