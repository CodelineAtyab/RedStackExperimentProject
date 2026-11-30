1. What is DTO?
Data Transfer Object (DTO) is a simple Java object used to transfer data between different
layers of an application. DTO helps reduce the number of method calls and allows data to move 
efficiently between the Controller, Service, and View layer.

2. Why separate Request and Response?

We separate Request DTO and Response DTO to control what the client can send to the server and what the server can return to the client.
Request DTO >>> used to receive data from the client.
Response DTO >>> used to send data from the server to the client

3.One thing the client can no longer send or see.

The client can no longer send the Customer id when creating a customer because the server generates it automatically.


Source:https://www.geeksforgeeks.org/java/data-transfer-object-dto-in-spring-mvc-with-example/



Blockers:
I forgot to add some imports and got errors. I fixed them.

What was harder than expected?
Understanding how to convert Request DTO into Model and Model into Response DTO.


Tests:
POST /customers >> Created a new customer successfully (201).
GET /customers >> Retrieved all customers successfully (200).
GET /customers/1 >> Retrieved a customer by ID successfully (200).
GET /customers/99 >> Returned not found (404).
POST /feedback >> Created new feedback successfully (201).
GET /feedback >> Retrieved all feedback successfully (200).
GET /feedback/1 >> Retrieved feedback by ID successfully (200).
POST /feedback >> Returned not found (404) when the customer does not exist.