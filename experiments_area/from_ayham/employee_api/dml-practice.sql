-- DML practice for the JPA entities in this project.

-- CREATE: add two customers with distinct IDs.
INSERT INTO API_CUSTOMERS (ID, CUSTOMER_NAME, PROFILE_USERNAME)
VALUES ('cust-101', 'Salma', 'dml-salma');

INSERT INTO API_CUSTOMERS (ID, CUSTOMER_NAME, PROFILE_USERNAME)
VALUES ('cust-102', 'Omar', 'dml-omar');

-- CREATE: add three feedback rows linked to the customers above.
INSERT INTO FEEDBACK_RECORDS (ID, FEEDBACK_MESSAGE, FEEDBACK_TYPE, CUSTOMER_ID)
VALUES ('feedback-201', 'The service was excellent', 'PRAISE', 'cust-101');

INSERT INTO FEEDBACK_RECORDS (ID, FEEDBACK_MESSAGE, FEEDBACK_TYPE, CUSTOMER_ID)
VALUES ('feedback-202', 'The wait was too long', 'COMPLAIN', 'cust-102');

INSERT INTO FEEDBACK_RECORDS (ID, FEEDBACK_MESSAGE, FEEDBACK_TYPE, CUSTOMER_ID)
VALUES ('feedback-203', 'Please add more vegetarian options', 'SUGGESTION', 'cust-101');

-- READ: list all customers.
SELECT ID, CUSTOMER_NAME
FROM API_CUSTOMERS;

-- READ: list feedback of one type.
SELECT ID, FEEDBACK_MESSAGE, FEEDBACK_TYPE, CUSTOMER_ID
FROM FEEDBACK_RECORDS
WHERE FEEDBACK_TYPE = 'SUGGESTION';

-- READ: show each feedback with the customer's name.
SELECT f.ID, f.FEEDBACK_MESSAGE, f.FEEDBACK_TYPE, c.CUSTOMER_NAME
FROM FEEDBACK_RECORDS f
JOIN API_CUSTOMERS c ON f.CUSTOMER_ID = c.ID;

-- READ: count feedback rows for each type.
SELECT FEEDBACK_TYPE, COUNT(*) AS FEEDBACK_COUNT
FROM FEEDBACK_RECORDS
GROUP BY FEEDBACK_TYPE;

-- UPDATE: change one feedback comment.
UPDATE FEEDBACK_RECORDS
SET FEEDBACK_MESSAGE = 'The wait was longer than expected'
WHERE ID = 'feedback-202';

-- UPDATE: change one customer's name.
UPDATE API_CUSTOMERS
SET CUSTOMER_NAME = 'Omar A.'
WHERE ID = 'cust-102';

-- DELETE: remove one feedback row by its ID.
DELETE FROM FEEDBACK_RECORDS
WHERE ID = 'feedback-203';

-- Save the DML changes in this transaction.
COMMIT;
