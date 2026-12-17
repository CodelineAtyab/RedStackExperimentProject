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

# Part 1 – Employee service (#594)

The service layer moved the in-memory employee list and the add, find, update and delete operations out of the controller. Spring injected `EmployeesServices` using `@Autowired`. In this version, the service checked the confirmation flag before clearing the list. The earlier [delete error screenshot](Results/DELETE_Error.png) records that behavior.

# Part 2 – Employee status codes and streams (#595)

This section describes the current API. The earlier notes and employee screenshots record the previous behavior, including the confirmation parameter for deleting all employees.

## Section A – HTTP responses

Part 1 (#594) moved the employee list and operations into a Spring service. In Part 2, Spring injects `EmployeeServices` into `EmployeeControllers` with `@Autowired`. The service decides whether an employee exists. The controller uses `ResponseEntity` to send the HTTP status and the response body together.

- GET and PUT by ID use an `Optional<Employee>`. A match returns 200 with the employee. An empty result returns 404 with a message such as `Employee 99 not found`.
- For `DELETE /employees/{id}`, the service calls `getEmployeeById(id).orElse(null)`. If it finds an employee, it removes that employee from the list and returns `true`. If the lookup returns `null`, the service returns `false`. The controller responds with 200 for a successful deletion and 404 if the ID is missing or has already been deleted.
- `DELETE /employees` clears the in-memory list immediately and returns 200 with a confirmation message. It no longer requires `?confirm=true`. A subsequent GET returns 200 and `[]`.

### Why POST returns 201

The service adds the employee to the list before the controller responds. The client can retrieve the employee immediately, so the response is **201 Created**. **202 Accepted** applies when the server has accepted a request but processing is still incomplete. See [RFC 9110 §15.3.2](https://www.rfc-editor.org/rfc/rfc9110.html#section-15.3.2) and [§15.3.3](https://www.rfc-editor.org/rfc/rfc9110.html#section-15.3.3).

### Local HTTP results

The following requests ran in order against a fresh Spring Boot instance on 15 December 2026. These results came from a terminal HTTP client. The existing employee screenshots predate this run.

| Step | Request | Status | Response summary |
| --- | --- | --- | --- |
| 1 | `GET /employees` | 200 | `[]` |
| 2 | `POST /employees` | 201 | `Sara, ID 1, Developer` |
| 3 | `GET /employees/1` | 200 | `Sara, ID 1, Developer` |
| 4 | `PUT /employees/1` | 200 | `Sara K, ID 1, Developer` |
| 5 | `GET /employees/99` | 404 | `Employee 99 not found` |
| 6 | `PUT /employees/99` | 404 | `Employee 99 not found` |
| 7 | `DELETE /employees/1` | 200 | `Employee 1 deleted` |
| 8 | `GET /employees/1` | 404 | `Employee 1 not found` |
| 9 | `DELETE /employees/1` | 404 | `Employee 1 not found` |
| 10 | `POST /employees` | 201 | `Ali, ID 2, role null` |
| 11 | `DELETE /employees` | 200 | `All employees have been deleted successfully.` |
| 12 | `GET /employees` | 200 | `[]` |

## Section B – Stream practice

- **Filter.** `filter()` keeps the employees with the Developer role. The first task prints Sara and Ali.
- **Map.** `map()` extracts each employee's name. `toList()` collects all three names, including Noor.
- **Filter then map.** Filtering by role before extracting the names gives `[Sara, Ali]`.
- **Find by ID.** `findFirst()` returns an `Optional<Employee>`. The program checks `isPresent()` before calling `get()`. It prints Ali for ID `2` and `not found` for ID `99`.

[View the console screenshot](Results/StreamPractice.png)

```text
--- Task 1: developers ---
Sara
Ali
--- Task 2: all names ---
[Sara, Ali, Noor]
--- Task 3: developer names ---
[Sara, Ali]
--- Task 4: find by id ---
id 2 -> Ali
id 99 -> not found
```

## Troubleshooting

The branch was missing the Maven project file and wrapper scripts. Restoring them and the wrapper configuration allowed the project to be built again. A clean copy passed `mvn test` using cached dependencies, with one test and no failures or errors.

The tricky case was distinguishing an empty collection from a missing employee. A collection can be empty and still return 200. Looking up an employee after deletion must return 404, even if the list is now empty.
