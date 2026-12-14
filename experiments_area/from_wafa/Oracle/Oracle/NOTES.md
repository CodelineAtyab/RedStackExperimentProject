
- Synchronized:Allows only one thread at a time to access a protected section of code using the same lock.
- JPA: Provides rules for mapping Java objects to database tables.
- Hibernate:Implements JPA and performs database operations.
- DDL: Changes database structure, such as CREATE, ALTER and DROP.
- DML:Manages database data, such as INSERT, UPDATE and DELETE.

#Implementation
- Connected Spring Boot to Oracle using Docker.
- Converted Customer and Feedback into entities with generated UUIDs.
- Linked Feedback to Customer using @ManyToOne.
- Replaced ArrayList storage with JPA repositories.

#Testing

- create:Added a customer and restarted the application. The customer disappeared because Hibernate recreated the tables.
- update:Added customer and feedback records and restarted the application. Both records remained with the same UUIDs.
- Tested endpoints using Postman, Swagger UI and the browser.


The final ddl-auto setting is  = update.