-- Part 3: DML (CRUD) queries for CUSTOMER and FEEDBACK in Oracle (DB Visualizer)
-- Note: Column names match Customer.java (ID, NAME) and Feedback.java (ID, FEEDBACK_MESSAGE, FEEDBACK_TYPE, CUSTOMER_ID).

-- 1. CREATE (INSERT 2 customers and 3 feedbacks linked to them)
INSERT INTO CUSTOMER (ID, NAME) VALUES ('cust-101', 'Salma Al-Harthy');
INSERT INTO CUSTOMER (ID, NAME) VALUES ('cust-102', 'Khalid Al-Balushi');

INSERT INTO FEEDBACK (ID, FEEDBACK_MESSAGE, FEEDBACK_TYPE, CUSTOMER_ID)
VALUES ('fb-101', 'Add dark mode to the portal', 'SUGGESTION', 'cust-101');

INSERT INTO FEEDBACK (ID, FEEDBACK_MESSAGE, FEEDBACK_TYPE, CUSTOMER_ID)
VALUES ('fb-102', 'Response time was very slow', 'COMPLAIN', 'cust-101');

INSERT INTO FEEDBACK (ID, FEEDBACK_MESSAGE, FEEDBACK_TYPE, CUSTOMER_ID)
VALUES ('fb-103', 'Support team was very helpful', 'PRAISE', 'cust-102');

-- 2. READ (4 SELECT queries)
-- 2a. All customers
SELECT ID, NAME
FROM CUSTOMER;

-- 2b. All feedback of type 'SUGGESTION'
SELECT ID, FEEDBACK_MESSAGE, FEEDBACK_TYPE, CUSTOMER_ID
FROM FEEDBACK
WHERE FEEDBACK_TYPE = 'SUGGESTION';

-- 2c. All feedback with the customer's name next to it (JOIN on CUSTOMER_ID)
SELECT f.ID, f.FEEDBACK_TYPE, f.FEEDBACK_MESSAGE, c.NAME AS CUSTOMER_NAME
FROM FEEDBACK f
JOIN CUSTOMER c ON f.CUSTOMER_ID = c.ID;

-- 2d. How many feedbacks each type has (COUNT + GROUP BY)
SELECT FEEDBACK_TYPE, COUNT(*) AS TOTAL_FEEDBACKS
FROM FEEDBACK
GROUP BY FEEDBACK_TYPE;

-- 3. UPDATE (every UPDATE has a WHERE)
UPDATE FEEDBACK
SET FEEDBACK_MESSAGE = 'Add dark mode and keyboard shortcuts to the portal'
WHERE ID = 'fb-101';

UPDATE CUSTOMER
SET NAME = 'Salma Al-Harthy (VIP)'
WHERE ID = 'cust-101';

-- 4. DELETE (every DELETE has a WHERE)
DELETE FROM FEEDBACK
WHERE ID = 'fb-102';

-- 5. Save the transaction in Oracle
COMMIT;
