# NOTES.md: Request and Response DTOs (Part 2, builds on #681)

## What is a DTO?

A DTO (Data Transfer Object) is a plain class that only carries data between
the client and my API. It has fields and a constructor, but no logic. It is not
my internal model. It is just the shape of the JSON that goes in or comes out.

## Why request and response are kept separate

- **Request DTO** (`CustomerRequest`, `FeedbackRequest`): used in `@RequestBody`.
  It only contains the fields the client is allowed to send, for example `name`
  or `customerId` and `text`.
- **Response DTO** (`CustomerResponse`, `FeedbackResponse`): what I return. It
  only contains the fields the client is allowed to see, plus a `message`.

They are separate because the client can send and receive different things.
The client should not control fields like `id` (the server generates it), but
it should see the `id` in the response. If I used one class for both, I could
not control this. Keeping the model apart from the API also means I can change
my model later without breaking the JSON the client uses.


## One thing the client can no longer send or see

The client can no longer send an `id`. When I POST
`{"id":"hacked","name":"Omar"}` to `/customers`, the `id` is ignored because
`CustomerRequest` has no `id` field, and the server returns its own id (`c2`).

## Source I used
https://medium.com/@roshanfarakate/understanding-dtos-in-spring-boot-a-comprehensive-guide-20e2b8101ee6