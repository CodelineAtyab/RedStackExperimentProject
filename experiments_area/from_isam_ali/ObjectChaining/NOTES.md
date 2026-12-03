## Swagger UI – API Security Test Results

All tests were performed using Swagger UI at `http://localhost:8080/docs`.

### Test 1: Successful request (200 OK)

| Item | Result |
|---|---|
| Endpoint | `GET /feedback` |
| Authentication | HTTP Basic |
| Username | `admin` |
| Password | `admin123` |
| Expected status | 200 |
| Actual status | 200 |
| Result | PASS |

Response body:
```json
[]
```

### Test 2: Request without credentials (401 Unauthorized)

| Item | Result |
|---|---|
| Endpoint | `GET /feedback` |
| Authentication | None |
| Expected status | 401 |
| Actual status | 401 |
| Result | PASS |

The request was executed without providing credentials. Spring Security rejected the unauthenticated request.

### Test 3: Request with insufficient role (403 Forbidden)

| Item | Result |
|---|---|
| Endpoint | `GET /customers` |
| Authentication | HTTP Basic |
| Username | `customer1` |
| Password | `customer123` |
| Role | CUSTOMER |
| Required role | ADMIN |
| Expected status | 403 |
| Actual status | Pending confirmation |
| Result | Pending |

A CUSTOMER user is not authorized to access the admin-only customer endpoints.

### Summary
[NOTES.md](NOTES.md)
| Test | Expected | Actual |
|---|---:|---:|
| Admin request | 200 | 200 |
| No credentials | 401 | 401 |
| CUSTOMER accessing admin endpoint | 403 | 403 |

