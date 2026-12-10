
#CustomerController
- GET /customers
- GET /customers/id
- POST /customers
- PUT /customers/{id
- DELETE /customers/id
- DELETE /customers

#FeedbackController
- GET /feedbacks
- GET /feedbacks/id
- POST /feedbacks
- PATCH /feedbacks/id
- DELETE /feedbacks/id
- DELETE /feedbacks

#Status Codes
- 200: Request successful, including an empty list.
- 201: New item created.
- 202: Delete request accepted.
- 400: Missing or incorrect information.
- 404: Item not found.

#Testing
Postman tests cover 200, 201, 202, 400 and 404 for both controllers.

#Blockers
no blockers