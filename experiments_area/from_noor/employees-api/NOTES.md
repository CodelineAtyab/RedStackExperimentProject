
# Service Layer – Task #594

## What is a Service?
A service is a class where we put the logic of our application.
We use it so the controller doesn't have to do everything.

## What does @Autowired do?
@Autowired connects the service to the controller.
Spring creates the service object for us, so we don't need to use new.

## Refactored Resource
I worked on my Employees API from task #549.
I moved the employee list and CRUD operations from EmployeeController to EmployeeService.

## Testing
- GET all employees – Passed (200 OK)
- POST employee – Tested
- GET employee by ID – Passed (200 OK)
- PUT employee – Tested
- DELETE /employees/1 – 204 No Content
- DELETE /employees – 204 No Content

## Blockers
Maven was not recognized in my terminal (`zsh: command not found: mvn`), so I ran the Spring Boot application using IntelliJ IDEA.

The harder part was understanding how the controller calls the service using @Autowired.
---------------------------------------------------------

## Task #595 - ResponseEntity and Stream Practice

### ResponseEntity

ResponseEntity is used in Spring Boot to return an HTTP status code and a response body.
I updated my EmployeeController methods to use ResponseEntity.

### HTTP Status Codes
200 OK – The request was successful.
201 Created – A new employee was created.
202 Accepted – The request was accepted but may not be completed yet.
404 Not Found – The employee was not found.

The difference between 201 and 202 is that 201 means the resource was created, while 202 means the request was accepted for processing.

### Java Streams
filter() – Selects employees based on a condition.
map() – Gets specific information, like employee names.
findFirst() – Finds the first matching employee.

### Testing
- GET all employees – 200 OK
- GET employee by ID – 200 OK
- GET missing employee – 404 Not Found
- POST employee – 201 Created
- DELETE all employees – 200 OK


### Blockers
The challenging part was understanding when to use different HTTP status codes, especially 201 and 202.
I also needed some time to understand how filter() and map() work together in Java Streams.

### References

https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-methods/responseentity.html?utm_source=chatgpt.com
https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status

---

## Task #645 - Feedback Linked to Customer

### Part 1 - Reading Assignment

#### 1.1 Networking Basics

**Private IP vs Public IP**

- A private IP is used inside a local network, like home Wi-Fi.
  Example range: 192.168.0.0 to 192.168.255.255.

- A public IP is used to communicate over the internet.
  Example range: 8.8.8.0 to 8.8.8.255.

**Static IP vs Dynamic IP**

A static IP stays the same, while a dynamic IP can change.

My home router usually gives my laptop a dynamic IP.
If the IP changes, other devices may not be able to connect to my server using the old address.

**DHCP Client and DHCP Server**

A DHCP server automatically gives IP addresses to devices on a network.
A DHCP client requests and receives an IP address.

My laptop is the DHCP client, and my home router acts as the DHCP server.

**Server Address**

- 127.0.0.1: Only my laptop can access the server.
- localhost: Only my laptop can access the server.
- Private IP: My laptop and other devices on the same network can access the server if allowed.
- 0.0.0.0: The server listens on all available IPv4 interfaces, allowing my laptop and other devices to access it if the network allows.

**Why can't my colleague access my server using localhost?**

Localhost refers to the device being used.
My colleague needs to use my private IP address instead of localhost to access my server, if the network and server allow it.

**Dynamic IP After Reboot**

My IP address may change after restarting my laptop.
If it changes, the old server link will no longer work, and I need to share the new IP address with my colleague.

---

#### 1.2 SDLC (Software Development Life Cycle)

**Requirement Gathering and Planning**

Before I start developing a project, I need to understand what the user wants and what the requirements are.
Then I plan how to complete the project.

**SRS (Software Requirements Specification)**

An SRS is a document that helps me understand what the system should do and what the requirements are.
It is usually written by a business analyst or the project team with the client.

**SDS (Software Design Specification)**

An SDS helps me understand how the system will be designed and developed.
The SRS explains what the system should do, while the SDS explains how it will be built.

**SLA (Service Level Agreement)**

An SLA is an agreement between the service provider and the customer about the expected level of service.
For example, the system should be available 99.9% of the time.

**SDLC Phases**

- Design: I plan how the system will be built.
- Development: I write the code and implement the requirements.
- Testing: I check if the system works correctly.
- Deployment: I make the system available for users.
- Maintenance: I fix problems and improve the system after deployment.

**Current SDLC Phase**

I am currently in the development phase because I am working on my Spring Boot project.
The requirements were provided by my trainer in the GitHub issue #645.

---

#### 1.3 Agile, Scrum and Kanban

**Agile**

Agile is a way of developing software step by step instead of completing everything at once.
It helps me improve my work based on feedback and adapt to changes during development.

**Scrum**

Scrum helps me organize my work into short periods called sprints.

The main parts of Scrum are:

- Sprint: A short period to complete planned tasks.
- Backlog: A list of tasks that need to be done.
- Daily Stand-up: A short daily meeting to discuss progress and blockers.
- Sprint Review: We review the work completed during the sprint.
- Retrospective: We discuss what went well and what we can improve.

**Kanban**

Kanban helps me organize and track my tasks using a board.
I can move my tasks between columns like To Do, In Progress, and Done.
It also helps me limit the number of tasks I work on at the same time.

**Scrum vs Kanban**

- Scrum uses sprints, while Kanban uses a continuous workflow.
- In Scrum, tasks are planned before each sprint, while in Kanban, tasks can be added when needed.
- Scrum has specific roles and meetings, while Kanban is more flexible.

---

#### 1.4 Active Directory, IAM and LDAP

**IAM (Identity and Access Management)**

IAM helps me manage user identities and control what users can access in a system.
It answers two questions: Who are you? And what are you allowed to do?

**LDAP (Lightweight Directory Access Protocol)**

LDAP is a protocol used to access and search for user information in a directory.
It can also help applications verify user login details.

**Active Directory (AD)**

Active Directory is a Microsoft directory service that stores information about users, groups, and computers.
It helps organizations manage users and control their access to resources.

**Relationship between IAM, LDAP and Active Directory**

IAM is used to manage user identities and access permissions.
Active Directory stores user information.
LDAP allows applications to access this information and verify users.

---

### References

**Networking Basics**
- https://www.cloudflare.com/learning/dns/glossary/what-is-my-ip-address/
- https://en.wikipedia.org/wiki/Localhost
- https://en.wikipedia.org/wiki/0.0.0.0

**SDLC**
- https://www.geeksforgeeks.org/software-engineering/software-development-life-cycle-sdlc/
- https://www.atlassian.com/itsm/service-request-management/slas

**Agile, Scrum and Kanban**
- https://www.atlassian.com/agile/kanban/kanban-vs-scrum
- https://scrumguides.org/scrum-guide.html

**Active Directory, IAM and LDAP**
- https://learn.microsoft.com/en-us/windows-server/identity/ad-ds/active-directory-domain-services
- https://learn.microsoft.com/en-us/entra/identity/domain-services/overview



### Part 2 - Spring Boot

#### Step A - application.properties

I changed the server port from 8080 to 8081 and tested the server addresses using Postman.

**Testing Results**
- 127.0.0.1: Both localhost and 127.0.0.1 worked (200 OK).
- localhost: Worked successfully (200 OK).
- 192.168.0.224: My private IP worked, but localhost returned a connection refused error.
- 0.0.0.0: Both localhost and my private IP worked (200 OK).

**Testing from another device**
I tested the connection from another device on the same Wi-Fi, and it worked successfully.

**Final Configuration**
I chose 0.0.0.0 and port 8081 because I want other devices on the same network to access my server.
Port 8080 returned 404 Not Found for /feedback.

#### Step B - Feedback Linked to Customer

I changed the IDs from int to String.
I created CustomerService and FeedbackService and moved the logic from the controllers to the services.
I checked if the customer exists before adding feedback.

**Testing Results**

- POST /customers – 201 Created.
- POST /feedback – 201 Created.
- GET /feedback/f1 – 200 OK.
- GET /feedback – 200 OK.
- Unknown customerId – 400 Bad Request.

All five tests passed, and the feedback responses included the customerId.
I chose 400 Bad Request because the customerId is invalid. The error message was "Customer not found".

**Blockers**

- Understanding how to connect FeedbackService with CustomerService using @Autowired.
- Returning the correct status code and error message when the customer does not exist.
- Receiving 404 Not Found when retrieving feedback. I fixed this by creating the feedback before testing the GET request.



-------------------------------------

---

## Task #682 - Request and Response DTOs

### What I Did
I created four DTO classes:
- CustomerRequest
- CustomerResponse
- FeedbackRequest
- FeedbackResponse

I updated CustomerController and FeedbackController to use DTOs.

### Request vs Response DTO
Request DTOs receive data from the client.
Response DTOs return data to the client.
The Model is used inside the application, while DTOs control the data sent and received through the API.

### Object Chaining
I used chainable setters in CustomerResponse and FeedbackResponse.

Each setter returns `this`, allowing multiple setters to be called in one statement.

### Postman Testing
- POST /customers - 201 Created (Passed)
- GET /customers - 200 OK (Passed)
- POST /feedback - 201 Created (Passed)
- GET /feedback - 200 OK (Passed)
- GET /customers/999 - 404 Not Found (Passed)

### Blockers
Port 8081 was already in use, so the application failed to start.
I changed the server port to 8082 and successfully ran the application using IntelliJ IDEA.

### What I Learned
I learned how to separate API request and response data from the Model.
I also learned how to use object chaining when building response DTOs.

-----------------------------------------------------------------


## Task #708 - Service Unit Tests

### What I Did
I wrote unit tests for EmployeeService, CustomerService, and FeedbackService using JUnit .
I used @BeforeEach to create a fresh service before each test.

### Testing Results
- EmployeeService: 8 tests passed.
- CustomerService: 7 tests passed.
- FeedbackService: 3 tests passed.

I ran ./mvnw test and all tests passed.

Total tests: 19 (including the existing application test).
Failures: 0
Errors: 0
BUILD SUCCESS

### Skipped Methods
- addFeedback()
- updateFeedback()
- getFeedbackByCustomer()
These methods were not tested because they depend on CustomerService.

### Bugs
No bugs found .

### Blockers
I needed some time to understand the different assertions
and how to test FeedbackService independently.

### What I Learned
I learned how to test service methods using JUnit 
and check the expected results using different assertions.
-------------------------------------------------------

## Task #709 - Controller Refactor

### What I Did
I modified all three controllers to use ResponseEntity and return appropriate HTTP status codes.
I also added checks for missing or empty text fields and provided clear error messages.


### Endpoints
#### EmployeeController
- GET /employees
- GET /employees/{id}
- POST /employees
- PUT /employees/{id}
- DELETE /employees/{id}
- DELETE /employees

#### CustomerController
- GET /customers
- GET /customers/{id}
- POST /customers
- PUT /customers/{id}
- DELETE /customers/{id}

#### FeedbackController
- GET /feedback
- GET /feedback/{id}
- GET /feedback/customer/{customerId}
- POST /feedback
- PUT /feedback/{id}
- DELETE /feedback/{id}



### Postman Testing Results
#### EmployeeController
- GET /employees - 200 OK
- POST /employees - 201 Created
- DELETE /employees/1 - 202 Accepted
- POST with missing name - 400 Bad Request
- GET /employees/999 - 404 Not Found

#### CustomerController
- GET /customers - 200 OK
- POST /customers - 201 Created
- DELETE existing customer - 202 Accepted
- POST with blank name - 400 Bad Request
- GET /customers/999 - 404 Not Found

#### FeedbackController
- GET /feedback - 200 OK
- POST /feedback - 201 Created
- DELETE existing feedback - 202 Accepted
- POST with invalid customerId - 400 Bad Request
- GET /feedback/999 - 404 Not Found

All the listed tests passed successfully.

### 200 vs 202 vs 204 for DELETE
- 200 OK: The resource was deleted successfully, and I can return a response message.
- 202 Accepted: The delete request was accepted, but it may not be completed yet.
- 204 No Content: The resource was deleted successfully without returning a response body.
I used 202 Accepted for DELETE because it was required in this task.

### 400 vs 404

400 Bad Request means I sent invalid or missing data.
404 Not Found means the resource I requested does not exist.

### Blockers
- Port 8081 was already in use, so I stopped the running process and restarted the application.
- I needed some time to understand when to use ResponseEntity<?> instead of a specific response type

### What I Learned
I learned how to use ResponseEntity with different HTTP status codes.
The challenging part was choosing the correct status code for each case.

--------------------------


## Task #710 - Customer Id in a Header

### Automatic Postman Headers
Postman automatically adds the following headers:
- Host
- User-Agent
- Accept

### What is @RequestHeader?
I learned that @RequestHeader reads data from the header,
while @RequestBody reads data from the body.

### Postman Testing
- Missing header: 400 Bad Request.
- Valid header and body: 201 Created.
- Blank header: 400 Bad Request.
- Invalid customer ID: 400 Bad Request.
- Missing message: 400 Bad Request.
- Blank message: 400 Bad Request.
- Missing rating: 400 Bad Request.
- Lowercase header: 201 Created.
- Customer ID in header and body: 201 Created.
- GET feedback: 200 OK.

### Header Case Sensitivity
I tried changing X-Customer-Id to x-customer-id in Postman, and both worked.
I learned that header names are not case-sensitive.

### Observation
I tried sending different customer IDs in the header
and body. The API used the customer ID from the header
and ignored the one in the body because we used
@RequestHeader to read the customer ID.

-----------------------------------------------------------
---

## Task #761 - Enum Refactor and Spring Security

### Part 1 - Enum Refactor

I created FeedbackType with three values:
- PRAISE
- COMPLAIN
- SUGGESTION

I updated the Model, DTOs, Controller, and Service to use FeedbackType.

An enum helps us restrict the values that can be used instead of accepting any String.

#### Testing Results

- Valid feedback type (PRAISE) - 201 Created.
- Invalid feedback type (banana) - 400 Bad Request with an error message.
- No hardcoded enum strings were found in the source code.
- Unit tests: 19 passed.
- BUILD SUCCESS.

---

### Part 2 - Default Spring Security

I added the Spring Security dependency to pom.xml.

I logged in using the default username and the generated password from the console.

I found the JSESSIONID cookie using Chrome Developer Tools.

After deleting the cookie and refreshing the page, the login page appeared again.

#### Cookies and Sessions

A cookie stores small information in the browser.

A session stores information about the user on the server.

Session-based authentication uses a session ID to recognize the logged-in user without asking for login details again.

#### Postman Testing

- GET without authentication - 401 Unauthorized.
- GET with Basic Auth - 200 OK.
- POST with Basic Auth - 401 Unauthorized.

The POST request was rejected while using the default security configuration.

---

### Part 3 - Basic Authentication and Roles

I created SecurityConfig and added two users with different roles (ADMIN and CUSTOMER).

Both users can view and add feedback, but only ADMIN can delete feedback.

I disabled CSRF for Postman testing.

#### Authentication vs Authorization

- **Authentication:** Checks who the user is.
- **Authorization:** Checks what the user can access or do.

#### RBAC

RBAC means Role-Based Access Control.

It helps me give different permissions to users based on their roles.

#### Postman Testing

- ADMIN GET (Basic Auth) - 200 OK.
- CUSTOMER GET (Basic Auth) - 200 OK.
- ADMIN POST (Basic Auth) - 201 Created.
- CUSTOMER POST (Basic Auth) - 201 Created.
- ADMIN DELETE (Basic Auth) - 202 Accepted.
- CUSTOMER DELETE (Basic Auth) - 403 Forbidden.
- Wrong password (Basic Auth) - 401 Unauthorized.
- No Auth - 401 Unauthorized.

All the listed tests passed.

#### Basic Authentication


Basic Auth sends the username and password in the Authorization header using Base64.

I tried encoding and decoding the username and password using the terminal.

Base64 is not encryption because I can decode it and get the original values.

HTTPS helps protect this information.

#### Basic Auth vs Session Authentication

**Basic Auth:**

Basic Auth sends the username and password with every request. It is simple, but the connection needs to be secure.

**Session Authentication:**

Session authentication uses a session ID after login, but the server needs to manage the sessions.

#### JWT

JWT stands for JSON Web Token.

It has three parts:
- Header
- Payload
- Signature

JWT can work without storing a session on the server, while session authentication usually stores session information on the server.

#### OAuth

OAuth allows an application to access resources with permission without sharing the user's password.

- **Client:** The application requesting access.
- **Resource Owner:** The user who owns the resource.
- **Authorization Server:** The server that provides access tokens.

JWT and OAuth were not implemented in this task.

---

### Final Testing

I ran `./mvnw test` after adding Spring Security.

**BUILD SUCCESS.**

### Blockers

The POST request in Part 2 returned 401 instead of 403.

The challenging part was understanding the difference between authentication and authorization and how to give different permissions to each role.

---------------------------------
## Task #799 - HTTP Basic Auth and RBAC

### What I learned
- Authentication verifies the user's identity.
- Authorization determines what the user can access.
- RBAC controls access based on user roles.
- Base64 is encoding, not encryption.
- HTTPS protects credentials during transmission.
- Authentication.getName() returns the authenticated username.

### Implementation
- Added four users with three roles.
- Used BCryptPasswordEncoder for passwords.
- Configured stateless HTTP Basic authentication.
- Restricted Customer CRUD to ADMIN.
- Added a customer-only profile endpoint.
- Linked customer1 to C001 and customer2 to C002.

### Postman Results
- No credentials: 401
- Wrong password: 401
- Correct credentials: 200
- Customer1 profile: 200 (C001)
- Customer2 profile: 200 (C002)
- Admin and maintainer profile: 403
- Feedback GET, POST and DELETE: expected status codes.
- Customer GET, POST and PUT: expected status codes.

### Unit Tests
Tests run: 19
Failures: 0
Errors: 0
BUILD SUCCESS
----------------------------------------
## Task #800 - Swagger UI

### What I learned
- OpenAPI describes the API in JSON format.
- Swagger UI displays the API and allows testing requests.
- permitAll allows access without authentication.
- authenticated requires valid credentials.
- Security rules are checked in order.
- Public API documentation can expose API details in production.

### Implementation
- Added springdoc-openapi version 2.10.1.
- Changed Swagger UI path to /docs.
- Added Basic Auth support in Swagger UI.

### Public Paths
- /docs
- /swagger-ui/**
- /v3/api-docs
- /v3/api-docs/**

### Swagger UI Tests
- Before configuration: 401
- Swagger UI after configuration: accessible without login
- GET /feedback without credentials: 401
- GET /feedback with admin: 200
- GET /feedback with customer1: 403

### OpenAPI JSON
- Downloaded openapi.json from /v3/api-docs.
- Path: /feedback
- Method: GET
- Documented response: 200 OK
- Response body: array of FeedbackResponse objects.

### Challenges
- Finding the correct public Swagger paths.
- Enabling the Authorize button.

