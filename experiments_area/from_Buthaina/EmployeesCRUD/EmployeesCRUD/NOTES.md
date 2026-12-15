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