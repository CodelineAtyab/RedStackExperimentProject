# Request and Response DTOs

## What I learned

DTO stands for Data Transfer Object.

- Request DTO receives data from the client.
- Response DTO returns data to the client.

## What I did

- Created two Request DTOs and two Response DTOs.
- Updated CustomerController and FeedbackController.
- Used UUID to generate IDs automatically.
- Used object chaining with `return this`.

The client no longer needs to send an ID when creating a customer or feedback.

## Testing

I tested the APIs using Postman. All tests passed with 200, 201 and 404 status codes.

