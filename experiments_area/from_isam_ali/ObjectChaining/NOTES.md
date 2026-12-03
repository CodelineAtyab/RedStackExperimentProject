# Part 1 – Swagger UI API Testing

## Testing Environment
- **Application:** Feedback Portal API
- **Testing tool:** Swagger UI
- **Interface:** `http://localhost:8080/swagger-ui/index.html`

## Test Results

| # | Test Case | HTTP Method | Expected Status | Actual Status | Result |
|---|---|---|---|---|---|
| 1 | Get all customers | GET | 200 | 200 | PASS |
| 2 | Get customer by ID (C001) | GET | 200 | 200 | PASS |
| 3 | Create a customer | POST | 201 | 201 | PASS |
| 4 | Update customer name | PUT | 200 | 200 | PASS |
| 5 | Delete customer | DELETE | 202 | 202 | PASS |
| 6 | Get all feedback | GET | 200 | 200 | PASS |
| 7 | Submit feedback | POST | 201 | 201 | PASS |

## Testing Summary

- Total test cases: 7
- Passed: 7
- Failed: 0

All seven API operations were tested successfully using Swagger UI.

## Blocker

Postman OpenAPI import was not completed. Swagger UI was used as the primary API testing tool instead.

## Conclusion

The existing Feedback Portal API endpoints are responding successfully. Part 1 API testing is complete using Swagger UI.

**Note:** Trainer approval is still needed if Postman import is a mandatory submission requirement.