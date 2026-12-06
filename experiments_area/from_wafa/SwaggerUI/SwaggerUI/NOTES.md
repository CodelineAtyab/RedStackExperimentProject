
I added the Springdoc OpenAPI dependency to the Spring Boot project to generate API documentation and provide Swagger UI.

- Spring Boot version: 4.0.0
- Springdoc version: 3.0.0
- OpenAPI version: 3.1.0

I created OpenApiConfig.java to configure HTTP Basic authentication in Swagger UI.

I changed the Swagger UI URL to /docs using application.properties.


#OpenAPI JSON Observation

I downloaded the generated OpenAPI JSON and saved it as openapi.json in the project folder.

The file contains five paths and thirteen API operations.
/customers - GET, POST, DELETE 
/customers/{id} - GET, PUT, DELETE 
/customers/profile - GET 
/feedbacks - GET, POST, DELETE 
/feedbacks/{id} - GET, PATCH, DELETE 

JSON contains request and response schemas, path parameters, feedback enum values and the Basic Auth security scheme.

I configured paths with permitAll():
/docs
/swagger-ui.html
/v3/api-docs

#Blockers
no blockers
