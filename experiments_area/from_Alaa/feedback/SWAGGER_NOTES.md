# Swagger UI and OpenAPI (#800)

## What is an API?

API stands for Application Programming Interface. It allows different applications to communicate and exchange data.

## What is OpenAPI?

OpenAPI is a standard used to describe and document REST APIs.

## What is the OpenAPI Specification?

It is a machine-readable description of an API in JSON or YAML format. It contains the endpoints, HTTP methods, request parameters, response codes and authentication requirements.

## What is Swagger UI?

Swagger UI is a web interface that displays the OpenAPI specification and allows developers to view and test API endpoints directly from the browser without using Postman.

## Implementation Steps

1. Added the `springdoc-openapi-starter-webmvc-ui` dependency to `pom.xml`.
2. Rebuilt and ran the Spring Boot application.
3. Configured the Swagger UI address as `/docs` in `application.properties`.
4. Updated `SecurityConfig.java` to allow public access to Swagger and OpenAPI documentation.
5. Used `@SecurityScheme` and `@OpenAPIDefinition` in `SecurityConfig.java` to enable Basic Authentication in Swagger.
6. Tested the API endpoints using Swagger UI.

## Public Paths

| Path | Purpose |
|---|---|
| `/docs` | Swagger UI entry point |
| `/swagger-ui/**` | Swagger UI resources |
| `/v3/api-docs` | OpenAPI JSON specification |
| `/v3/api-docs/**` | Additional documentation resources |

## Security

- `permitAll()` allows access without authentication.
- `authenticated()` requires valid authentication.
- Security rules are checked in order, so public paths must be declared before `anyRequest().authenticated()`.

Swagger is public for this training exercise only. In production, public documentation may expose sensitive information about the API structure.

The existing role-based access rules remain unchanged.

## Testing

The API was tested using Swagger UI before and after authorization.

Testing screenshots are available in the `Results/` folder:

- `Swagger_POST_feedback.png`
- `Swagger_Test_Not_Authorized.png`
- `Swagger_Test_Success.png`

## Blockers

### 400 Bad Request

While testing POST `/feedbacks`, I received the following message:

`X-Customer-Id header is required`

The issue was caused by the missing customer ID header. I corrected the request by providing an existing customer ID.

## What I Learned

- The difference between OpenAPI and Swagger UI.
- How to configure Swagger with Spring Security.
- How to test protected endpoints directly from Swagger UI.
- How to make documentation public while keeping API endpoints protected.
