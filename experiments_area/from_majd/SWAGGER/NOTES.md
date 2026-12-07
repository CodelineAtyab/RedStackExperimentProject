# NOTES.md

## Swagger / OpenAPI Documentation

### 1. Dependency

I added the Springdoc OpenAPI dependency to `pom.xml`.

- Group ID: `org.springdoc`
- Artifact ID: `springdoc-openapi-starter-webmvc-ui`
- Version: `3.2.1`

This dependency generates OpenAPI documentation and provides the Swagger UI.

### 2. Initial Security Test

Before changing the security configuration, I opened:

`http://localhost:8080/swagger-ui/index.html`

The browser requested a username and password.

This happened because my Spring Security configuration had:

```java
.anyRequest().authenticated()
```

This rule requires authentication for requests that are not matched by an earlier security rule.

### 3. Public Swagger Paths

I added these paths to the security configuration with `permitAll()`:

- `/docs`
- `/swagger-ui/**`
- `/swagger-ui.html`
- `/v3/api-docs/**`

These paths allow users to access the Swagger UI and OpenAPI JSON documentation without logging in.

I also added this property to `application.properties`:

```properties
springdoc.swagger-ui.path=/docs
```

The Swagger UI is now available at:

`http://localhost:8080/docs`

The OpenAPI JSON is available at:

`http://localhost:8080/v3/api-docs`

### 4. OpenAPI and Swagger UI

**OpenAPI** is a standard format that describes an API, including its endpoints, parameters, request bodies, and responses.

**Swagger UI** is a web interface that displays the OpenAPI documentation. It also allows developers to try API requests directly from the browser.

### 5. HTTP Basic Authentication in Swagger

I created an `OpenApiConfig` class using:

- `@SecurityScheme`
- `@SecurityRequirement`

I declared an HTTP Basic security scheme named `basicAuth`.

This made the Authorize button appear in Swagger UI.

I tested authorization using:

- Username: `admin`
- Password: `admin123`

### 6. Authentication Tests

I tested the following cases:

| Test | Result |
|---|---|
| ADMIN accesses `GET /customers` | 200 OK |
| Request without credentials | 401 Unauthorized |
| CUSTOMER accesses `GET /customers` | 403 Forbidden |

All three tests worked as expected.

### 7. Example from the Downloaded OpenAPI JSON

One example from my generated JSON:

- Path: `/customers`
- Method: `GET`
- Documented response: `200 OK`

The downloaded `openapi.json` also contains the `basicAuth` security scheme.

### 8. Security Rule Order

The Swagger paths must be matched before `.anyRequest().authenticated()`.

`permitAll()` allows access without authentication.

`.anyRequest().authenticated()` requires authentication for all remaining requests.

The existing role-based security rules for customers and feedbacks remain in place.

### 9. Security Consideration

Making Swagger documentation public can expose API endpoint information to anyone.

In a production application, public API documentation should be considered carefully. Sensitive APIs may require the documentation to be protected or disabled.

### 10. Blockers and Challenges

**Blockers:** None.

**Harder than expected:** Making the Swagger Authorize button appear. I had to declare the HTTP Basic security scheme using `@SecurityScheme` and `@SecurityRequirement`.

### 11. Generated File

The generated OpenAPI JSON was downloaded and saved in the project folder as:

`openapi.json`
