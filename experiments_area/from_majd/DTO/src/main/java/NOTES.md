# NOTES.md — DTOs & Object Chaining (Part 2)

## What is a DTO?
A DTO (Data Transfer Object) is a plain class used to pass data in and out of REST endpoints without exposing internal domain models directly or mixing API shape with business logic.

## Why Separate Request and Response DTOs?
- **Request DTOs** (`CustomerRequest`, `FeedbackRequest`) control what incoming fields the client is allowed to send (for example, only `name` or `message`).
- **Response DTOs** (`CustomerResponse`, `FeedbackResponse`) control what data goes back to the client—including status/feedback messages and chained setters that return `this`—while keeping internal model structure separate.

## What the Client Can No Longer Send or See
- Clients no longer send a raw domain model object or set server-generated IDs (`UUID`) on creation, and internal model fields/structure are kept separate from the API contract.

## Blockers / What Was Harder Than Expected
- **ClassNotFoundException after package/folder changes:** Running `RestControllersApplication` failed with `ClassNotFoundException` until the package/run configuration and project build were aligned.
- **Matching DTO fields and method names:** Keeping field names (`customerId`, `message`, `messageType`, `feedbackId`, `statusMessage`) and chained setter calls consistent across `CustomerResponse`, `FeedbackResponse`, and the controllers required checking the exact class definitions rather than assuming extra fields like `name`.

## Source
- Issue #682 description and primer, plus hands-on refactoring and Postman testing of `/customers` and `/feedback`.