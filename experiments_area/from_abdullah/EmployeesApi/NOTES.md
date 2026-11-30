# Employees API — #549

## HTTP methods

- GET reads employees without changing the list.
- POST adds an employee using the JSON request body.
- PUT replaces the data of an existing employee.
- DELETE removes one employee, or clears the list after confirmation.
- QUERY reads data using search instructions in a request body without
  requesting a change to the stored data. It is not implemented here.

## Decisions

- Employee IDs are text values supplied by the client.
- A missing ID returns 404 Not Found with a message.
- POST returns 201 Created.
- Successful GET, PUT and DELETE requests return 200 OK.
- PUT keeps the ID from the URL and updates the name.
- Deleting all employees requires the exact query value confirm=true.
- Missing or different confirmation values return 400 without deleting.
- Employees are stored in memory and disappear when the server stops.

## Testing

Not run yet. Record actual Postman requests, statuses and responses here
after testing.

## Blockers

Local build and server testing are pending.

## Service Layer — #594

### What I changed

I refactored the Employees resource. I moved the employee list,
searching, adding, updating and deleting into EmployeeService,
inside the service package.

EmployeeController now handles the HTTP requests and calls the
matching service method. The URLs, request bodies and responses
remain the same.

### Service and dependency injection

A service is a class that contains the work the application performs.
Keeping this work in EmployeeService makes the controller smaller
and puts the employee logic in one place.

A Spring bean is an object created and managed by Spring.
@Service makes EmployeeService available as a bean, and @Autowired
asks Spring to supply it to EmployeeController. I do not create
EmployeeService with new.

### Testing

Testing status: pending confirmation.

Check these requests and record their actual results:
- POST /employees
- GET /employees
- GET /employees/{id}
- PUT /employees/{id}
- DELETE /employees/{id}
- DELETE /employees?confirm=true
- DELETE /employees without confirmation: 400, nothing deleted
- DELETE /employees?confirm=false: 400, nothing deleted
- GET, PUT and DELETE with a missing ID: 404

### Blockers

Record any errors here, including the exact error message.
If all checks pass, replace this with "No blockers" and describe
one thing that was harder than expected.

## Part 2 — #550

### Decisions

- Missing customers and feedback return 404 with a message.
- Unknown customerId values return 400 on feedback POST and PUT.
- A customer with feedback cannot be deleted: the server returns 409.
- Their feedback must be deleted before deleting the customer.
- PUT keeps the ID from the URL.
- GET /customers/{id}/feedback returns only that customer's feedback.
- Existing customers with no feedback receive an empty array.

### Implementation reference

The Customer model and basic GET/POST structure follow the trainer's
desk-api example. Customer lookup was adapted to return 404.
Customer PUT/DELETE and feedback endpoints were added for Part 2
with AI assistance and should be reviewed and understood before submission.

### Testing

Pending. Replace this section with actual requests, status codes and
responses after running Postman.

### Blockers

Build and endpoint testing are pending.


## ResponseEntity and Streams — #595

### ResponseEntity

ResponseEntity lets the controller return a response body and an
HTTP status together. The service finds or changes employees,
and the controller chooses the response based on the result.

### 201 compared with 202

201 Created means the request succeeded and created a resource.
202 Accepted means the request was accepted, but processing has
not finished yet.

My POST adds the employee immediately, so I use 201 Created.

Source:
https://www.rfc-editor.org/rfc/rfc9110.html#section-15.3.2
https://www.rfc-editor.org/rfc/rfc9110.html#section-15.3.3

### Stream practice

filter keeps the employees that match a condition, such as names
starting with S.

map changes each employee into another value, such as their name.

findFirst returns the first match inside an Optional. I check
whether it contains an employee before using get().

### Existing safeguard

Delete all still requires the exact query value confirm=true.
Without it, the API returns 400 and keeps the employees.

### Testing

Pending: record actual Postman statuses and response bodies here.
Also include the actual output from StreamPractice.

### Blockers

Testing is pending. Record any exact errors here.
After successful testing, replace this with No blockers and one
thing that was harder than expected.

## Request and Response DTOs — #682

A data transfer object (DTO) defines the fields that travel between the client and the API.
The request DTO lists what the client can send. The response DTO lists what the API sends back.
On both create endpoints, the server generates the resource ID. Sending `"id":"client-choice"`
does not set the customer or feedback ID. A feedback request can still send `customerId` to
link the feedback to an existing customer.

`CustomerResponse.setMessage(...)` returns the same response object. The customer controller
uses that method in a chain when it builds its response, following the pattern practised in
[Part 1 (#681)](https://github.com/CodelineAtyab/RedStackExperimentProject/issues/681).

Reference — [Trainer's desk-api example, commit 43687de](https://github.com/CodelineAtyab/RedStackExperimentProject/tree/43687de/experiments_area/from_atyab/desk-api).

### Verification

`mvn clean package` passed. The Postman collection ran locally through Newman with
8 requests and 16 passing assertions.

The customer POST sent `{"id":"client-choice","name":"Sara"}`. The feedback POST sent
`{"id":"client-choice","message":"Great service","customerId":"309c75e5-a2b9-44af-a14e-619da2273f27"}`. The last feedback POST sent
`{"message":"Invalid customer","customerId":"client-choice"}`.

| Request | HTTP status | Observed response |
| --- | --- | --- |
| `POST /customers` | 201 Created | `{"id":"309c75e5-a2b9-44af-a14e-619da2273f27","name":"Sara","message":"Created"}` |
| `GET /customers/{customerId}` | 200 OK | `{"id":"309c75e5-a2b9-44af-a14e-619da2273f27","name":"Sara","message":"Customer exists"}` |
| `GET /customers/client-choice` | 404 Not Found | `{"id":null,"name":null,"message":"Customer client-choice not found"}` |
| `POST /feedback` | 201 Created | `{"id":"f958cf6a-2ace-40e0-81aa-1f0dc55f9331","message":"Great service","customerId":"309c75e5-a2b9-44af-a14e-619da2273f27"}` |
| `GET /feedback/{feedbackId}` | 200 OK | `{"id":"f958cf6a-2ace-40e0-81aa-1f0dc55f9331","message":"Great service","customerId":"309c75e5-a2b9-44af-a14e-619da2273f27"}` |
| `GET /feedback/client-choice` | 404 Not Found | `{"id":null,"message":"Feedback client-choice not found","customerId":null}` |
| `POST /feedback` with unknown customer | 400 Bad Request | `{"timestamp":"2026-11-29T06:04:12.314Z","status":400,"error":"Bad Request","message":"Cannot save feedback: customer does not exist.","path":"/feedback"}` |
| `GET /customers/{customerId}/feedback` | 200 OK | `[{"customerId":"309c75e5-a2b9-44af-a14e-619da2273f27","id":"f958cf6a-2ace-40e0-81aa-1f0dc55f9331","message":"Great service"}]` |

### Blockers

No blockers. The part that took the most care was separating the feedback's generated ID
from the customer ID supplied with the feedback request.

The DTO changes and verification notes were prepared with AI assistance.

## Service Unit Tests — #708

| Service | Tests passed |
| --- | ---: |
| `CustomerService` | 8 |
| `EmployeeService` | 8 |
| `FeedbackService` | 11 |

Each test class creates fresh service instances with `new` in `@BeforeEach`.
`FeedbackService` now receives its `CustomerService` through its constructor.
This lets the tests use a real in-memory customer store without a Spring context.

No bugs found. One detail the tests confirmed is that an unknown employee ID
returns `null`, while unknown customer and feedback IDs throw a
`ResponseStatusException` with status 404.

No blockers.

Maven output from `mvn -B -f experiments_area/from_abdullah/EmployeesApi/pom.xml clean test`

```text
[INFO] Tests run: 27, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The packaged API started successfully. `POST /customers` and `POST /feedback`
both returned 201, and the feedback response contained the created customer's ID.

Reference — [The trainer's FeedbackServiceTest](https://github.com/CodelineAtyab/RedStackExperimentProject/blob/feature/our-first-rest-api/experiments_area/from_atyab/desk-api/src/test/java/com/reddesk/desk_api/service/FeedbackServiceTest.java).

The tests, constructor wiring, and verification notes were prepared with AI assistance.
