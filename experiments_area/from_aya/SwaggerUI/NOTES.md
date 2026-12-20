## Springdoc Dependency

- Artifact: springdoc-openapi-starter-webmvc-ui
- Version: 3.2.1

## 1. OpenAPI and Swagger UI

OpenAPI describes the API, such as its paths, methods, and responses.
Swagger UI shows the API in a webpage and allows us to test the endpoints.

## 2. Public Paths

I made these Swagger paths public:

- `/docs` - Opens Swagger UI.
- `/swagger-ui/**` - Loads Swagger UI files.
- `/v3/api-docs/**` - Shows the OpenAPI JSON.

## 3. API Example

GET `/feedbacks`

- Method: GET
- Success status: 200
- It returns all feedbacks.

## 4. Security Rules

Spring Security checks the rules from top to bottom.

I put the Swagger paths with `permitAll()` before `.anyRequest().authenticated()`.

- `permitAll()` means anyone can access the path.
- `authenticated()` means the user must log in.

## 5. Production Security

Making Swagger public in production can show information about the API to everyone. This may help attackers understand the application, so it is better to protect or disable it in production.

## 6. Testing

I tested the API using Swagger UI:

- Admin: 200 OK
- Without login: 401 Unauthorized
- Customer1: 403 Forbidden
- Create customer: 201 Created
- Create feedback: 201 Created

I also tested that `/docs` and `/v3/api-docs` work without login.

## 7. What I Learned

I learned how to use Swagger UI to view and test APIs
how OpenAPI describes the API and how to make the documentation
public while keeping the API protected.

The hardest part was making Basic Authentication work in Swagger UI and showing the `X-Customer-Id` header.

## 8. Blockers

No blockers.