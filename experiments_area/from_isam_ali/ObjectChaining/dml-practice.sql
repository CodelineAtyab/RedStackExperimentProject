-- Part 3: DML practice (Issue #860)
-- DML = Data Manipulation Language: changes the DATA (rows) in tables that already exist.
-- DDL = Data Definition Language: changes the STRUCTURE (tables/columns) - CREATE, ALTER, DROP.
-- Hibernate's ddl-auto already created CUSTOMERS and FEEDBACK (that was DDL); everything below
-- only touches rows in those existing tables, so it is all DML. No CREATE/ALTER/DROP here.

-- =========================================================
-- CREATE (INSERT)
-- =========================================================

-- Two new customers
INSERT INTO customers (id, name) VALUES ('cust-101', 'Noor Al Balushi');
INSERT INTO customers (id, name) VALUES ('cust-102', 'Rashid Al Hinai');

-- Three new feedbacks linked to them (type must match the FeedbackType enum values, e.g. COMPLAIN / PRAISE / SUGGESTION)
INSERT INTO feedback (id, feedback_message, type, customer_id)
VALUES ('fb-101', 'The app is slow during checkout', 'COMPLAIN', 'cust-101');

INSERT INTO feedback (id, feedback_message, type, customer_id)
VALUES ('fb-102', 'Please add dark mode', 'SUGGESTION', 'cust-101');

INSERT INTO feedback (id, feedback_message, type, customer_id)
VALUES ('fb-103', 'Really happy with the support team', 'PRAISE', 'cust-102');

-- =========================================================
-- READ (SELECT)
-- =========================================================

-- All customers
SELECT * FROM customers;

-- All feedback of type SUGGESTION
SELECT * FROM feedback WHERE type = 'SUGGESTION';

-- All feedback with the customer's name next to it (join FEEDBACK and CUSTOMER on CUSTOMER_ID)
SELECT f.id, f.feedback_message, f.type, c.name AS customer_name
FROM feedback f
JOIN customers c ON f.customer_id = c.id;

-- How many feedbacks each type has
SELECT type, COUNT(*) AS total
FROM feedback
GROUP BY type;

-- =========================================================
-- UPDATE
-- =========================================================

-- Change the comment of one feedback
UPDATE feedback
SET feedback_message = 'The app is slow during checkout, especially on mobile'
WHERE id = 'fb-101';

-- Change the name of one customer
UPDATE customers
SET name = 'Noor Al Balushi-Said'
WHERE id = 'cust-101';

-- =========================================================
-- DELETE
-- =========================================================

-- Delete one feedback by its id
DELETE FROM feedback WHERE id = 'fb-102';

-- =========================================================
-- Save the changes (Oracle keeps them in a transaction until committed)
-- =========================================================
COMMIT;
