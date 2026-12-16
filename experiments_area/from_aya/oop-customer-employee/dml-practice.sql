-- CREATE: Insert two customers
INSERT INTO CUSTOMER (ID, NAME, USERNAME)
VALUES ('cust-101', 'Salma', 'salma101');

INSERT INTO CUSTOMER (ID, NAME, USERNAME)
VALUES ('cust-102', 'Khalid', 'khalid102');

-- CREATE: Insert three feedbacks
INSERT INTO FEEDBACK (ID, MESSAGE, CUSTOMER_ID, FEEDBACK_TYPE)
VALUES ('feed-101', 'Good service', 'cust-101', 'PRAISE');

INSERT INTO FEEDBACK (ID, MESSAGE, CUSTOMER_ID, FEEDBACK_TYPE)
VALUES ('feed-102', 'Improve the website', 'cust-101', 'SUGGESTION');

INSERT INTO FEEDBACK (ID, MESSAGE, CUSTOMER_ID, FEEDBACK_TYPE)
VALUES ('feed-103', 'Slow service', 'cust-102', 'COMPLAIN');

-- READ: Get all customers

SELECT * FROM CUSTOMER;
-- READ: Get all feedback of type SUGGESTION

SELECT * FROM FEEDBACK
WHERE FEEDBACK_TYPE = 'SUGGESTION';

-- JOIN: Get feedback with customer names
SELECT f.ID, f.MESSAGE, f.FEEDBACK_TYPE, c.NAME
FROM FEEDBACK f
JOIN CUSTOMER c ON f.CUSTOMER_ID = c.ID;

-- COUNT and GROUP BY: Count feedback by type
SELECT FEEDBACK_TYPE, COUNT(*)
FROM FEEDBACK
GROUP BY FEEDBACK_TYPE;
-- UPDATE: Change the feedback message
UPDATE FEEDBACK
SET MESSAGE = 'Excellent service'
WHERE ID = 'feed-101';

-- UPDATE: Change the customer name
UPDATE CUSTOMER
SET NAME = 'Khalid Ahmed'
WHERE ID = 'cust-102';

-- DELETE: Delete one feedback by ID
DELETE FROM FEEDBACK
WHERE ID = 'feed-101';
-- COMMIT: Save the changes
COMMIT;
-- Check the final results
SELECT * FROM CUSTOMER;
SELECT * FROM FEEDBACK;