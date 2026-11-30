# NOTES: Request and Response DTOs (Part 2, Part 1 is #681)

## What is a DTO?
A DTO (Data Transfer Object) is a simple class that only carries data between the client and my API. It has fields, a constructor and getters or setters, but no logic. It is not my model class. It is only the shape of the JSON that goes in or out.

## Why request and response are kept separate
- The **request DTO** is what I use in `@RequestBody`. It has only the fields the client is allowed to send. For example, `CustomerRequest` has only `name`.
- The **response DTO** is what I return. It has only the fields the client is allowed to see, plus a message. For example, `CustomerResponse` has `id`, `name` and `message`.
- The two are different because the client should send less than it receives. The server makes the `id`, and the response carries a message that the model does not have.
- My model (`Customer`, `Feedback`) can change later without breaking the API, because the client only knows the DTOs.

## What I changed
- `POST /customers` takes `CustomerRequest` and returns `CustomerResponse` with 201.
- `GET /customers/{id}` returns `CustomerResponse` with 200, or 404 with a "not found" message.
- `POST /feedback` takes `FeedbackRequest` and returns `FeedbackResponse` with 201, or 400 if the `customerId` does not exist.
- `GET /feedback/{id}` returns `FeedbackResponse` with 200, or 404.
- `CustomerResponse.setMessage(...)` and `FeedbackResponse.setStatus(...)` return `this`, so the controller can chain them (from #681).
- I convert request DTO to model, and model to response DTO, by hand in the controller.

## One thing the client can no longer send or see
The client can no longer send its own `id`. Before, `POST /customers` used whatever `id` was in the JSON. Now the server creates it (`c1`, `c2`, ...), and the request DTO has no `id` field. If the client sends one, it is ignored.

## Source I used
<!-- WRITE YOUR REAL SOURCE HERE (link or book or video you actually read) -->

## Blockers
No blockers.
Harder than expected: <!-- WRITE YOUR OWN ONE THING HERE -->

## Postman results
<!-- Paste your REAL results here after testing: request, JSON response, status code. -->

| # | Request | Expected status | Actual status | Actual JSON |
|---|---|---|---|---|
| 1 | `POST /customers` `{"name":"Sara"}` | 201 | | |
| 2 | `GET /customers/c1` | 200 | | |
| 3 | `GET /customers/99` | 404 | | |
| 4 | `POST /feedback` `{"message":"Great","customerId":"c1"}` | 201 | | |
| 5 | `GET /feedback/f1` | 200 | | |
| 6 | `POST /feedback` with unknown `customerId` | 400 | | |

---

# NOTES: Service unit tests (#708)

## Tests per service
| Service | Tests written |
|---|---|
| `CustomerService` | 6 |
| `EmployeeService` | 14 |
| `FeedbackService` | 11 |
| **Total** | **31** |

## What I skipped and why
- `FeedbackService.customerExists(...)` is not tested. It uses `@Autowired CustomerService`, which is `null` when I create the service with plain `new` (no Spring).
- `CustomerService` has no `update` or `deleteOne` yet (they are still a TODO), so there was nothing to test for them.
- No service has `@PostConstruct` dummy data, so there was nothing to call by hand.

## One bug or surprise the tests showed
No bugs found. All 31 tests passed.

While reading the code I noticed two possible problems that the tests do not cover:
- `getAll()` returns the internal list itself, so a caller could change it.
- `getOne`, `update` and `deleteOne` call `getId().equals(id)`, which would throw a `NullPointerException` if a stored object had a null id.

## Blockers
No blockers.
Harder than expected: <!-- WRITE YOUR OWN ONE THING HERE -->

## Maven result
Command: `mvn test`

```
Running org.example.tests.CustomerServiceTest
Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
Running org.example.tests.EmployeeServiceTest
Tests run: 14, Failures: 0, Errors: 0, Skipped: 0
Running org.example.tests.FeedbackServiceTest
Tests run: 11, Failures: 0, Errors: 0, Skipped: 0

Results:
Tests run: 31, Failures: 0, Errors: 0, Skipped: 0

BUILD SUCCESS
Total time: 6.915 s
Finished at: 2026-11-30T14:21:59+04:00
```
<!-- If you move the tests to org.example.services and run again, update the three "Running" lines. -->

---

# NOTES: Status codes in every controller (#709)

## Refactor checklist (every controller and method)
| Controller | Method | HTTP + path | Success | Error answers |
|---|---|---|---|---|
| `CustomerController` | `getAll` | `GET /customers` | 200 (empty list too) | none |
| | `getOne` | `GET /customers/{id}` | 200 | 404 |
| | `create` | `POST /customers` | 201 | 400 (name blank) |
| | `getFeedbackOfCustomer` | `GET /customers/{id}/feedback` | 200 | 404 |
| `FeedbackController` | `getAll` | `GET /feedback` | 200 (empty list too) | none |
| | `getOne` | `GET /feedback/{id}` | 200 | 404 |
| | `create` | `POST /feedback` | 201 | 400 (message or customerId blank, customer does not exist) |
| | `update` | `PUT /feedback/{id}` | 200 | 400 (same checks), 404 |
| | `deleteOne` | `DELETE /feedback/{id}` | 202 | 404 |
| `EmployeeController` | `getAll` | `GET /employees` | 200 (empty list too) | none |
| | `getOne` | `GET /employees/{id}` | 200 | 404 |
| | `create` | `POST /employees` | 201 | 400 (id, name or role blank) |
| | `update` | `PUT /employees/{id}` | 200 | 400 (name or role blank), 404 |
| | `deleteOne` | `DELETE /employees/{id}` | 202 | 404 |
| | `deleteAll` | `DELETE /employees?confirm=true` | 202 | 400 (no `confirm=true`) |

`CustomerController` has no update or delete yet (still a TODO), so there is nothing to refactor for those.

## 202 vs 200 vs 204 for DELETE
- **200 OK**: the request worked and the response has a body. My GET and PUT methods use it.
- **202 Accepted**: the server received the request, but the work may not be finished yet. It could be done later, for example in the background, and it could still fail.
- **204 No Content**: the request worked and the response has no body at all. It is a common answer for DELETE.

In this task I use 202 for DELETE because it is the team default. My deletes happen right away in memory, so the work is already finished when I answer. In a real API I would choose **204** (or 200 with a message if the client needs one), because 202 tells the client "not finished yet", which is not true here. I would use 202 only if the delete were really queued and done later.

Source I used: <!-- WRITE THE REAL SOURCE YOU READ. For example the MDN page "HTTP response status codes" (developer.mozilla.org) which describes 200, 202 and 204. Only name it if you really read it. -->

## 400 vs 404 in my own words
- **404 Not Found**: the `id` in the URL does not exist. I asked for something that is not there. Example: `GET /customers/99` when there is no customer 99.
- **400 Bad Request**: the request itself is wrong. A required field is missing or blank, or a value inside the body points to something that does not exist. Example: `POST /feedback` with `"customerId":"nope"`.
- Rule I use: a wrong id in the **URL** is 404, a wrong value in the **body** is 400. So `PUT /feedback/99` with a good body gives 404, but `PUT /feedback/99` with a blank message gives 400, because I check the body first.

## What happened with "type":"ANGRY"
My project has no enum field (`Feedback` has `message` and `customerId`), so I could not send `"type":"ANGRY"` and I did not test it.

What I expect: **400 Bad Request**. Spring reads the JSON before my controller method runs. If the value is not one of the enum constants, Spring cannot convert it, so it rejects the request by itself and my method is never called.
<!-- This is an expectation, not a result. If your trainer gives you an enum to test with, replace this with the status code you really got. -->

## Blockers
No blockers.
Harder than expected: <!-- WRITE YOUR OWN ONE THING HERE -->

## Postman results
Run the requests in this order (restart the app first, so the ids start at `c1`, `f1`). The "Expected" columns come from reading my code. The "Actual" columns are for the real results from Postman, which I fill in after testing.

| # | Request | Expected status | Expected body | Actual status | Actual body |
|---|---|---|---|---|---|
| 1 | `GET /customers` | 200 | `[]` | | |
| 2 | `POST /customers` `{"name":"Sara"}` | 201 | `{"id":"c1","name":"Sara","message":"Created"}` | | |
| 3 | `POST /customers` `{"name":""}` | 400 | `{"id":null,"name":null,"message":"name is required"}` | | |
| 4 | `GET /customers/c1` | 200 | `{"id":"c1","name":"Sara","message":"Customer exists"}` | | |
| 5 | `GET /customers/99` | 404 | `{"id":null,"name":null,"message":"Customer 99 not found"}` | | |
| 6 | `GET /customers/c1/feedback` | 200 | `[]` | | |
| 7 | `GET /customers/99/feedback` | 404 | `Customer 99 not found` | | |
| 8 | `GET /feedback` | 200 | `[]` | | |
| 9 | `POST /feedback` `{"message":"Great","customerId":"c1"}` | 201 | `{"id":"f1","message":"Great","customerId":"c1","status":"Created"}` | | |
| 10 | `POST /feedback` `{"message":"","customerId":"c1"}` | 400 | `{"id":null,"message":"","customerId":"c1","status":"message is required"}` | | |
| 11 | `POST /feedback` `{"message":"Great"}` | 400 | `{"id":null,"message":"Great","customerId":null,"status":"customerId is required"}` | | |
| 12 | `POST /feedback` `{"message":"Great","customerId":"nope"}` | 400 | `{"id":null,"message":"Great","customerId":"nope","status":"customer nope does not exist"}` | | |
| 13 | `GET /feedback/f1` | 200 | `{"id":"f1","message":"Great","customerId":"c1","status":"Feedback exists"}` | | |
| 14 | `GET /feedback/99` | 404 | `{"id":null,"message":null,"customerId":null,"status":"Feedback 99 not found"}` | | |
| 15 | `PUT /feedback/f1` `{"message":"Updated","customerId":"c1"}` | 200 | `{"id":"f1","message":"Updated","customerId":"c1","status":"Updated"}` | | |
| 16 | `PUT /feedback/f1` `{"message":"","customerId":"c1"}` | 400 | `{"id":null,"message":"","customerId":"c1","status":"message is required"}` | | |
| 17 | `PUT /feedback/99` `{"message":"x","customerId":"c1"}` | 404 | `{"id":null,"message":null,"customerId":null,"status":"Feedback 99 not found"}` | | |
| 18 | `DELETE /feedback/f1` | 202 | `Feedback f1 deleted` | | |
| 19 | `DELETE /feedback/f1` (again) | 404 | `Feedback f1 not found` | | |
| 20 | `GET /employees` | 200 | `[]` | | |
| 21 | `POST /employees` `{"id":"e1","name":"Ali","role":"Developer"}` | 201 | `{"id":"e1","name":"Ali","role":"Developer"}` | | |
| 22 | `POST /employees` `{"id":"e2","role":"Tester"}` | 400 | `name is required` | | |
| 23 | `GET /employees/e1` | 200 | `{"id":"e1","name":"Ali","role":"Developer"}` | | |
| 24 | `GET /employees/99` | 404 | `Employee 99 not found` | | |
| 25 | `PUT /employees/e1` `{"name":"Ali Said","role":"Lead"}` | 200 | `{"id":"e1","name":"Ali Said","role":"Lead"}` | | |
| 26 | `PUT /employees/e1` `{"name":"Ali Said","role":""}` | 400 | `role is required` | | |
| 27 | `PUT /employees/99` `{"name":"X","role":"Y"}` | 404 | `Employee 99 not found` | | |
| 28 | `DELETE /employees/e1` | 202 | `Employee e1 deleted` | | |
| 29 | `DELETE /employees/e1` (again) | 404 | `Employee e1 not found` | | |
| 30 | `DELETE /employees` | 400 | `Nothing was deleted. Add ?confirm=true to delete all employees.` | | |
| 31 | `DELETE /employees?confirm=true` | 202 | `All employees deleted` | | |

Notes on reading the results:
- Fields that are `null` appear in the JSON because that is Spring Boot's default.
- Messages shown without braces are plain text, not JSON.
- Restarting the app resets all data and the id counters.

## Build test (`mvn test`) result
Command: `mvn test`

```
Results:
Tests run: 0, Failures: 0, Errors: 0, Skipped: 0

BUILD SUCCESS
Total time: 7.104 s
Finished at: 2026-11-30T15:22:57+04:00
```

**Why there are 0 tests:** this ticket (#709) only changes the controllers, and it does not ask for unit tests (unit tests for controllers are "not needed" in the ticket). The `mvn test` run on this branch found no test classes to run, so Maven reports `Tests run: 0`. It is still `BUILD SUCCESS`, which shows that the project compiles without errors. The 31 service tests belong to #708 and their result is in the #708 section above.
