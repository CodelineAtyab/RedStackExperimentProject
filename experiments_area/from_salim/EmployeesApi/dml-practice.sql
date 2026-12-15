-- Create two customers
INSERT INTO CUSTOMER (ID, NAME)
VALUES ('cust-860-101', 'Salma SQL Demo');

INSERT INTO CUSTOMER (ID, NAME)
VALUES ('cust-860-102', 'Khalid SQL Demo');


-- Create three feedback rows linked to those customers
INSERT INTO FEEDBACK (ID, MESSAGE, TYPE, CUSTOMER_ID)
VALUES ('feedback-860-101', 'Suggestion added with SQL', 'SUGGESTION', 'cust-860-101');

INSERT INTO FEEDBACK (ID, MESSAGE, TYPE, CUSTOMER_ID)
VALUES ('feedback-860-102', 'Complaint added with SQL', 'COMPLAIN', 'cust-860-101');

INSERT INTO FEEDBACK (ID, MESSAGE, TYPE, CUSTOMER_ID)
VALUES ('feedback-860-103', 'Praise added with SQL', 'PRAISE', 'cust-860-102');


-- Read all customers
SELECT * FROM CUSTOMER;


-- Read all suggestion feedback
SELECT *
FROM FEEDBACK
WHERE TYPE = 'SUGGESTION';


-- Read feedback with the related customer's name
SELECT f.ID, f.MESSAGE, f.TYPE, c.NAME
FROM FEEDBACK f
JOIN CUSTOMER c ON f.CUSTOMER_ID = c.ID;


-- Count feedback rows by type
SELECT TYPE, COUNT(*) AS FEEDBACK_COUNT
FROM FEEDBACK
GROUP BY TYPE;


-- Update one feedback row
UPDATE FEEDBACK
SET MESSAGE = 'Updated suggestion message'
WHERE ID = 'feedback-860-101';


-- Update one customer row
UPDATE CUSTOMER
SET NAME = 'Salma SQL Demo Updated'
WHERE ID = 'cust-860-101';


-- Delete one feedback row
DELETE FROM FEEDBACK
WHERE ID = 'feedback-860-103';


-- Save the changes
COMMIT;