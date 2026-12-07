-- ==========================================
-- PART 3: DML Practice on Oracle FREEPDB1
-- ==========================================

-- 1. CREATE (INSERT): 2 customers and 3 feedbacks
INSERT INTO CUSTOMERS (ID, NAME) VALUES ('cust-101', 'Salma');
INSERT INTO CUSTOMERS (ID, NAME) VALUES ('cust-102', 'Tariq');

INSERT INTO FEEDBACK (ID, FEEDBACK_MESSAGE, FEEDBACK_TYPE, CUSTOMER_ID)
VALUES ('fb-201', 'Please add dark mode to the support portal', 'SUGGESTION', 'cust-101');

INSERT INTO FEEDBACK (ID, FEEDBACK_MESSAGE, FEEDBACK_TYPE, CUSTOMER_ID)
VALUES ('fb-202', 'Ticket took too long to assign', 'COMPLAIN', 'cust-101');

INSERT INTO FEEDBACK (ID, FEEDBACK_MESSAGE, FEEDBACK_TYPE, CUSTOMER_ID)
VALUES ('fb-203', 'Search filter works great now', 'SUGGESTION', 'cust-102');

-- 2. READ (SELECT): 4 queries (including JOIN and GROUP BY)
SELECT * FROM CUSTOMERS;

SELECT * FROM FEEDBACK WHERE FEEDBACK_TYPE = 'SUGGESTION';

SELECT f.ID AS FEEDBACK_ID,
       f.FEEDBACK_TYPE,
       f.FEEDBACK_MESSAGE,
       c.NAME AS CUSTOMER_NAME
FROM FEEDBACK f
         JOIN CUSTOMERS c ON f.CUSTOMER_ID = c.ID;

SELECT FEEDBACK_TYPE, COUNT(*) AS FEEDBACK_COUNT
FROM FEEDBACK
GROUP BY FEEDBACK_TYPE;

-- 3. UPDATE: always include a WHERE clause
UPDATE FEEDBACK
SET FEEDBACK_MESSAGE = 'Updated suggestion: add dark mode and quick shortcuts'
WHERE ID = 'fb-201';

UPDATE CUSTOMERS
SET NAME = 'Salma Al-Harthy'
WHERE ID = 'cust-101';

-- 4. DELETE: always include a WHERE clause
DELETE FROM FEEDBACK
WHERE ID = 'fb-202';

-- 5. COMMIT transaction so changes persist and are visible to desk-api
COMMIT;