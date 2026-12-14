-- DML Practice
-- Tables: CUSTOMER and FEEDBACK

-- 1. Insert customers
INSERT INTO CUSTOMER (ID, NAME)
VALUES ('cust-101', 'Salma');

INSERT INTO CUSTOMER (ID, NAME)
VALUES ('cust-102', 'Khalid');


-- 2. Insert feedback records
INSERT INTO FEEDBACK (ID, CUSTOMER_ID, TYPE, FEEDBACK_COMMENT)
VALUES ('fb-101', 'cust-101', 'SUGGESTION', 'Good service');

INSERT INTO FEEDBACK (ID, CUSTOMER_ID, TYPE, FEEDBACK_COMMENT)
VALUES ('fb-102', 'cust-101', 'PRAISE', 'Helpful staff');

INSERT INTO FEEDBACK (ID, CUSTOMER_ID, TYPE, FEEDBACK_COMMENT)
VALUES ('fb-103', 'cust-102', 'COMPLAIN', 'Long waiting time');


-- 3. Select customers
SELECT * FROM CUSTOMER;

-- 4. Select feedback
SELECT * FROM FEEDBACK;

-- 5. Select a customer by ID
SELECT * FROM CUSTOMER
WHERE ID = 'cust-101';


-- 6. Update a customer
UPDATE CUSTOMER
SET NAME = 'Salma Al-Abri'
WHERE ID = 'cust-101';


-- 7. Delete a feedback record
DELETE FROM FEEDBACK
WHERE ID = 'fb-103';


-- 8. Join CUSTOMER and FEEDBACK
SELECT f.ID, f.TYPE, c.NAME
FROM FEEDBACK f, CUSTOMER c
WHERE f.CUSTOMER_ID = c.ID;


-- 9. Group feedback by type
SELECT TYPE, COUNT(*) FROM FEEDBACK
GROUP BY TYPE;


-- 10. Check the table columns
SELECT TABLE_NAME, COLUMN_NAME, DATA_TYPE
FROM USER_TAB_COLUMNS
WHERE TABLE_NAME IN ('CUSTOMER', 'FEEDBACK')
ORDER BY TABLE_NAME, COLUMN_ID;

-- Save changes made by INSERT, UPDATE, and DELETE
COMMIT;
