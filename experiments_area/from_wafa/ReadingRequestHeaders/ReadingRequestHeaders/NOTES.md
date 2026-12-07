
- Removed customerId from FeedbackRequest.
- FeedbackRequest contains message and type only.
- Used X-Customer-Id to receive the customer ID from the header.

#Postman Headers
- Content-Type
- User-Agent
- Accept
- 
#Reading Headers in Spring
- used @RequestHeader to read the customer ID from the request header.
- required = false to check missing or blank headers myself and return a clear error message.
- Header names are case-insensitive lowercase x-customer-id is expected.

Source: Spring MVC - RequestHeader

#Bolockers 
no blockers