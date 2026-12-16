-- dml-practice.sql  (Issue #860, Part 3)
-- Oracle Free 23, service FREEPDB1, user DESK (see desk-api docker-compose.yaml).
-- DML only: no CREATE / ALTER / DROP / TRUNCATE. Hibernate (ddl-auto=update) already created the tables.
--
-- Schema, taken from the JPA entities of FeedbackCrudCustomerLink (Customer.java, Feedback.java):
--   CUSTOMER (ID VARCHAR2 PK, NAME VARCHAR2)
--       There is no PASS_HASH column in this project: customers log in through in-memory Spring users,
--       so no password hash is stored in the database.
--   FEEDBACK (ID VARCHAR2 PK, FEEDBACK_MESSAGE VARCHAR2, TYPE VARCHAR2, CUSTOMER_ID VARCHAR2 FK -> CUSTOMER.ID)
--       The message column is FEEDBACK_MESSAGE (the Java field is "message"). TYPE holds the enum name
--       exactly as written in FeedbackType: PRAISE, COMPLAIN or SUGGESTION.
-- Before running, confirm the real names in DbVisualizer (open CUSTOMER and FEEDBACK, "Columns" tab).
-- Run each statement with "Execute" (Ctrl+Enter), or the whole script with "Execute as script" (Alt+X).


-- ============================================================
-- A. INSERT
-- ============================================================

-- Two new customers
INSERT INTO CUSTOMER (ID, NAME) VALUES ('cust-101', 'Salma');
INSERT INTO CUSTOMER (ID, NAME) VALUES ('cust-102', 'Khalid');

-- Three feedback records linked to those customers (CUSTOMER_ID must already exist)
INSERT INTO FEEDBACK (ID, FEEDBACK_MESSAGE, TYPE, CUSTOMER_ID)
VALUES ('fb-101', 'Please add more seating areas', 'SUGGESTION', 'cust-101');

INSERT INTO FEEDBACK (ID, FEEDBACK_MESSAGE, TYPE, CUSTOMER_ID)
VALUES ('fb-102', 'The delivery was very late', 'COMPLAIN', 'cust-101');

INSERT INTO FEEDBACK (ID, FEEDBACK_MESSAGE, TYPE, CUSTOMER_ID)
VALUES ('fb-103', 'Friendly staff, great service', 'PRAISE', 'cust-102');


-- ============================================================
-- B. SELECT
-- ============================================================

-- Query 1: all customers
SELECT ID, NAME
FROM CUSTOMER
ORDER BY NAME;

-- Query 2: all feedback of type SUGGESTION
SELECT ID, FEEDBACK_MESSAGE, TYPE, CUSTOMER_ID
FROM FEEDBACK
WHERE TYPE = 'SUGGESTION';

-- Query 3: feedback with the customer's name (INNER JOIN on the foreign key)
SELECT f.ID, f.FEEDBACK_MESSAGE, f.TYPE, c.NAME AS CUSTOMER_NAME
FROM FEEDBACK f
INNER JOIN CUSTOMER c ON f.CUSTOMER_ID = c.ID
ORDER BY c.NAME, f.ID;

-- Query 4: number of feedback records per type (COUNT + GROUP BY)
SELECT TYPE, COUNT(*) AS TOTAL
FROM FEEDBACK
GROUP BY TYPE
ORDER BY TOTAL DESC;


-- ============================================================
-- C. UPDATE  (every UPDATE has a WHERE clause)
-- ============================================================

-- Change the comment of one feedback record
UPDATE FEEDBACK
SET FEEDBACK_MESSAGE = 'Please add more seating areas and a quiet corner'
WHERE ID = 'fb-101';

-- Change the name of one customer
UPDATE CUSTOMER
SET NAME = 'Khalid Al Balushi'
WHERE ID = 'cust-102';


-- ============================================================
-- D. DELETE  (WHERE clause on the primary key; customers are never deleted,
--             because FEEDBACK rows still point to them)
-- ============================================================

DELETE FROM FEEDBACK
WHERE ID = 'fb-103';


-- ============================================================
-- E. COMMIT  (without it the API, which uses another connection, cannot see the changes)
-- ============================================================

COMMIT;


-- ============================================================
-- Verification after COMMIT (read-only)
-- Expected: cust-101 Salma, cust-102 Khalid Al Balushi; fb-101 with the updated text and fb-102 remain;
--           fb-103 is gone.
-- ============================================================

SELECT ID, NAME FROM CUSTOMER WHERE ID IN ('cust-101', 'cust-102');

SELECT ID, FEEDBACK_MESSAGE, TYPE, CUSTOMER_ID FROM FEEDBACK WHERE ID IN ('fb-101', 'fb-102', 'fb-103');
