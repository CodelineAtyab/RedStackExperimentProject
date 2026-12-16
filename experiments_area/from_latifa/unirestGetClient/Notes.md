Partner name: Wafa

I created two Maven projects using Java 17:
Server -> Spring Boot application that returns a JSON response through the /profile GET endpoint.
Client: Java application using Unirest to send a GET request and read the JSON response using Gson.

Round 1 – Wafa's Server and My Client
Round 2 – My Server and Wafa's Client

## Blockers
I faced a connection problem when trying to connect to the server from another computer. 
The request timed out.
I checked the network connection and Windows Firewall settings because the firewall could block incoming connections.


## Local Testing – Task #523

I tested my Unirest client against my Spring Boot server using `http://localhost:8080`.
All four HTTP requests (POST, GET, PUT and DELETE) worked successfully and returned `200 OK` with the expected JSON responses.
The client finished successfully with exit code 0.
Testing between two different computers was not possible due to partner unavailability, so all tests were performed locally.

## Spring Beans
A Spring Bean is a Java object created and managed by the Spring container.
The bean name I found in the application context was `profile`.

## HTTP Methods
- GET: Retrieves data from the server.
- POST: Creates new feedback.
- PUT: Updates an existing feedback message.
- DELETE: Removes feedback using its ID.
- QUERY: Retrieves data using search criteria in a request body without modifying the data.

## Feedback ID
If the feedback ID does not exist, the server returns `404 Not Found`.

## Postman Testing
I tested the four feedback endpoints using Postman. The testing sequence included creating two feedback items, retrieving them, updating one item, deleting one item and checking the remaining feedback.
The testing screenshots are saved in the screenshots folder.

## Blockers – Task #523
During POST testing, I received `400 Bad Request` with the following error:
`JSON parse error: Cannot map null into type int (set DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES to 'false' to allow)`
I solved this problem by changing the feedback ID data type from `int` to `Integer` in the Feedback class.