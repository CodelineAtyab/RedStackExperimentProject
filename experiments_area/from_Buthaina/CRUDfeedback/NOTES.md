Part A - Spring Beans

A bean is an object created and managed by
the Spring Framework.

My controller bean name: teamController

I found my controller inside the Spring
Application Context.
result of postman:first post feedback
{
"id": 1,
"name": "Buthaina",
"message": "Great service"
}
second post feedback:
{
"id": 2,
"name": "Buthaina",
"message": "Great service"
}
get feedback method:
[
{
"id": 1,
"name": "Buthaina",
"message": "Great service"
},
{
"id": 2,
"name": "Buthaina",
"message": "Great service"
}
]
put method recives:
{
"id": 1,
"name": "Buthaina",
"message": "Great service"
}
when i do delete method the result is:
Feedback deleted successfully
---------------------------------------
## Postman Testing

- GET `/feedback` — Successful.
- POST `/feedback` — Successfully created the first feedback item.

## Blockers and Solutions

- Error: `Request timed out`.
- Solution: Changed the server URL from `192.168.100.134` to `localhost` and removed the GET request body.
- Result: GET and POST worked successfully.
- - Error: 405 Method Not Allowed.
- Reason: The feedback ID was missing from the URL.
- Solution: Changed the URL to /feedback/1.
- Result: PUT request worked successfully.
- - PUT /feedback/1 - Successfully updated the feedback message.
- GET /feedback - Successfully verified the updated message.
- DELETE /feedback/1 - Successfully deleted the feedback item.
- GET /feedback - Successfully verified the deletion.
- ## Unirest Testing

- POST: Successfully created feedback items with IDs 2 and 3.
- GET: Successfully retrieved both feedback items as a JSON array.
- PUT: Successfully updated feedback ID 2.
- DELETE: Successfully deleted feedback ID 3.
- Final GET: Returned only feedback ID 2 with the updated message.
- The client finished with exit code 0.

All four HTTP methods were successfully tested using Unirest on localhost.
## Nonexistent Feedback IDs

- PUT /feedback/999 returned 404 Not Found.
- DELETE /feedback/999 returned 404 Not Found.
- Both methods handle nonexistent IDs consistently.
- The controller uses ResponseStatusException
  when the requested feedback does not exist.
- ## Blocker: Connection Refused

Error: Connection refused: getsockopt

Reason: The Spring Boot server was not running.

Solution: Started the server before running ClientApp.java.

Result: All four HTTP methods worked successfully
after restarting the server.
## Partner Testing
-----------------------------------------
Partner testing could not be completed because
my partner was unavailable.

Both directions are pending:
- My client against my partner's server.
- My partner's client against my server.

Local testing using Postman and Unirest was successful.
## HTTP Methods

- GET: Reads data.
- POST: Creates new data.
- PUT: Updates existing data.
- DELETE: Removes data.
- QUERY: Searches for data using a request body
  without changing the data.

QUERY was not implemented because it is optional.

## Application Context

The application context manages Spring beans.

## Final Testing

After fixing the errors, I ran ClientApp.java
again and all four methods worked successfully.

## Spring Bean Output

TeamController was found! Bean name: teamController

## Final Unirest Console Output

Created: {"id":1,"name":"Buthaina","message":"Great service"}

Created: {"id":2,"name":"Sara","message":"Very good experience"}

All feedback: [{"id":1,"name":"Buthaina","message":"Great service"},{"id":2,"name":"Sara","message":"Very good experience"}]

Updated: {"id":1,"name":"Buthaina","message":"Great service, thank you!"}

Deleted: {"deleted":true,"id":2}

Remaining feedback: [{"id":1,"name":"Buthaina","message":"Great service, thank you!"}]

Process finished with exit code 0