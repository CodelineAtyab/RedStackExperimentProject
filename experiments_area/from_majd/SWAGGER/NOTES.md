tested the DBVISUALZER COMMANDS SELECT, INSERT, DELETE, UPDATE. 
interfaceVSclass. Knew about the interface(basically, a type of a contract between it and the class implementing it). Any class that implements this interface MUST implement the methods inside this interface. 

KNEW ABOUT DDL(data definition language(commands like create, drop, alter)), and DML(Data manipulation language(select, insert, update, delete))


### 3. JPA and JPQL
- `@Query` allows us to define custom repository queries.
- JPQL works with Java entity classes and their field names instead of directly using database table and column names.
- Practised custom queries using `@Query` and `@Param`.
- Tested queries for searching customers and retrieving feedback by type and customer name.

### 4. Additional Practice
- Created and tested JPA relationships between Customer and Feedback.
- Used SLF4J logging in controllers instead of `System.out.println()`.
- Configured Logback for console and rolling file logging.
- Tested the Spring Boot application with Oracle using Maven tests.
- Verified database records and relationships using DbVisualizer.
