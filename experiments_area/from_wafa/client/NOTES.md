
#Round 1 (My Client / Partner Server)
-Server URL test ("http://192.168.100.105:8080/profile?name=Wafa")
-Connected successfully and print the partner's name and list of favourites 

#Round 2 (Partner Client / My Server)
-My Server URL: ("http://192.168.100.70:8080/profile")
-Partner connected to my Spring Boot server and received my JSON.

#Blockers & Lessons Learned
paste the exact error message if you hit a firewall/network issue
Harder than expected:** Understanding how Spring Boot automatically serializes Java 
objects/maps to JSON without needing manual JSON formatting and getting the local IP address/firewall configured across two laptops.


#Task 523

I tested  client against my Spring Boot server http://localhost:8080/feedback.

All 4 HTTP requests worked successfully. POST returned 201 Created
and GET, PUT and DELETE returned 200 OK with the expected JSON responses.
The client finished successfully with exit code 0.


#Spring Beans

Spring Bean: Java object created and managed by Spring.
The bean name application was profile.

#HTTP Methods

- GET: Retrieves data from the server.
- POST: Creates new feedback.
- PUT: Updates an existing feedback message.
- DELETE: Removes feedback using its ID.
- QUERY: Searches for data using a request body without modifying the data.

#missing feedback ID
If the feedback ID does not exist the server returns 404 Not Found.

#Postman Testing
I created two feedback items, retrieved both items, updated Sara's message, deleted Wafa's feedback and checked the remaining feedback.
All Postman tests passed successfully.

#Blockers
no blockers

