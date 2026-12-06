# Employees CRUD REST API

## HTTP Methods

- **GET:** Retrieves data from the server.
- **POST:** Creates a new employee.
- **PUT:** Updates an existing employee.
- **DELETE:** Removes an employee.
- **QUERY:** A proposed HTTP method used to retrieve data using a request body without changing the data.

## Missing Employee ID

If the employee ID does not exist, the API returns 404 Not Found.

## Postman Testing

| Method | Endpoint | Result |
|---|---|---|
| POST | /employees | 200 OK – Employee created |
| GET | /employees | 200 OK – All employees returned |
| GET | /employees/2 | 200 OK – Employee returned |
| PUT | /employees/2 | 200 OK – Employee updated |
| DELETE | /employees/1 | 200 OK – Employee deleted |
| DELETE | /employees | 400 Bad Request – Confirmation required |
| DELETE | /employees?confirm=true | 200 OK – All employees deleted |
| GET | /employees | 200 OK – Empty list [] |
| GET | /employees/99 | 404 Not Found |
| PUT | /employees/99 | 404 Not Found |
| DELETE | /employees/99 | 404 Not Found |

## Blockers

I received a 405 Method Not Allowed error because the DELETE mapping was incorrect. I corrected the mapping and restarted the server.

## Challenges

The most difficult part was understanding the difference between @PathVariable and @RequestParam.

## Conclusion

I learned how to create and test REST API endpoints using Spring Boot and Postman. All six endpoints were tested successfully.