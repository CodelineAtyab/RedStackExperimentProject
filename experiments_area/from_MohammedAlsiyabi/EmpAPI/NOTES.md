# NOTES - #709 Controller status codes

Project: EmpAPI (Spring Boot, Maven, data in memory)
Author: Mohammed Alsiyabi
Related tickets: #595 (ResponseEntity) and #682 (DTOs)

## 1. Controllers and methods I refactored

### CustomerController (`/customers`)

| # | HTTP | Path | Method | Success | Errors |
|---|------|------|--------|---------|--------|
| 1 | GET | /customers | getAllCustomers | 200 | - |
| 2 | GET | /customers/{id} | getSpecificCustomer | 200 | 404 |
| 3 | POST | /customers | registerCustomer | 201 | 400 |
| 4 | PATCH | /customers/{id} | updateCustomer | 200 | 400, 404 |
| 5 | DELETE | /customers/{id} | deleteCustomer | 202 | 404 |
| 6 | DELETE | /customers | deleteAllCustomers | 202 | - |

### FeedbackController (`/feedback`)

| # | HTTP | Path | Method | Success | Errors |
|---|------|------|--------|---------|--------|
| 1 | GET | /feedback | getAllFeedback | 200 | - |
| 2 | GET | /feedback/{id} | getFeedback | 200 | 404 |
| 3 | POST | /feedback | addFeedback | 201 | 400 |
| 4 | PATCH | /feedback/{id} | updateFeedback | 200 | 400, 404 |
| 5 | DELETE | /feedback/{id} | deleteFeedback | 202 | 404 |
| 6 | DELETE | /feedback | deleteAllFeedback | 202 | - |

Every method in both controllers returns a `ResponseEntity`.

## 2. What I changed

- In `FeedbackController.addFeedback`, an unknown `customerId` used to return 404. Now it returns 400, because the wrong value is inside the body.
- I added checks for a blank `text`, a missing `rating` and a missing `customerId` (all 400).
- In `CustomerController.registerCustomer`, a blank or missing `name` returns 400.
- Both controllers only had POST and GET one. I added GET all, PATCH, DELETE one and DELETE all, so I could test 200 (list), update and 202.
- I changed `rating` in `FeedbackRequest` from `int` to `Integer`. A missing rating is now `null` and gives 400. Before, it became `0` without any error.
- In the services, the new methods return `null` or `false` when the id does not exist, so there are no 500 errors.
- The 400 checks come first, then the 404 check, then the real work.

## 3. Testing results (terminal, curl)

I started the app with `mvn spring-boot:run` and tested with `curl -i`. These are the status codes I got.

### Customers

| Request | Status | Message |
|---|---|---|
| GET /customers | 200 | `[]` |
| POST /customers `{"name":"Sara"}` | 201 | Created (id c1) |
| POST /customers `{"name":""}` | 400 | name is required |
| GET /customers/c1 | 200 | Customer exists |
| GET /customers/nope | 404 | Customer nope not found |
| PATCH /customers/c1 `{"name":"Sara2"}` | 200 | Updated |
| PATCH /customers/nope `{"name":"x"}` | 404 | Customer nope not found |
| PATCH /customers/c1 `{}` | 400 | name is required |
| DELETE /customers/c1 | 202 | Customer c1 deleted |
| DELETE /customers/c1 (again) | 404 | Customer c1 not found |
| DELETE /customers | 202 | All customers deleted |
| GET /customers (after delete all) | 200 | `[]` |

### Feedback

| Request | Status | Message |
|---|---|---|
| POST /feedback `{"customerId":"c1","text":"Great","rating":5}` | 201 | Created (id f1) |
| POST /feedback `{"customerId":"c1","text":"","rating":5}` | 400 | text is required |
| POST /feedback `{"customerId":"c1","text":"Great"}` | 400 | rating is required |
| POST /feedback `{"text":"Great","rating":5}` | 400 | customerId is required |
| POST /feedback `{"customerId":"nope","text":"Great","rating":5}` | 400 | customer nope does not exist |
| POST /feedback `{"customerId":"c1","text":"Great","rating":"abc"}` | 400 | Spring default error body |
| GET /feedback | 200 | list with f1 |
| GET /feedback/f1 | 200 | Feedback exists |
| GET /feedback/nope | 404 | Feedback nope not found |
| PATCH /feedback/f1 `{"text":"x","rating":4}` | 200 | Updated |
| PATCH /feedback/nope `{"text":"x","rating":4}` | 404 | Feedback nope not found |
| PATCH /feedback/f1 `{"text":"","rating":4}` | 400 | text is required |
| DELETE /feedback/f1 | 202 | Feedback f1 deleted |
| DELETE /feedback/f1 (again) | 404 | Feedback f1 not found |
| DELETE /feedback | 202 | All feedback deleted |
| GET /feedback (after delete all) | 200 | `[]` |

Summary for each controller:

| Code | Customers | Feedback |
|---|---|---|
| 200 | yes | yes |
| 201 | yes | yes |
| 202 | yes | yes |
| 400 | yes | yes |
| 404 | yes | yes |

I saw no 500 error in any request.

Example of the terminal output (one 404 answer):

```
HTTP/1.1 404
Content-Type: application/json

{"id":"nope","name":null,"message":"Customer nope not found"}
```

## 4. 202 vs 200 vs 204 for DELETE

- 200 OK: the delete is done and the response has a body, for example a message.
- 204 No Content: the delete is done and there is nothing to send back.
- 202 Accepted: the server received the request, but the delete may not be finished yet (for example it is queued and done later).

Source: RFC 9110, section 9.3.5 (DELETE). It says a successful DELETE should return 200 if the response describes the status, 202 if the action will probably succeed but has not been done yet, and 204 if the action is done and there is no more information. I also read the MDN page for 202 Accepted.

In a real API I would choose 204 (or 200 if I want to send a message). In my project the item is removed right away from memory, so saying "accepted, not done yet" with 202 would be misleading. 202 fits only when the delete happens later in the background. In this task I used 202 only because it is the team convention.

## 5. 400 vs 404 in my own words

404 means the thing I asked for in the URL does not exist, for example `GET /feedback/nope`. The request is fine, but that id is not there.

400 means the request itself is wrong. Something in the body is missing or points to something that does not exist, for example a blank `text`, or a `customerId` that is not a real customer. The URL is fine, but what I sent is not.

## 6. Extra observation (wrong value type)

My project has no enum, so I could not send `"type":"ANGRY"`. I tested the same idea by sending `"rating":"abc"` (text where a number is expected).

I got **400 Bad Request**. The body was Spring's own default answer (`timestamp`, `status`, `error`, `path`), not one of my messages. This happens because Spring cannot convert `"abc"` into a number while reading the JSON. It throws an error (`HttpMessageNotReadableException`) and answers 400 by itself before my controller method runs.

## 7. Blockers

Blocker: when I ran `./mvnw spring-boot:run` I got `zsh: no such file or directory: ./mvnw`. My project does not have the Maven wrapper.
Fix: I used `mvn spring-boot:run` instead, because Maven is installed on my Mac. The app started and worked.

The hardest part was understanding that an unknown id in the body is 400, while an unknown id in the URL is 404.