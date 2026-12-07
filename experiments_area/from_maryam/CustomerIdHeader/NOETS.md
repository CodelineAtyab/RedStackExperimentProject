Postman Testing:
 
Create feedback with valid header and body >> 201 Created >> Feedback created with belongsToId

Missing customer ID header >> 400 Bad Request >> X-Customer-Id header is required

Blank customer ID header >> 400 Bad Request >> X-Customer-Id header is required

Customer ID does not exist >> 400 Bad Request >> customer not-a-customer does not exist

Empty comment >> 400 Bad Request >> comment is required

Missing comment >> 400 Bad Request >> comment is required

Missing type >> 400 Bad Request >> type is required

Lowercase header name >> 201 Created >> Feedback created successfully 

Get all feedback >> 200 OK >> List of feedbacks with customer id

Different id in header and body >>  201 Created >> Header id is used; body belongsToId is ignored

tested the header using lowercase letters: x-customer-id >> 201 Created successfully

the  http header names are case-insensitive. The customer ID is taken from X-Customer-Id, not from the request body.
......................................................................................................................
Postman Automatic Headers
I found these three headers in Postman:
Content-Type: application/json 
User-Agent: PostmanRuntime
Accept: */*
Connection: keep-alive
.......................................................................................................................
@RequestHeader:
You can use the @RequestHeader annotation to bind a request header to a method argument in a controller
It allows the controller to read a value from an HTTP request header.
Source: https://docs.spring.io/spring-framework/reference/web/webflux/controller/ann-methods/requestheader.html

Are HTTP header names case-sensitive?
No. HTTP header names are case-insensitive. I tested x-customer-id in lowercase and it worked successfully.
her: tested the header using lowercase letters: x-customer-id >> 201 Created successfully

What happens if the required header is missing?
Spring returns 400 Bad Request automatically because the header is required.

How did I add a custom error message?
I used required = false in @RequestHeader, then checked if the value was null or blank. If it was missing or blank,
her >> tested I returned 400 Bad Request with the message X-Customer-Id header is required.

What happens if the header ID is different from the body ID?
the customer id from the header is used. The belongsToId in the body is ignored because it is not part of the request DTO anymore.
...........................................................................................................................................
I faced a port conflict because port 8080 was already in use. I solved it and continued testing. The most challenging part was understanding
how to read the customer ID from the request header