# Swagger API Docs – Task #800

## Default Swagger UI

Before making Swagger public, Spring Security required authentication to access the default Swagger URL.

I changed the Swagger URL to `/docs` using application.properties.

## Public Paths

- `/docs`
- `/swagger-ui/**`
- `/v3/api-docs`
- `/v3/api-docs/**`

These paths use permitAll(), while the other endpoints remain protected.

## OpenAPI vs Swagger UI

OpenAPI is a machine-readable description of the API in JSON or YAML. Swagger UI displays this information in a web page and allows users to try API requests.

## Spring Security

- permitAll(): Allows access without authentication.
- authenticated(): Requires valid authentication.

The order of security rules matters because Spring checks them from top to bottom.

Public API documentation can be a security risk in production because it exposes information about API endpoints and their inputs.

## Swagger Testing

Expected results:

- GET /customers without credentials: 401 Unauthorized.
- GET /customers as admin: 200 OK.
- GET /customers as customer1: 403 Forbidden.

## OpenAPI File

I downloaded openapi.json from /v3/api-docs.

- Path: /feedbacks
- Method: GET
- Operation: getAllFeedbacks
- Response: 200 OK

This endpoint returns a list of feedback.

## Blockers
no blockers