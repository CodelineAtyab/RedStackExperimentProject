1) put: update the object
2) delete: delete the object
3) post: create the object
4) get: show the object

if an id is missing teh server return 404 and id does not exist

no blockers
***
Issue #550:

Design Choices
1) Missing IDs ine (get, put, delete): show 404 Not Found.
2) Unknown customerId on POST /feedback: 400 Bad Request when customerId is missing or does not exist in listOfCustomers.
3) Deleting a customer with existing feedback: when DELETE /customers/{id} runs, it loops backward through FeedbackController.listOfFeedback and removes all feedback tied to that customer before deleting the customer.
4) Customer feedback endpoint path: implemented GET /customers/{id}/feedback inside CustomerController.

What I Copied vs. What I Wrote Myself:

Copied from trainer: he base Customer model structure and initial CustomerController setup

Written by me: Everything else.


no Blockers

Postman test:

***
Issue #594:

Service: It's a layer in the app that hold the logic of the app.

we sue it to keep the code organized, Makes code reusable and Easier to test and fix.

@Autowired is a tag that connect the service to the controller without needing to create the connection ourselves

***
Issue #595:

201 vs 202:
1) 201 is Created while 202 is Accepted.
2) 201 Created something new. While 202 Accepted the request, work still to do.
3) 201 give back The new item or where to find it. While 202 gives back The status of the request and where to check it.
4) Typical use of 201 is A new account, order or upload. While 202 is Long tasks handled in the background.
5) source: https://www.one.com/en-gb/academy/http-200/

ResponseEntity: it's a class of full HTTP response,that give thr controller complete control of the status code. so it allow the controller to respond with 202 or 200 or 404.


• filter tests each stream element against a boolean condition and keeps only the ones that match.

• map applies a function to each stream element to transform it into a new value or type

No Blockers.
***
issue #682

* DTO is a class with no business logic used solely to carry specific, safe data between a client and the API so the internal database model stays protected and separate.
* Request and response DTOs are kept separate because what a client is allowed to send is completely different from what the client is allowed to see
* Something the client can no longer see (Response DTO): Because the endpoint now returns a Response DTO instead of the full model, any internal fields that are left off the Response DTO (for example, an internal flag, timestamp, or private model field) are hidden from the returned JSON.
* no blockers.
* createing the DTO for the fist time


***
Issue #645: 


Part 1:

* Networking basics:
1) A private IP address (such as 192.168.0.0 to 192.168.255.255) is used exclusively inside a local network like home Wi-Fi so devices can talk to each other, whereas a public IP address (such as 8.8.8.0 to 8.8.8.255) is globally unique and assigned by the internet provider so the router can send and receive data across the wider internet.
2) A static IP address is permanently fixed to a device while a dynamic IP address is temporary and automatically reassigned over time, which is what home router usually gives the laptop and why it matters for a server—if the laptop's IP changes after a reboot or reconnection, anyone trying to reach that server using the old IP link will fail to connect.
3) A DHCP server automatically assigns available IP addresses and network settings to devices that join the network, while a DHCP client requests and receives that temporary IP address so it can communicate on the network. router is the server and laptop is the client.
4) answered in part 2.
5) Because Localhost is only for the local pc and won't allow outside connections.
6) because the ip address will change.
* SDLC:
1) requirement gathering and planning make up the first phase where the team collects what users need from the software and defines the project's scope, timeline, resources, and risks before writing any code.
2) An SRS (Software Requirements Specification) is a detailed document usually written by a business analyst or systems analyst (with input from the client and lead developers) that describes the software's purpose, exact features it must perform, performance rules, and any technical limits before coding begins.
3) While the SRS explains what the software must do for the user, the SDS (Software Design Specification) is created afterward by software architects or senior developers to explain how the system will actually be built under the hood, detailing its architecture, database tables, classes, and API structure.
4) An SLA (Service Level Agreement) is a formal promise between a service provider and a customer that defines the exact quality and speed of service to expect, such as guaranteeing 99.9% server uptime or promising to respond to critical bug reports within 2 hours.
5) * Design: Architects plan how the system will be built, mapping out its software architecture, database structure, and user interfaces.

   * Develop: Programmers write the actual source code and build the features based on the design blueprints.

    * Test: QA engineers and developers run checks to find and fix bugs, ensuring the software works properly and meets all requirements.

    * Deploy: The finished, tested software is released to a live server so real users can access and use it.

    * Maintain: The team monitors the live system, fixes new issues, and releases updates or improvements over time.
6) This issue happens in Develop (and Test, via Postman) phase of the SDLC, while the requirement gathering happened beforehand when Mr.Atyab wrote the user story, task breakdown, and acceptance criteria in this GitHub issue.

* Agile, Scrum and Kanban:
1) Agile is a flexible approach to building software in small, rapid cycles so teams can deliver working updates early and easily adapt to changing user feedback.
2) Scrum organizes work into fixed time-boxed cycles called sprints (usually 1–4 weeks) where the team pulls tasks from a prioritized backlog, checks progress in quick daily stand-ups, demonstrates finished work in a sprint review, and discusses how to improve their teamwork in a sprint retrospective.
3) Kanban is a visual workflow method that uses a board divided into columns (like To Do, In Progress, and Done) to track tasks continuously while setting a strict Work in Progress (WIP) limit on how many tasks can be active at once so the team finishes current work before starting anything new.
4) | Feature | Scrum | Kanban |
   | --- | --- | --- |
   | **Work Schedule** | Uses fixed time cycles called **sprints** (e.g., 2 weeks) to plan and deliver batches of work. | Uses a **continuous flow** where tasks are pulled and delivered anytime without fixed cycles. |
   | **Mid-Sprint Changes** | Changes to the active sprint's tasks are strongly discouraged once the sprint starts. | New tasks can be added or reprioritized at any time as long as there is open capacity. |
   | **Task Limits** | Limits work by committing to a set list of tasks before a sprint begins. | Limits work by capping how many tasks can sit in each column at once (**WIP limits**). |

* Active Directory, IAM and LDAP:
1) IAM (Identity and Access Management) is a security system that makes sure only the right people can access a company's apps and data by answering "Who are you?" (verifying your identity, known as authentication) and "What may you do?" (checking your permissions, known as authorization).
2) LDAP (Lightweight Directory Access Protocol) is a standard communication protocol—a shared language—that allows applications and systems to query, look up, and verify user accounts and passwords stored inside a central directory service.
3) Active Directory (AD) is a Microsoft directory service used by organizations to store information about all their users, computers, and groups in one central database so administrators can manage logins and security permissions across the entire company network.
4) IAM is the overall security framework for managing digital identities and controlling who has permission to access specific resources. Active Directory is a specific Microsoft software product that puts IAM into practice by storing all of a company's users, groups, and computers in a central database. LDAP is the standard communication protocol (or language) that applications use to query Active Directory over the network to look up user details and check login credentials. Together, they work as a team: IAM defines the security goal, Active Directory holds the data, and LDAP connects apps to that data.

* sources:

1.1 Networking Basics
* [Cloudflare Learning Center: What is an IP address?](https://www.cloudflare.com/learning/dns/glossary/what-is-my-ip-address/)
* [Cloudflare Learning Center: What is a private IP address?](https://www.cloudflare.com/learning/network-layer/what-is-a-private-ip-address/)
* [Cloudflare Learning Center: What is DHCP?](https://www.cloudflare.com/learning/network-layer/what-is-dhcp/)
* [Wikipedia: localhost](https://en.wikipedia.org/wiki/Localhost)
* [Wikipedia: 0.0.0.0](https://en.wikipedia.org/wiki/0.0.0.0)

1.2 SDLC
* [Atlassian: What is SDLC?](https://www.atlassian.com/agile/software-development/sdlc)
* [GeeksforGeeks: Software Requirement Specification (SRS) Document](https://www.geeksforgeeks.org/software-engineering-software-requirement-specification-srs-document/)

* [Atlassian: What is an SLA?](https://www.atlassian.com/itsm/service-request-management/slas)

 1.3 Agile, Scrum and Kanban
* [Atlassian: Agile Scrum vs Kanban](https://www.atlassian.com/agile/kanban/kanban-vs-scrum)
* [The Scrum Guide](https://scrumguides.org/scrum-guide.html)

 1.4 Active Directory, IAM and LDAP
* [Cloudflare Learning Center: What is identity and access management (IAM)?](https://www.cloudflare.com/learning/access-management/what-is-identity-and-access-management/)
* [Cloudflare Learning Center: What is LDAP?](https://www.cloudflare.com/learning/access-management/what-is-ldap/)
* [Microsoft Learn: Active Directory Domain Services Overview](https://learn.microsoft.com/en-us/windows-server/identity/ad-ds/get-started/virtual-dc/active-directory-domain-services-overview)

***
Part 2:
1) 127.0.0.1: Worked with (http://127.0.0.1:8081) and (http://localhost:8081) but Connection refused on my private IP (http://192.168.100.130:8081) and from other devices. because 127.0.0.1 binds the server strictly to the internal IP, so only traffic originating from inside my own PC can reach it.
2) localhost: Worked with http://localhost:8081 and (http://127.0.0.1:8081), but Connection refused on my private IP and from other devices on the Wi-Fi. Because localhost keeps the server isolated to my PC and invisible to the outside network.
3) Private IP (192.168.100.130): Worked with (http://192.168.100.130:8081) from my pc and from another device on the same Wi-Fi, but Connection refused when opening http://localhost:8081 or 127.0.0.1. Because its Binding the IP specifically to the Wi-Fi adapter's private IP means the server only listens on that local network interface.
4) 0.0.0.0: Worked with localhost, 127.0.0.1, my private IP (192.168.100.130), and from another device on the same Wi-Fi using (http://192.168.100.130:8081). Because 0.0.0.0 is a wildcard address that tells the server to listen on all available network interfaces at once.

Recommended setting: server.address=0.0.0.0 Because It allows me to keep testing locally using localhost while also letting colleagues on the same Wi-Fi network connect using my private IP address (and it avoids app startup crashes if my DHCP router assigns me a new private IP later).

Unknown customerId status choice:
I chose 400 Bad Request because the client provided an invalid customer ID reference in the request payload that does not exist in the system, so the request is invalid and cannot be processed.

No Blockers.

***
#708 - Service unit tests

- EmployeeServiceTest: 12 tests.
- FeedbackServiceTest: 15 tests.
- Total: 27 tests covering every public method of both @Service classes.
- CustomerController was not tested because it is a controller, not a service.
- Neither service has a @PostConstruct dummy-data method.
- Assertions: assertEquals, assertSame, assertNotNull, assertTrue, assertFalse and assertNull.
- No tests skipped. No Spring context, mocking or database used.

Surprise / bugs

FeedbackService stores feedback in a static list and validates customers against CustomerController's static list. Creating a new FeedbackService does not reset those lists, so the feedback tests clear them in @BeforeEach and @AfterEach to keep tests independent. Unknown IDs return null (lookup and update) or false (delete), rather than throwing. No service bugs were found in the tested behavior, and no service code needed changing.

Verification

All main and test Java files compiled with Java 17 and cached dependencies. A temporary direct runner invoked each @Test with its @BeforeEach and @AfterEach using the real JUnit assertions:

    Direct assertion check: 27 tests, 0 failures


no blockers
***
 #709 - Controller status codes

Branch: feature/709-haitham-controller-status-codes

 Controller checklist

| Controller | Method | HTTP method and path | Expected status codes |
|---|---|---|---|
| EmployeeController | getEmp | GET /employees | 200 |
| EmployeeController | getSpecific | GET /employees/{id} | 200, 404 |
| EmployeeController | newFeedback | POST /employees | 201, 400 |
| EmployeeController | update | PUT /employees/{id} | 200, 400, 404 |
| EmployeeController | delete | DELETE /employees/{id} | 202, 404 |
| EmployeeController | deleteAll | DELETE /employees | 202, 400 |
| CustomerController | getAllCustomers | GET /customers | 200 |
| CustomerController | getSpecific | GET /customers/{id} | 200, 404 |
| CustomerController | registerCustomer | POST /customers | 201, 400 |
| CustomerController | update | PUT /customers/{id} | 200, 400, 404 |
| CustomerController | delete | DELETE /customers/{id} | 202, 404 |
| CustomerController | getallfeedback | GET /customers/{id}/feedback | 200, 404 |
| FeedbackController | getFeedback | GET /feedback | 200 |
| FeedbackController | getSpecific | GET /feedback/{id} | 200, 404 |
| FeedbackController | newFeedback | POST /feedback | 201, 400 |
| FeedbackController | update | PUT /feedback/{id} | 200, 400, 404 |
| FeedbackController | delete | DELETE /feedback/{id} | 202, 404 |
| FeedbackController | deleteAll | DELETE /feedback | 202, 400 |

All 18 endpoints return ResponseEntity. GET requests return 200 even when the list is empty. POST returns 201 when a resource is created, and PUT returns 200 when it is updated. Successful DELETE requests return 202 with a message, following the team convention.

202 vs 200 vs 204 for DELETE

- 202 Accepted: The server accepted the deletion request, but the deletion may still be pending.
- 200 OK: The deletion has finished and the response includes information about the result.
- 204 No Content: The deletion has finished and no response body is needed.

For my API, I would choose 200 OK because the data is deleted immediately and I return a confirmation message. If I did not need a message, I would choose 204. For this task I used 202 as required by the team.

Source: [RFC 9110, HTTP Semantics, section 9.3.5 (DELETE)](https://www.rfc-editor.org/rfc/rfc9110.html#name-delete)

400 vs 404

400 means there is something wrong with the request, such as a missing name, a blank message or a customer ID in the feedback body that does not exist. 404 means the resource identified by the URL does not exist. For example, creating feedback for an unknown customer returns 400, but requesting feedback using an unknown ID in the URL returns 404.



What was harder than expected

Handling null and blank values correctly required attention to the order of checks and the difference between AND and OR.


No blockers.


***
#710 - Customer ID in a header

- Postman headers: Content-Type, User-Agent and Accept (confirm in Postman).
- @RequestHeader reads X-Customer-Id from the header instead of the body.
- Required header: Spring returns 400 if missing; setting required to false lets me return my own message (original response body: confirm in Postman).
- Lowercase header: header names are case-insensitive, so it should work the same.
- Conflicting IDs: only the header ID is used if the extra body field is accepted.
- Expected results: valid request 201, invalid header or body 400, GET 200.
- Hardest part: checking id if blank or null, it has to be in a certain order
- no blockers

Source: [Spring RequestHeader](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-methods/requestheader.html)

***
#761 - Enum and Spring Security

- Enum: FeedbackType limits feedback to PRAISE, COMPLAIN and SUGGESTION.
- Invalid type: banana returned 400 Bad Request with Spring's generic error body.
- Default login: Spring showed a login page before authentication and the feedback list after login.
- Cookie: the server creates a cookie, the client stores it and sends it back with matching requests.
- Session: the server stores login state and uses the JSESSIONID cookie to identify the session.
- Postman: without credentials returned 401, and GET with the generated credentials returned 200.
- Authentication vs authorization: authentication checks who I am (401 on failure), while authorization checks what I can do (403 when access is denied).
- RBAC: ADMIN and CUSTOMER can read and create feedback, but only ADMIN can delete it, making permissions easier to manage by role.
- HTTP Basic: sends the username and password as Base64 in the Authorization header, which is encoding, not encryption, so HTTPS is needed.
- Basic vs session: Basic sends credentials with each request, while session authentication sends a session ID and requires server-side session storage.
- JWT: a typical signed JWT contains a header, payload and signature, allowing claims to be verified without storing a session for each token.
- OAuth: lets a client obtain limited access to resources on behalf of the resource owner through an authorization server without sharing the owner's password.
- CSRF: protects against unwanted requests, and I added a CSRF endpoint to obtain valid tokens for Postman while keeping protection enabled.
- Blocker encountered: POST returned 401 Unauthorized even though authenticated GET returned 200 OK; CSRF token handling was added to address this.
- Hardest part: understanding CSRF and the difference between authentication and authorization.

Sources:
- [MDN - Cookies](https://developer.mozilla.org/en-US/docs/Web/HTTP/Guides/Cookies)
- [MDN - Session management](https://developer.mozilla.org/en-US/docs/Web/Security/Authentication/Session_management)
- [Spring Security - Basic authentication](https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/basic.html)
- [Spring Security - Authorization](https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html)
- [Spring Security - CSRF](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html)
- [RFC 7519 - JWT](https://www.rfc-editor.org/rfc/rfc7519)
- [RFC 6749 - OAuth](https://www.rfc-editor.org/rfc/rfc6749)

***
#799 - RBAC and customer profiles

- Authentication checks who I am and returns 401 for missing or invalid credentials, while authorization checks what I can do and returns 403 when my role lacks permission.
- RBAC assigns permissions to roles so multiple users can share the same access rules.
- Users are stored in memory with BCrypt-hashed passwords.
- ADMIN manages customers and can read, create and delete feedback, MAINTAINER can read feedback, and CUSTOMER can create feedback and read their own profile.
- GET /customers/profile uses the authenticated username to find the stored customer ID and takes no ID from the request.
- In Postman, the profile endpoint returned 200 with C001 for customer1, 200 with C002 for customer2, 403 for admin and maintainer, and 401 with empty credentials.
- In Postman, GET /feedback returned 200 for admin and maintainer and 403 for customer1.
- Decoding the Basic Auth value gives username:password, such as admin, and anyone who captures the header over plain HTTP can recover those credentials because Base64 provides no encryption.
- Hardest part was making customer CRUD admin-only while letting each customer access their own profile.
- No blockers.

Sources:
- [RFC 7617 - HTTP Basic Authentication](https://www.rfc-editor.org/rfc/rfc7617.html)
- [Spring Security - Method Security](https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html)
- [Spring Security - Authorize HTTP Requests](https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html)

***
#800 - Swagger UI and OpenAPI

- OpenAPI is the machine-readable description of the API, and Swagger UI displays it as a page where I can try requests.
- I added springdoc-openapi-starter-webmvc-ui version 3.2.1 and set the Swagger UI address to /docs.
- The public paths are /docs, /swagger-ui.html, /swagger-ui/** and /v3/api-docs/**, which covers the JSON and the Swagger configuration.
- Spring uses the first matching security rule, so permitAll goes before authenticated to let anyone open the docs while the API still requires credentials.
- Public docs can reveal available endpoints and request formats, so I would restrict access if that information should stay private.
- Swagger Authorize uses the basicAuth scheme to send HTTP Basic credentials with API requests.
- GET /customers returned 401 without credentials, and the expected results are 200 for admin and 403 for customer1.
- In openapi.json, GET /customers takes no parameters and documents 200 OK as its response.
- No Blockers.
- Hardest part was getting Authorize to appear and send credentials while keeping /docs public.

Sources:
- [springdoc - Getting Started](https://springdoc.org/getting-started.html)
- [Swagger - Basic Authentication](https://swagger.io/docs/specification/v3_0/authentication/basic-authentication/)
- [Spring Security - Authorize HTTP Requests](https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html)

***
#860 - DDL and DML

- DDL defines or changes the database structure, for example CREATE TABLE to create the CUSTOMER table.
- DML works with the rows in a table, for example INSERT to add a customer to CUSTOMER.

***
#930 - Sign in with Google and urgent Gmail alerts

- The Google account owner is the resource owner, EmpAPI is the client, Google Accounts is the authorization server and the Gmail API is the resource server.
- Login flow for GET /me

  ```text
  Browser -> EmpAPI -> Google sign-in and consent
  Google -> Browser -> /login/oauth2/code/google with a temporary code
  EmpAPI -> Google exchanges the code using the client credentials
  Google -> EmpAPI returns the ID token and access token
  EmpAPI -> Browser returns the name and email at /me
  ```

- I enter my password on Google's page. EmpAPI only receives the code and tokens. The client secret identifies the app to Google during the exchange, so it stays on the server and out of Git.
- The ID token tells EmpAPI who signed in. The access token lets EmpAPI call Gmail. A refresh token can get a new access token when the old one expires.
- Authentication checks who signed in. Authorization checks what they allowed the app to read. The openid, profile and email scopes cover sign-in. Google asked for more permission when gmail.readonly was added.
- Google restricts gmail.readonly because it exposes private messages. Least privilege means requesting only the access needed. The app can read mail without sending, deleting or marking it as read.
- IF_REQUIRED lets Spring remember the login across redirects. HTTP Basic is still available for the feedback API in Postman.
- GET /gmail/urgent requests up to 10 INBOX message IDs. A second GET for each ID gets the Form and Subject headers and the snippet.
- Regex used `(?i)\b(urgent|asap|immediately|action required|deadline today)\b`. It ignores case and checks whole words so urgently does not match urgent. find() keeps the first match in the subject and snippet.
- Please reply ASAP returned true and matched ASAP.
- URGENT: invoice returned true and matched URGENT.
- This is not urgently needed returned false.
- Lunch on Thursday? returned false.
- Unirest posts the sender and subject to Slack once per urgent email. The local test checked three emails twice and received two alerts each time. ASAP and immediately in the same email gave one alert.
- Hardest part was getting the headers from each message. The first Gmail response only had IDs and the order of the headers can change.
- no Blocker

Sources:
- [Google - OAuth for web applications](https://developers.google.com/identity/protocols/oauth2/web-server)
- [Google - OpenID Connect](https://developers.google.com/identity/openid-connect/openid-connect)
- [Spring Security - Authorized clients](https://docs.spring.io/spring-security/reference/servlet/oauth2/client/authorized-clients.html)
- [Gmail - Scopes](https://developers.google.com/workspace/gmail/api/auth/scopes)
- [Gmail - List messages](https://developers.google.com/workspace/gmail/api/reference/rest/v1/users.messages/list)
- [Gmail - Get a message](https://developers.google.com/workspace/gmail/api/reference/rest/v1/users.messages/get)
- [Java - Matcher](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/regex/Matcher.html)
- [Slack - Incoming webhooks](https://docs.slack.dev/messaging/sending-messages-using-incoming-webhooks/)
- [Unirest for Java](https://kong.github.io/unirest-java/)
