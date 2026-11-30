
Updated CustomerController and FeedbackController to use ResponseEntity with the correct HTTP status codes (200, 201, 202, 400, 404).
Added validation for missing or blank fields and checked customer and feedback IDs before updating or deleting.
Tested the endpoints in Postman for success and error cases. DELETE uses 202 Accepted as the team convention.

No Blockers....