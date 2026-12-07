# Task 550 - Customers and Feedback CRUD API

## Project

I continued working on my Employees CRUD project from task 549. I added Customer and Feedback classes and controllers.

I used ArrayList to store the data.

## My Decisions

- If the ID is not found, I return 404 with an error message.
- If the customerId does not exist, the feedback will not be added or updated.
- When I delete a customer, I also delete the feedback related to that customer.
- If a required ID is missing when adding data, I return 400.

## Code

I reused my previous Employees CRUD project and followed the trainer's Customer API example.

I used the same CRUD logic for customers and feedback. I also received help with the code and debugging.

## Blockers

I faced some problems while working on this task:

- Error 500 when adding feedback.
- Extra curly brackets in the controllers.
- Port 8080 was already in use.

I added null checks and corrected the brackets. I still need to restart the server and test again.

## What was difficult?

The difficult part for me was connecting feedback to customers using customerId and deleting the related feedback when deleting a customer.

## Testing

I tested the main CRUD operations using Postman.

Final testing is not completed yet.

## Employees API

The Employees API is available in the same project under the com.redstack.employees package.
## Testing

I tested the APIs using Postman.

| Test | Status |
|---|---|
| Create customer | 201 |
| Create feedback | 201 |
| Create feedback with wrong customerId | 404 |
| Get customer feedback | 200 |
| Update customer | 200 |
| Update feedback | 200 |
| Update feedback with wrong customerId | 404 |
| Delete feedback | 200 |
| Delete customer | 200 |
| Cascade deletion | Passed |
| Get all customers | 200 |
| Get all feedback | 200 |
| Update and delete missing IDs | 404 |

I also tested the Employees API from task 549, and the tested endpoints are still working.

#blockers:
I fixed the errors and restarted the server successfully. There are no current blockers.