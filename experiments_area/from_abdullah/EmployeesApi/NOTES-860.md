## #860 Part 1: JPA queries and Logback

The Spring Boot API keeps its existing singular route prefix. The new routes are
GET /feedback/type/{type}, GET /feedback/customer?name=... and
GET /customers/search?text=.... Feedback searches require ADMIN or MAINTAINER.
The customer search requires ADMIN. Name equality and substring matching ignore
case. The substring search escapes percent, underscore and its escape character
before adding the wildcard pattern. Names and search text stay out of the logs.

The type search declares this JPQL and binds a FeedbackType value:

```sql
select f from Feedback f where f.type = :type
```

Hibernate emitted this SQL against Oracle:

```sql
select f1_0.feedback_id,f1_0.customer_id,f1_0.feedback_message,f1_0.feedback_type from employees_api_feedback f1_0 where f1_0.feedback_type=?
```

The Oracle-backed Postman collection ran in Newman, covering matches, empty
results, literal wildcards, an invalid enum, a missing credential and a denied
role. The API's OpenAPI export includes the three search endpoints.

Boot automatically loads logback-spring.xml. It shares one layout across the
console and file appenders: time, severity, shortened logger name and message.
The root level is INFO. The file appender checks its size and rotates at 10 MB
using six numbered archives, for up to seven files including the active file.
SQL printed by spring.jpa.show-sql is sent directly to the console. The following
controller messages were captured from the rolling file.

```text
2026-12-07 08:54:12.367 INFO  c.a.employees.FeedbackController - Feedback type search returned 2 results for COMPLAIN
2026-12-07 08:54:12.901 INFO  c.a.employees.CustomerController - Customer name search returned 2 results
2026-12-07 08:54:13.124 WARN  c.a.employees.FeedbackController - Feedback customer-name search returned 0 results
2026-12-07 08:54:13.348 INFO  c.a.employees.CustomerController - Customer name search returned 0 results
```

[Spring Data JPA query methods](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html) ·
[Spring Boot logging](https://docs.spring.io/spring-boot/reference/features/logging.html) ·
[Logback rolling file appenders](https://logback.qos.ch/manual/appenders-rolling.html)
