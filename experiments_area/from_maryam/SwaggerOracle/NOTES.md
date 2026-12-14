Part 1: Swagger UI and Postman

What is OpenAPI?
(formerly Swagger Specification) is an API description format for REST APIs. An OpenAPI file allows you to describe your entire API, including:
Available endpoints (/users) and operations on each endpoint (GET /users, POST /users)

What Is Swagger?
set of open-source tools built around the OpenAPI Specification that can help you design, build, document, and consume REST APIs.
Source: https://swagger.io/docs/specification/v3_0/about/

How did you import the API into Postman?
I opened the OpenAPI by using /v3/api-docs open it from Google then download the file name it openapi.json , then imported the JSON file into Postman. 
the postman automatically created a collection containing the api endpoints for my task.

What tests did you perform?
I tested the Customer and Feedback endpoints using Postman, including:
POST >>  Create a new customer or feedback.
GET >>  Retrieve all customers or feedback.
GET by id >>  Retrieve a specific customer or feedback.
PATCH >> Update an existing customer or feedback.
DELETE >>  Delete a customer or feedback.
tested successfully 

...................................................................................................................................................................................
Part 2: Oracle and JPA
What is Concurrency?
Concurrency is the ability of a system to do multiple tasks at the same time. It doesn’t necessarily mean these tasks are executed simultaneously (as in parallelism),
but they are in progress at the same time, potentially switching between them.
Source: https://medium.com/@radadiyahardik355/what-is-concurrency-1220fe15f47a

What is a Race Condition?
A race condition occurs when two or more processes or threads access and modify the same data at the same time, and the final result depends on the order in which they run. 
Without proper coordination, this can lead to incorrect or unpredictable results.

For example: If two people update the same bank account simultaneously without checking each other’s changes, the final balance may be wrong.
Source:https://www.geeksforgeeks.org/operating-systems/race-condition-in-operating-systems/

What is synchronized?
controls access to shared resources when multiple threads execute concurrently. It helps prevent race conditions and maintains consistent shared data by coordinating access to critical sections.
Source: https://www.geeksforgeeks.org/java/synchronization-in-java/

What is the difference between JPA and Hibernate?
JPA >> expands to Java Persistence API, a specification that helps manage relational data in Java applications.
Hibernate >> is an ORM framework that concretely implements JPA specifications.
It provides all the functionality defined by JPA and some additional features.

Source: https://medium.com/@saquibdev/what-is-the-difference-between-jpa-and-hibernate-explained-with-examples-e55810469591

What is the difference between DDL and DML?
DDL:
1. It stands for Data Definition Language .
2. It is used to create database schema and can be used to define some constraints as well.
3. It basically defines the column (Attributes) of the table.
4. It doesn't have any further classification.
5. It doesn't have any further classification.

BML:
1. It stands for Data Manipulation Language 
2. It is used to add, retrieve, or update the data.
3. It adds or updates the row of the table. These rows are called tuples.
4. It is further classified into Procedural and Non-Procedural DML.
5. BASIC commands present in DML are UPDATE , INSERT , MERGE etc.
Source: https://www.geeksforgeeks.org/dbms/difference-between-ddl-and-dml-in-dbms/

What happened when you used create?
when use spring.jpa.hibernate.ddl-auto=create
When I used create Hibernate created the tables again every time I started the application.
I added a customer and restarted the application. The customer was deleted because the tables were created again.

and when use spring.jpa.hibernate.ddl-auto=update
Hibernate updated the tables without deleting the existing data after restarting the application, my customer data was still there.
