# NOTES – Employee API (#549)

## 1. Implementation Overview

I implemented the Employee API using Spring Boot. The controller supports the following operations:

- **POST `/employees`** – Add a new employee.
- **GET `/employees`** – Retrieve all employees.
- **GET `/employees/{id}`** – Retrieve an employee by ID.
- **PUT `/employees/{id}`** – Update an employee's name using their ID.
- **DELETE `/employees/{id}`** – Delete an employee using their ID.
- **DELETE `/employees?confirm=true`** – Delete all employees, requiring explicit confirmation.

## 2. Handling Missing Employees

For GET, PUT, and DELETE operations involving a specific employee ID, I used Java Streams with `filter()` and `findFirst()` to search for the employee.

If no matching employee is found, the API returns a **404 Not Found** response with an appropriate error message using Spring's `ResponseStatusException`.

I chose this approach to keep the original method return types (`Employee` and `String`) while still handling HTTP error statuses correctly.

## 3. Delete All Confirmation

The DELETE endpoint for removing all employees requires a confirmation query parameter.

- When `confirm=true` is provided, all employees are removed.
- When the parameter is missing or set to `false`, nothing is deleted and the API returns **400 Bad Request** with a clear message.

I used `@RequestParam` with a default value of `false` to handle this requirement.

## 4. Challenges and Learning

During this task, I struggled a little with Java Streams syntax, particularly understanding how `filter()` and `findFirst()` work together to retrieve a specific employee from the list.

I also needed to understand how Spring Boot handles HTTP response statuses, especially how to return a 404 response when an employee cannot be found.

I researched these concepts using online resources and used AI assistance to help me understand the syntax, explore possible solutions, and resolve implementation issues.

Through this task, I gained a better understanding of:

- Java Streams and filtering collections.
- Using `@PathVariable` and `@RequestParam`.
- Handling missing resources.
- HTTP response status codes, particularly 200, 400, and 404.
- Implementing REST API endpoints in Spring Boot.

## 5. Git and Troubleshooting

While pushing my changes to the remote repository, I encountered a Git synchronization issue because the remote branch had changes that were not present in my local branch.

I resolved this by using:

```bash
git pull --rebase origin feature/549-alaa-EmloyeeAPI-Part1
```

This fetched the latest changes from the remote branch and rebased my local commits on top of them, allowing me to synchronize my branch before pushing my changes again.

This helped me understand how Git rebase works and how to resolve synchronization issues when working with remote branches.

## 6. Testing Evidence
 To be found in /api/Results

# Part 2 – Customers and feedback (#550)

The employee endpoints from [Part 1 (#549)](https://github.com/CodelineAtyab/RedStackExperimentProject/issues/549) are in this same Maven project. Customers and feedback are stored in memory. Restarting the application clears both lists, so I create a customer before posting feedback.

## What I reused and changed

- I started with the trainer's `Customer` model and the GET all, GET by ID and POST methods from `CustomerController` in `experiments_area/from_atyab/desk-api` at commit `f3710cf`. I adapted the packages and changed the single-customer lookup to handle missing IDs.
- I wrote the first drafts of customer PUT and DELETE using my employee endpoints as a reference. I used AI feedback and example code to revise them.
- I created the `Feedback` model with `id`, `message` and `customerId`. I used an AI-generated example for the feedback controller, including the customer lookup.

## Part A – Customers

`POST /customers` creates a customer. `GET /customers` returns the list and `GET /customers/{id}` returns one customer. I used `PUT /customers/{id}` to change a name while keeping the original ID, so existing feedback stays linked. `DELETE /customers/{id}` returns the deleted customer.

## Part B – Feedback

Each feedback item has its own `id`, a `message` and a `customerId`. The two IDs serve different purposes. For example, `f1` identifies a feedback item and `c1` identifies the customer who wrote it.

| Request | Result |
| --- | --- |
| `POST /feedback` | Adds the item and returns it. |
| `GET /feedback` | Returns all feedback as a JSON array. |
| `GET /feedback/{id}` | Returns one item by its feedback ID. |
| `PUT /feedback/{id}` | Updates the message and customer reference while preserving the feedback ID. |
| `DELETE /feedback/{id}` | Removes and returns the matching item. |

For both resources, GET, PUT and DELETE by ID return `404 Not Found` if the requested item does not exist.

## Part C – Link feedback to a customer

### 1. Customer validation

Before adding or updating feedback, `FeedbackController` calls `getSpecificCustomer()`. I chose `404 Not Found` for an unknown `customerId` because the referenced customer does not exist. A failed POST adds nothing, and a failed PUT leaves the original feedback unchanged.

### 2. Retrieve feedback for one customer

`GET /customers/{id}/feedback` first checks that the customer exists. Then `FeedbackService.getCustomerFeedback()` uses `stream()` and `filter()` to select the items whose `customerId` matches the path ID.

- An existing customer with no feedback receives `200 OK` and `[]`.
- An unknown customer receives `404 Not Found`.

### 3. Cascade deletion

I chose to delete a customer's feedback when I delete the customer. After finding the customer, `CustomerController` calls `deleteCustomerFeedback(id)`. The service uses `removeIf()` to remove every matching item before the controller removes the customer. This keeps feedback from pointing to a deleted customer and preserves other customers' feedback.

### 4. Dependency injection and the service layer

`FeedbackService` stores the feedback list. Spring injects the same service into both controllers. `CustomerController` uses it to filter and delete feedback. `FeedbackController` uses it to add, read and remove items, and calls `CustomerController` to validate customer IDs. The service has no dependency on either controller, which avoids a circular dependency.

### 5. Postman cascade deletion test

| Step | Request | Observed result |
| --- | --- | --- |
| 1 | `POST /customers` | Created customer `c1`. |
| 2 | [POST /feedback](Results/POST_Feedback_Before_Cascade.png) | Received `200 OK` with feedback `f1`, message `nice` and customer ID `c1`. |
| 3 | [DELETE /customers/c1](Results/DELETE_Customer_Cascade.png) | Received `200 OK` with the deleted customer, Alaa (`c1`). |
| 4 | [GET /feedback](Results/GET_All_Feedback_After_Cascade.png) | Received `200 OK` with `[]`. |

The test passed. Deleting `c1` also removed `f1` without a separate DELETE request for the feedback.

### Additional local HTTP checks

A separate run used two customers and three feedback items to verify that the filter and deletion affected only the intended customer.

| Check | Observed result |
| --- | --- |
| GET feedback for each customer | `c1` returned `f1` and `f2`. Only `f3` appeared for `c2`. |
| POST and PUT with `customerId` set to `nope` | Both returned 404. No new item appeared, and `f1` kept its previous message and customer ID. |
| Delete `c1`, then read all feedback | Only `f3` remained. Individual requests for `f1` and `f2` returned 404. |
| Delete `f3` twice | The first request returned 200 with `f3`. The second returned 404. |

## Postman screenshots

The customer creation and update screenshots come from separate test runs.

| Request | Status | Observed result |
| --- | --- | --- |
| [POST /customers](Results/POST_Customer.png) | 200 | Created Sara with ID `c1`. |
| [GET /customers](Results/GET_All_Customers.png) | 200 | Returned an array containing Sara. |
| [GET /customers/c1](Results/GET_Customer_By_ID.png) | 200 | Returned Sara as a single object. |
| [GET /customers before PUT](Results/GET_All_Customers_Before_PUT.png) | 200 | Returned Alaa (`c1`) and Sare (`c2`). |
| [PUT /customers/c1](Results/PUT_Customer.png) | 200 | Changed Alaa to Alaa Ahmed and kept ID `c1`. |
| [GET /customers after PUT](Results/GET_All_Customers_After_PUT.png) | 200 | Confirmed the new name for `c1`. Sare was unchanged. |
| [PUT /customers/c99](Results/PUT_Customer_Not_Found_404.png) | 404 | Returned `Not Found` for the missing customer. |
| [POST /feedback](Results/POST_Feedback.png) | 200 | Created `f1` for `c1` with the message “Great service!” |
| [PUT /feedback/f1](Results/PUT_Feedback.png) | 200 | Changed the message to “Great service, thank you!” and kept `customerId` as `c1`. |

## Troubleshooting and lessons learned

The hardest part was understanding what `ResponseEntity.ok(foundCustomer).getBody()` returns. Calling `getBody()` extracts the customer and discards the response headers and status. Returning the customer directly gave me the JSON and `200 OK` I wanted.

**Open issue with error messages.** The controllers set the reason to `Customer not found` or `Feedback not found`, but the response body only shows `"error": "Not Found"`. For example, an unknown `customerId` on `POST /feedback` returns 404 without identifying the missing customer in the JSON.
