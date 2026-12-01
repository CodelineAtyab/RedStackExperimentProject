# Service Unit Tests – Ticket #708

## EmployeeService
- Tests written: 8
- Tested adding, getting all employees, getting one employee, updating, deleting, and deleting all employees.
- Unknown ID cases were also tested.

## CustomerService
- Tests written: 9
- Tested adding, getting all customers, getting one customer, updating, deleting, and checking if a customer exists.
- Unknown ID cases were also tested.

## FeedbackService
- Tests written: 5
- Tested getting all feedback, getting feedback by ID, deleting feedback, getting feedback by customer ID, and deleting feedback by customer ID.
- Skipped `addFeedback()` and `updateFeedback()` because they depend on `CustomerService`.
- The tests use `new FeedbackService()`, so Spring does not inject `CustomerService`.

## Bugs or surprises
- The `Customer` class has a private no-argument constructor. Tests use its public constructor instead.

## Blockers
- No blockers.