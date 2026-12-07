## Part 2 – JPA Entity and Repository Setup

### Customer Entity
- Added `@Entity`.
- Added UUID-generated String primary key using `@GeneratedValue(strategy = GenerationType.UUID)`.
- Mapped to the `customers` table.

### Feedback Entity
- Added `@Entity`.
- Added UUID-generated String primary key.
- Added `@ManyToOne` relationship with Customer.
- Added `@JoinColumn(name = "customer_id")`.
- Added `@Enumerated(EnumType.STRING)` for `FeedbackType`.
- Renamed message column to `feedback_message`.

### Repositories
- Created `CustomerRepository` extending `JpaRepository<Customer, String>`.
- Created `FeedbackRepository` extending `JpaRepository<Feedback, String>`.

### Enum Values Preserved
- `PRAISE`
- `COMPLAIN`
- `SUGGESTION`

### Database Configuration and Testing
- Configured Oracle Free Database using Docker.
- Added Spring Data JPA and Oracle JDBC dependencies.
- Configured datasource connection in `application.properties`.
- Enabled Hibernate SQL logging using `spring.jpa.show-sql=true`.
- Tested `ddl-auto=create`: existing data disappeared after restarting the application.
- Changed `ddl-auto` to `update`.
- Tested persistence: customer Salma remained in the database after restarting the application.

### API Testing
- Tested customer and feedback endpoints using Swagger UI.
- Tested every endpoint using Postman.
- Verified customer creation, retrieval, updating and deletion.
- Verified feedback creation and retrieval.
- Confirmed successful HTTP responses.

**Current Hibernate configuration:**
`spring.jpa.hibernate.ddl-auto=update`