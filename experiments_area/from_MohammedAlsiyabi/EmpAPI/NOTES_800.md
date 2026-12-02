# NOTES - #800 Swagger UI at /docs

Project: EmpAPI (Spring Boot 3.3.5, Maven, Spring Security with HTTP Basic)
Author: Mohammed Alsiyabi
Builds on: #761 and #799 (Basic Auth and RBAC)

## 1. Dependency

I added this to `pom.xml`:

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.6.0</version>
</dependency>
```

- `webmvc-ui` is the artifact for Spring Boot with Spring MVC (the `webflux` ones are for reactive apps).
- Version **2.6.0**: the springdoc 2.x line is for Spring Boot 3, and 2.6.0 was built on Spring Boot 3.3.0, the closest to my 3.3.5. The 3.x versions are for Spring Boot 4, so I did not use them.
- Source: https://springdoc.org/ and https://github.com/springdoc/springdoc-openapi/blob/main/CHANGELOG.md

## 2. The default Swagger address with security on

With only the dependency added, Swagger UI is at `/swagger-ui/index.html` and the JSON is at `/v3/api-docs`. Because my security rule was `anyRequest().authenticated()`, these paths were protected like every other path, so the browser asked for a login (the Basic auth pop-up) and `curl` without credentials got **401**. Swagger is just more endpoints inside my app, so security covers them too.

## 3. Making Swagger public

In `SecurityConfig` I added this rule **before** `anyRequest().authenticated()`:

```java
.requestMatchers("/docs", "/docs/**", "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
.anyRequest().authenticated()
```

Public paths:

| Path | What it is |
|---|---|
| `/docs` | the Swagger UI address I chose (it redirects to the UI page) |
| `/docs/**` | anything under `/docs` |
| `/swagger-ui.html` | the old default entry address |
| `/swagger-ui/**` | the UI page and its files (CSS, JavaScript, config) |
| `/v3/api-docs/**` | the OpenAPI JSON document and its config |

Everything else stays protected: `curl -i localhost:8080/customers` returns **401** without credentials.

I did not use `@Operation` or other annotations on the methods.

## 4. Changing the URL to /docs

I added this line to `application.properties`:

```
springdoc.swagger-ui.path=/docs
```

`/docs` now opens Swagger UI without a login, and the security rule includes `/docs` and `/docs/**`, so it matches the new path.

## 5. The Authorize button

Swagger UI only shows **Authorize** if the API declares a security scheme. I added `config/OpenApiConfig.java` with an `OpenAPI` bean that declares an HTTP `basic` scheme named `basicAuth` and applies it to the whole API. The downloaded `openapi.json` contains it:

```
"security": [ { "basicAuth": [] } ]
```

Tests from Swagger UI (Authorize with Basic auth):

| Request | Authorize as | Status |
|---|---|---|
| GET /customers | admin / admin123 | **200** |
| GET /customers | not authorized (logged out) | **401** |
| GET /customers | customer1 / customer123 | **403** |

## 6. openapi.json

I downloaded the real document from my running app (no login needed, because `/v3/api-docs` is public):

```
curl -o openapi.json localhost:8080/v3/api-docs
```

The file is `openapi.json` in the project folder (4524 bytes). It starts with `"openapi": "3.0.1"`, the API title `EmpAPI` and version `1.0`.

### One path from openapi.json: `POST /feedback`

- Path: `/feedback`, method: `post`, operationId: `addFeedback`.
- Parameter: header `X-Customer-Id` (string, `required: false`, because my code uses `required = false` and checks the header itself).
- Request body: JSON using the schema `FeedbackRequest` (`required: true`).
- Responses: only **`200` OK** with the schema `FeedbackResponse`.

My code really returns **201** for success and **400** for errors, but the spec shows only 200. Springdoc reads the code and my methods return `ResponseEntity`, so it cannot know the status code that will be chosen when the code runs. To document 201, 400 and 404 I would have to add `@ApiResponse` annotations, which this task does not require.

## 7. Reading

**OpenAPI vs Swagger UI.** OpenAPI is the standard, machine-readable description of an API (paths, methods, inputs, outputs) written as JSON or YAML. `openapi.json` is that description. Swagger UI is a web page that reads the OpenAPI document and draws it as a page, with a "Try it out" button to send requests. The OpenAPI file is the data, Swagger UI is one tool that shows it. Postman can import the same file. Sources: https://swagger.io/specification/ and https://swagger.io/tools/swagger-ui/

**Why the order of rules matters.** Spring Security checks the rules from top to bottom and uses the first one that matches. If `anyRequest().authenticated()` is first, it matches every request and the `permitAll()` rules below it are never reached, so Swagger would still ask for a login. The specific `permitAll()` rule must come before the general one. Source: https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html

**Why a public docs page is a risk in production.** The docs show every endpoint, every field and how the security works, so an attacker gets a ready-made map of the API, and "Try it out" makes it easy to send requests. On a real server the docs should be turned off or protected. I made it public here only for this practice task.

**permitAll vs authenticated.** `permitAll()` lets any request through, with or without a login. `authenticated()` lets a request through only if the caller has logged in successfully, and otherwise returns 401. `hasRole(...)` goes one step further and also checks the role, and returns 403 if the role is wrong.

## 8. Blockers

1. Compile error because I misspelled the file name `OpenApiConfig.java` as `OpanApiConfig.java`:
```
OpanApiConfig.java:[12,8] class OpenApiConfig is public, should be declared in a file named OpenApiConfig.java
```
Fix: I renamed the file so the file name matches the class name, then ran `mvn clean` and `mvn spring-boot:run`.

2. My first `curl` right after starting failed with `curl: (7) Failed to connect to localhost port 8080`. The app had not finished starting. After `Started EmpApiApplication` it worked.

One thing that was harder than expected: understanding why the spec shows only `200` for my POST, when the code returns 201.