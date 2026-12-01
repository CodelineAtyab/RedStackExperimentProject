Data Transfer Objects (DTO)
A DTO is a simple class used to transfer data between the client and the API.

A request DTO defines what the client can send, while a response DTO defines what the client can receive. This keeps the internal model separate from the API.

The client cannot assign an ID when creating a customer or feedback because the server generates it.

return this; allows method chaining in the response DTO.
Source
Trainer's CustomerResponse example (commit 43687de) and Part 1 (#681).

# Task #708 — Service Unit Tests

- CustomerServiceTest: 13 tests.
- FeedbackServiceTest: 12 tests.
