In JPQL
Used @Query to find feedback by type.
Used @Query to find feedback by customer name.
Used LIKE to search customers by part of their name.

In Logging
Added SLF4J logging using LoggerFactory.
Used logger.info() and logger.warn().
Created logback-spring.xml for console and file logging.
Log files are saved in logs/desk-api.log.
Log files rotate at 10MB, keeping up to 7 files.

 SQL Logging
Enabled spring.jpa.show-sql=true.
Enabled Hibernate SQL DEBUG logging to display generated SQL queries.



Completed the DML task using DbVisualizer and Oracle:(Screenshot)

Inserted customers and feedback records.
Tested SELECT, JOIN, and GROUP BY queries.
Updated customer and feedback records.
Deleted one feedback record.
Committed the changes.
Verified the inserted and updated data through the Spring Boot API.


What is the difference between DDL and DML?
DDL:  used to define or change database structures, such as creating a table.
1. It stands for Data Definition Language .
2. It is used to create database schema and can be used to define some constraints as well.
3. It basically defines the column (Attributes) of the table.
4. It doesn't have any further classification.
5. It doesn't have any further classification.

DML:used to manage data inside tables, such as INSERT, UPDATE, DELETE, and SELECT.s
1. It stands for Data Manipulation Language
2. It is used to add, retrieve, or update the data.
3. It adds or updates the row of the table. These rows are called tuples.
4. It is further classified into Procedural and Non-Procedural DML.
5. BASIC commands present in DML are UPDATE , INSERT , MERGE etc.
Source: https://www.geeksforgeeks.org/dbms/difference-between-ddl-and-dml-in-dbms/