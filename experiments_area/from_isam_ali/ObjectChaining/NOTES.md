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
The trainer's `CustomerResponse.java` (branch `feature/our-first-rest-api`, folder `experiments_area/from_atyab/desk-api`).

## Blockers
No blockers.
Harder than expected: my DTO classes were first in one `dto` package, and I had to move them into `request` and `response` packages and fix the imports in the controllers.

## Postman results
The requests for this ticket (customers and feedback) are part of the collection `postman/desk-api-709.postman_collection.json`. Result: see the #709 section below.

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
Harder than expected: when I put the test classes in the `services` package inside `src/main/java`, the JUnit imports (`Assertions`, `Test`, `BeforeEach`) turned red. JUnit is only available in `src/test/java`, so the tests have to be in a `services` package under `src/test/java`, not under `src/main/java`.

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

Source I used: MDN Web Docs, "HTTP response status codes" (https://developer.mozilla.org/en-US/docs/Web/HTTP/Status), the pages for 200, 202 and 204.

## 400 vs 404 in my own words
- **404 Not Found**: the `id` in the URL does not exist. I asked for something that is not there. Example: `GET /customers/99` when there is no customer 99.
- **400 Bad Request**: the request itself is wrong. A required field is missing or blank, or a value inside the body points to something that does not exist. Example: `POST /feedback` with `"customerId":"nope"`.
- Rule I use: a wrong id in the **URL** is 404, a wrong value in the **body** is 400. So `PUT /feedback/99` with a good body gives 404, but `PUT /feedback/99` with a blank message gives 400, because I check the body first.

## What happened with "type":"ANGRY"
My project has no enum field (`Feedback` has `message` and `customerId`), so I could not send `"type":"ANGRY"` and I did not test it.

What I expect: **400 Bad Request**. Spring reads the JSON before my controller method runs. If the value is not one of the enum constants, Spring cannot convert it, so it rejects the request by itself and my method is never called.

## Blockers
No blockers.
Harder than expected: my `application.properties` had a wrong `server.address` value (`localessam`), which is not a real address. I changed it to `localhost` so the app can start.

## Postman results
Collection: `postman/desk-api-709.postman_collection.json` (31 requests, every request checks its expected status code).

| # | Request | Expected status | Expected body (fresh start) |
|---|---|---|---|
| 1 | `GET /customers` | 200 | `[]` |
| 2 | `POST /customers` `{"name":"Sara"}` | 201 | `{"id":"c1","name":"Sara","message":"Created"}` |
| 3 | `POST /customers` `{"name":""}` | 400 | `{"id":null,"name":null,"message":"name is required"}` |
| 4 | `GET /customers/c1` | 200 | `{"id":"c1","name":"Sara","message":"Customer exists"}` |
| 5 | `GET /customers/99` | 404 | `{"id":null,"name":null,"message":"Customer 99 not found"}` |
| 6 | `GET /customers/c1/feedback` | 200 | `[]` |
| 7 | `GET /customers/99/feedback` | 404 | `Customer 99 not found` |
| 8 | `GET /feedback` | 200 | `[]` |
| 9 | `POST /feedback` `{"message":"Great","customerId":"c1"}` | 201 | `{"id":"f1","message":"Great","customerId":"c1","status":"Created"}` |
| 10 | `POST /feedback` `{"message":"","customerId":"c1"}` | 400 | `{"id":null,"message":"","customerId":"c1","status":"message is required"}` |
| 11 | `POST /feedback` `{"message":"Great"}` | 400 | `{"id":null,"message":"Great","customerId":null,"status":"customerId is required"}` |
| 12 | `POST /feedback` `{"message":"Great","customerId":"nope"}` | 400 | `{"id":null,"message":"Great","customerId":"nope","status":"customer nope does not exist"}` |
| 13 | `GET /feedback/f1` | 200 | `{"id":"f1","message":"Great","customerId":"c1","status":"Feedback exists"}` |
| 14 | `GET /feedback/99` | 404 | `{"id":null,"message":null,"customerId":null,"status":"Feedback 99 not found"}` |
| 15 | `PUT /feedback/f1` `{"message":"Updated","customerId":"c1"}` | 200 | `{"id":"f1","message":"Updated","customerId":"c1","status":"Updated"}` |
| 16 | `PUT /feedback/f1` `{"message":"","customerId":"c1"}` | 400 | `{"id":null,"message":"","customerId":"c1","status":"message is required"}` |
| 17 | `PUT /feedback/99` `{"message":"x","customerId":"c1"}` | 404 | `{"id":null,"message":null,"customerId":null,"status":"Feedback 99 not found"}` |
| 18 | `DELETE /feedback/f1` | 202 | `Feedback f1 deleted` |
| 19 | `DELETE /feedback/f1` (again) | 404 | `Feedback f1 not found` |
| 20 | `GET /employees` | 200 | `[]` |
| 21 | `POST /employees` `{"id":"e1","name":"Ali","role":"Developer"}` | 201 | `{"id":"e1","name":"Ali","role":"Developer"}` |
| 22 | `POST /employees` `{"id":"e2","role":"Tester"}` | 400 | `name is required` |
| 23 | `GET /employees/e1` | 200 | `{"id":"e1","name":"Ali","role":"Developer"}` |
| 24 | `GET /employees/99` | 404 | `Employee 99 not found` |
| 25 | `PUT /employees/e1` `{"name":"Ali Said","role":"Lead"}` | 200 | `{"id":"e1","name":"Ali Said","role":"Lead"}` |
| 26 | `PUT /employees/e1` `{"name":"Ali Said","role":""}` | 400 | `role is required` |
| 27 | `PUT /employees/99` `{"name":"X","role":"Y"}` | 404 | `Employee 99 not found` |
| 28 | `DELETE /employees/e1` | 202 | `Employee e1 deleted` |
| 29 | `DELETE /employees/e1` (again) | 404 | `Employee e1 not found` |
| 30 | `DELETE /employees` | 400 | `Nothing was deleted. Add ?confirm=true to delete all employees.` |
| 31 | `DELETE /employees?confirm=true` | 202 | `All employees deleted` |

Notes: fields that are `null` appear in the JSON because that is Spring Boot's default. Messages without braces are plain text. Restarting the app resets all data and the id counters.

Proof (screenshot of the Postman Runner for this collection, status codes visible): <!-- attach the screenshot to the PR -->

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

---

# NOTES: Customer id in a request header (#710)

## Three headers Postman sends by itself
1. `Content-Type` (Postman sets it to `application/json` when I choose raw JSON)
2. `User-Agent` (it names Postman, for example `PostmanRuntime/...`)
3. `Postman-Token` (a random id that Postman adds to every request)

(They show in the Headers tab when I click "hidden". Others are `Host`, `Accept`, `Accept-Encoding`, `Connection` and `Content-Length`.)

## How I read a header in Spring
I put the `@RequestHeader` annotation on a parameter of the controller method and give it the header name. Spring then fills the parameter with the value of that header:

```java
@RequestHeader(value = "X-Customer-Id", required = false) String customerId
```

By default a header is required. If it is missing, Spring stops and answers with an error before my method runs. With `required = false` the header is optional, so the value is `null` when it is missing. Then my own `if` check can answer with my own 400 message.

Source I used: Spring Framework reference, "`@RequestHeader`" (https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-methods/requestheader.html).

## What changed in my code
- `FeedbackRequest` has only `message` now (my project has no `type` and no enum, so there is nothing to check for `type`).
- `POST /feedback` reads the customer id from the `X-Customer-Id` header and the message from the body. It never reads the customer id from the body.
- `PUT /feedback/{id}` is not changed in this task and still takes `customerId` in its body. Because `FeedbackRequest` lost its `customerId`, I made a separate `FeedbackUpdateRequest` (message + customerId) for the PUT.
- Order of checks in POST: header missing/blank (400), message missing/blank (400), customer does not exist (400), then 201.

## Is a header name case-sensitive? (`x-customer-id` in lowercase)
No. HTTP header names are not case-sensitive, so `x-customer-id` works the same as `X-Customer-Id`. In the collection, request 10 sends the lowercase name and expects 201.

## What Spring returns by itself when the required header is missing
With a plain `@RequestHeader("X-Customer-Id") String customerId` (required by default), a request without the header gets **400 Bad Request** from Spring itself. The body is Spring Boot's default error JSON (`timestamp`, `status`, `error`, `path`), without a helpful message about which header is missing.

How I changed it: I set `required = false`, so the value is `null` when the header is missing, and my own `if` check returns 400 with the message `X-Customer-Id header is required`.

## Extra observation: customer id in the body AND in the header
The feedback is linked to the customer in the **header**. `FeedbackRequest` has no `customerId` field, and Spring Boot ignores JSON fields that the class does not have, so the id in the body is dropped. In the collection, request 9 sends header = customer 1 and body `customerId` = customer 2, and checks that the response has customer 1.

## Blockers
No blockers.
Harder than expected: removing `customerId` from `FeedbackRequest` also broke `PUT /feedback/{id}`, because it used the same class. Since the ticket says PUT must stay as it was, I made a separate `FeedbackUpdateRequest` for it.

## Postman results
Collection: `postman/desk-api-710.postman_collection.json` (11 requests, every request checks its expected status code).

| # | Request | Expected status | Expected body (fresh start) |
|---|---|---|---|
| 1 | `POST /customers` `{"name":"Sara"}` (setup) | 201 | `{"id":"c1","name":"Sara","message":"Created"}` |
| 2 | `POST /feedback` header `X-Customer-Id: c1`, body `{"message":"Great"}` | 201 | `{"id":"f1","message":"Great","customerId":"c1","status":"Created"}` |
| 3 | `POST /feedback` no header, body `{"message":"Great"}` | 400 | `{"id":null,"message":"Great","customerId":null,"status":"X-Customer-Id header is required"}` |
| 4 | `POST /feedback` header `X-Customer-Id` with an empty value | 400 | `{"id":null,"message":"Great","customerId":"","status":"X-Customer-Id header is required"}` |
| 5 | `POST /feedback` header `X-Customer-Id: nope` | 400 | `{"id":null,"message":"Great","customerId":"nope","status":"customer nope does not exist"}` |
| 6 | `POST /feedback` header `c1`, body `{"message":""}` | 400 | `{"id":null,"message":"","customerId":"c1","status":"message is required"}` |
| 7 | `POST /feedback` header `c1`, body `{}` | 400 | `{"id":null,"message":null,"customerId":"c1","status":"message is required"}` |
| 8 | `POST /customers` `{"name":"Omar"}` (setup) | 201 | `{"id":"c2","name":"Omar","message":"Created"}` |
| 9 | `POST /feedback` header `c1`, body `{"message":"Hi","customerId":"c2"}` | 201 | `{"id":"f2","message":"Hi","customerId":"c1","status":"Created"}` |
| 10 | `POST /feedback` lowercase `x-customer-id: c1`, body `{"message":"Lowercase"}` | 201 | `{"id":"f3","message":"Lowercase","customerId":"c1","status":"Created"}` |
| 11 | `GET /feedback` | 200 | `[{"id":"f1","message":"Great","customerId":"c1"},{"id":"f2","message":"Hi","customerId":"c1"},{"id":"f3","message":"Lowercase","customerId":"c1"}]` |

Notes: in row 4, Postman may drop a header with an empty value; then the result is the same as row 3. Restarting the app resets all data and the id counters.

Proof (screenshot of the Postman Runner for this collection, with the header and status codes visible): <!-- attach the screenshot to the PR -->