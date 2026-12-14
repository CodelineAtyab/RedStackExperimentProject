-- Task #860 - Part 3: SQL DML

-- CREATE: Insert two customers

INSERT INTO CUSTOMER (ID, NAME)
VALUES ('cust-860-101', 'Noor');

INSERT INTO CUSTOMER (ID, NAME)
VALUES ('cust-860-102', 'Ahmed');


-- CREATE: Insert three feedback records

INSERT INTO FEEDBACK (ID, FEEDBACK_COMMENT, FEEDBACK_TYPE, CUSTOMER_ID)
VALUES ('fb-860-101', 'Add more payment options', 'SUGGESTION', 'cust-860-101');

INSERT INTO FEEDBACK (ID, FEEDBACK_COMMENT, FEEDBACK_TYPE, CUSTOMER_ID)
VALUES ('fb-860-102', 'Excellent support', 'PRAISE', 'cust-860-101');

INSERT INTO FEEDBACK (ID, FEEDBACK_COMMENT, FEEDBACK_TYPE, CUSTOMER_ID)
VALUES ('fb-860-103', 'Improve website speed', 'SUGGESTION', 'cust-860-102');


-- READ: Get all customers

SELECT * FROM CUSTOMER;


-- READ: Get all suggestions

SELECT * FROM FEEDBACK
WHERE FEEDBACK_TYPE = 'SUGGESTION';


-- READ: Get feedback with customer names

SELECT f.ID, f.FEEDBACK_COMMENT, f.FEEDBACK_TYPE, c.NAME
FROM FEEDBACK f
         JOIN CUSTOMER c ON f.CUSTOMER_ID = c.ID;


-- READ: Count feedback by type

SELECT FEEDBACK_TYPE, COUNT(*) AS TOTAL
FROM FEEDBACK
GROUP BY FEEDBACK_TYPE;


-- UPDATE: Change feedback comment

UPDATE FEEDBACK
SET FEEDBACK_COMMENT = 'Add more online payment options'
WHERE ID = 'fb-860-101';


-- UPDATE: Change customer name

UPDATE CUSTOMER
SET NAME = 'Noor Ahmed'
WHERE ID = 'cust-860-101';


-- DELETE: Delete one feedback

DELETE FROM FEEDBACK
WHERE ID = 'fb-860-102';


-- Save changes

COMMIT;