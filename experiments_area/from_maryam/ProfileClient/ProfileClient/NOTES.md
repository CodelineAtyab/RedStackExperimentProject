Spring Beans:
Bean name: profileController
What is a Bean?
A Bean is an object that is created and managed by the Spring Framework.
Spring keeps these objects in the Application Context so they can be used by other parts of the application.

 API Endpoints

Base URL: http://localhost:8081/feedback

POST >> /feedback >> Create feedback 
GET >> /feedback >> Get all feedback 
PUT >> /feedback/{id} >> Update feedback 
DELETE >> /feedback/{id} >> Delete feedback 

Operations
GET: Retrieves all feedback records.
POST: Creates new feedback.
PUT: Updates an existing feedback message using its ID.
DELETE: Deletes feedback using its ID.
QUERY: Retrieves specific data. This project does not have a separate query endpoint.

Testing
All CRUD operations were tested successfully using Postman and ProfileClient.
Expected status codes:
201 Created
200 OK
404 Not Found

Notes
Feedback data is stored temporarily in an ArrayList.
Data is lost when the server restarts.
ProfileServer must run on port `8081 before starting ProfileClient.
