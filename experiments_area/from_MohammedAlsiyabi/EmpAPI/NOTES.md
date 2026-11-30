# Request and Response DTOs: notes (Part 2, follows #681)

## What is a DTO?
A DTO (Data Transfer Object) is a simple class that only carries data between
the client and my API. It has fields and a constructor, but no logic. It is not
my model class. It is just the shape of the JSON that comes in or goes out.

## Why are request and response kept separate?
- The **request DTO** has only the fields the client is allowed to send.
- The **response DTO** has only the fields the client is allowed to see.
- These are not the same. The client should not choose the `id` (the server
  creates it), and the response adds a `message` that the client never sends.
- My internal model can change later without breaking the API, because the
  client only knows about the DTOs.

## What I built
| Endpoint | Request DTO | Response DTO |
|---|---|---|
| POST /customers, GET /customers/{id} | `CustomerRequest` (name) | `CustomerResponse` (id, name, message) |
| POST /feedback, GET /feedback/{id} | `FeedbackRequest` (customerId, text, rating) | `FeedbackResponse` (id, customerId, text, rating, message) |

In the controller I convert by hand: request DTO -> model, then model -> response
DTO. Every endpoint returns the response DTO inside a `ResponseEntity` (201 for
create, 200 for get, 404 when not found). No endpoint accepts or returns the
model class.

## Chained method (from #681)
`setMessage(...)` in both response DTOs returns `this`, so the controller can
build the response in one line:
`new CustomerResponse(saved.getId(), saved.getName()).setMessage("Created")`

## One thing the client can no longer send or see
**Send:** the client can no longer choose the `id`. I tested it:
```
POST /customers {"name":"Omar","id":"hacked"}
-> 201 {"id":"c2","name":"Omar","message":"Created"}
```
The `id` I sent was ignored and the server made `c2` itself, because
`CustomerRequest` has no `id` field.

**See:** the model has internal fields (`internalNote` in `Customer`, `reviewed`
in `Feedback`). They are not in any response DTO, so the client never sees them.

## Testing (curl, server on localhost:8080)
| # | Request | Status | Response JSON |
|---|---|---|---|
| 1 | POST /customers `{"name":"Sara"}` | 201 | `{"id":"c1","name":"Sara","message":"Created"}` |
| 2 | GET /customers/c1 | 200 | `{"id":"c1","name":"Sara","message":"Customer exists"}` |
| 3 | GET /customers/99 | 404 | `{"id":"99","name":null,"message":"Customer 99 not found"}` |
| 4 | POST /feedback `{"customerId":"c1","text":"Great service","rating":5}` | 201 | `{"id":"f1","customerId":"c1","text":"Great service","rating":5,"message":"Created"}` |
| 5 | GET /feedback/f1 | 200 | `{"id":"f1","customerId":"c1","text":"Great service","rating":5,"message":"Feedback exists"}` |
| 6 | GET /feedback/zz | 404 | `{"id":"zz","customerId":null,"text":null,"rating":0,"message":"Feedback zz not found"}` |
| 7 | POST /customers `{"name":"Omar","id":"hacked"}` | 201 | `{"id":"c2","name":"Omar","message":"Created"}` |

## Source
- Trainer's `CustomerResponse.java` and `CustomerController.java`
  (branch `feature/our-first-rest-api`, commit `43687de`)

## Blockers
1. Compile error when I first ran `mvn spring-boot:run`:
```
[ERROR] .../EmpApiApplication.java:[9,31] cannot find symbol
  symbol:   class DeskApiApplication
  location: class com.redstack.deskapi.EmpApiApplication
```
Cause: I renamed my main class to `EmpApiApplication`, but line 9 still said
`DeskApiApplication.class`. Fixed by changing it to `EmpApiApplication.class`.

2. After that every URL returned `404 Not Found` (`"path":"/customers"`).
   Cause: some files still had `package com.redstack.deskapi...`, but my main class
   is in `com.example.empapi`. Spring Boot only scans the main class's package and
   the packages under it, so it did not find my controllers. Fixed by changing all
   package names to `com.example.empapi`.
3. First `mvn test` gave 100 compile errors, for example:
      [ERROR] .../src/main/java/com/example/empapi/service/CustomerServiceTest.java:[4,29]
      package org.junit.jupiter.api does not exist
      Cause: my test files were in src/main/java. Tests must be in src/test/java,
      because JUnit is only available to test code. Fixed by moving them.

4. The same run also showed:
   [ERROR] .../EmpApiApplication.java:[3,32] package org.springframework.boot does not exist
   Cause: my pom.xml dependencies were broken after I added the test
   dependency. Fixed by putting both dependencies inside <dependencies>.

