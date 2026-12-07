OpenAPI and Swagger UI

OpenAPI:
describes the API endpoints, HTTP methods, parameters, and responses in a standard JSON format.
OpenAPI is built on the foundation of Swagger, incorporating Swagger Specification as its starting point.

Swagger UI provides:
a web page to view and test the API endpoints interactively.
open-source framework for designing, building, and documenting RESTful APIs.
It provided a way to describe APIs using a language-agnostic specification format.
Swagger focused primarily on API documentation, offering a user-friendly interface for developers to explore
and interact with APIs.
Source: https://medium.com/cloud-native-daily/swagger-vs-openapi-understanding-the-difference-e4b735bc0076
......................................................................................................................
API Testing:

Tested the following endpoints:
/test/secure >> GET >> Requires authentication
/test/admin >> GET >> Requires ADMIN role


Authentication Test Results:
Request without credentials >> None >> 401
Authenticated request >> admin >> 200
CUSTOMER accessing ADMIN endpoint >> customer1 >> 403
All three tests passed.

OpenAPI JSON:
Downloaded the actual OpenAPI JSON file from:http://localhost:8081/v3/api-docs
Saved the file as openapi.json in the project folder.

The JSON contains:
OpenAPI version: 3.1.0
Paths: /test/secure and /test/admin
HTTP method: GET
Response code: 200
Basic Authentication security scheme: basicAuth

Challenges

Port 8080 was already in use, so the application was configured to use port 8081.
The main challenge was configuring Basic Authentication in OpenAPI so the Authorize button appeared in Swagger UI.