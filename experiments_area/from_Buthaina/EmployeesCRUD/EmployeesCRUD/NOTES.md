# Employee Service Refactoring

## What I learned

I learned that the service class contains the business logic, while the controller handles HTTP requests. A Spring Bean is an object managed by Spring. The `@Autowired` annotation allows Spring to connect the controller to the service automatically without creating an object manually.

## Implementation

I selected the Employee resource for this task.

- Created `EmployeeService.java` using `@Service`.
- Moved the ArrayList and all CRUD logic to the service.
- Connected the controller to the service using `@Autowired`.
- Kept the controller simple.
- Kept the original response status codes unchanged.

## Postman Testing

| Operation | Result |
|---|---|
| Create employee | Passed |
| Get all employees | Passed |
| Get employee by ID | Passed |
| Update employee | Passed |
| Delete employee by ID | Passed |
| Delete all employees | Passed |

All six endpoints worked successfully after refactoring.

## Challenges

The hardest part was moving the methods from the controller to the service without making duplicate methods. I fixed some issues with brackets and missing imports with guidance from ChatGPT.

## Blockers

No current blockers.
---

## Part 2 — ResponseEntity and Streams (#595)

### Blockers

I received the following error:

`Incompatible types. Found: 'boolean', required: 'org.springframework.http.ResponseEntity<java.lang.String>'`

This happened because I changed the return type in EmployeeService to boolean, but EmployeeController was still expecting ResponseEntity.
### Section A — Postman Testing Results

| Method | Endpoint | Status |
|---|---|---|
| POST | /employees | 201 Created |
| GET | /employees | 200 OK |
| GET | /employees/1 | 200 OK |
| PUT | /employees/1 | 200 OK |
| GET | /employees/99 | 404 Not Found |
| PUT | /employees/99 | 404 Not Found |
| DELETE | /employees/1 | 200 OK |
| GET | /employees/1 (after deletion) | 404 Not Found |
| DELETE | /employees/1 (already deleted) | 404 Not Found |
| DELETE | /employees?confirm=true | 200 OK |
| GET | /employees (empty list) | 200 OK |

All endpoints were tested successfully using Postman.
### What I learned

--ResponseEntity--

ResponseEntity allows me to return the response body and HTTP status code from the controller.

--201 vs 202--

- 201 Created means the request was successful and a new resource was created.
- 202 Accepted means the request was accepted, but processing is not completed yet.

Source: RFC 9110, Sections 15.3.2 and 15.3.3.

**Java Streams**

- filter(): Selects items that match a condition.
- map(): Transforms items into another value.
- findFirst(): Returns the first item from the stream as an Optional.
- Optional: Represents a value that may or may not exist.

Streams helped me process the employee list without using traditional loops. The original list was not changed.

### Blocker solutions

I solved the ResponseEntity return type error by checking the boolean result in the controller and returning the correct HTTP response.

I also placed Task 3 before declaring the employees list. I fixed this by moving Task 3 after Task 2.
### Section B — Java Streams Testing Results

**Task 1: Developers**

[PracticeEmployee[id=1, name=Sara, role=Developer], PracticeEmployee[id=2, name=Ali, role=Developer]]

**Task 2: Employee names**

[Sara, Ali, Noor]

**Task 3: Developer names**

[Sara, Ali]

**Task 4: Find employee by ID**

Employee found: Ali

Employee not found

All four stream exercises worked successfully.

I used ChatGPT guidance to understand Java Streams and fix coding errors.
