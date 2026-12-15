# NOTES – Swagger, JPA and Oracle

## Overview
This project uses Spring Boot, Swagger UI, Spring Data JPA, Hibernate, Oracle Database, and Docker.

## Technologies
- **Swagger UI:** Displays and allows testing of API endpoints.
- **Spring Data JPA:** Provides repository methods to work with database data.
- **Hibernate:** Converts JPA operations into SQL queries.
- **Oracle Database:** Stores customer and feedback data.
- **Docker:** Runs Oracle Database inside a container.

## Database Configuration
- Database: Oracle Free
- Container: `desk-oracle`
- JDBC URL: `jdbc:oracle:thin:@localhost:1521/FREEPDB1`
- Username: `desk`

## Docker Commands

Start Oracle:
```bash
docker compose up -d
```

View running containers:
```bash
docker ps
```

Stop containers:
```bash
docker compose down
```

## JPA Implementation
- Created `Customer` and `Feedback` entities.
- Used `@Entity` to map Java classes to database tables.
- Used `@Id` and `@GeneratedValue` to generate UUID identifiers.
- Created repositories using `JpaRepository`.
- Used services to handle database operations.
- Configured Hibernate using `spring.jpa.hibernate.ddl-auto=update`.

## API Endpoints

### Customers
- `POST /customers` – Create a customer.
- `GET /customers` – Retrieve all customers.
- `PUT /customers/{id}` – Update a customer.
- `DELETE /customers/{id}` – Delete a customer.

### Feedbacks
- `POST /feedbacks` – Create feedback.
- `GET /feedbacks` – Retrieve all feedback.
- `GET /feedbacks/{id}` – Retrieve feedback by ID.
- `DELETE /feedbacks/{id}` – Delete feedback.

The feedback creation endpoint receives the customer ID through the `X-Customer-Id` header.

## Testing
Tested the API using Postman and verified that customer and feedback data remained available after restarting the Spring Boot application.

Swagger UI is available at:

`http://localhost:8080/docs`
