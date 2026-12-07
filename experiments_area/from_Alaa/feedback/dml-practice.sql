-- CREATE: Insert customers

INSERT INTO CUSTOMER (ID, NAME)
VALUES ('cust-101', 'Noor');

INSERT INTO CUSTOMER (ID, NAME)
VALUES ('cust-102', 'Ahmed');


-- CREATE: Insert feedback

INSERT INTO FEEDBACK (ID, FEEDBACK_COMMENT, FEEDBACK_TYPE, CUSTOMER_ID)
VALUES ('fd-101', 'Excellent service', 'PRAISE', 'cust-101');

INSERT INTO FEEDBACK (ID, FEEDBACK_COMMENT, FEEDBACK_TYPE, CUSTOMER_ID)
VALUES ('fd-102', 'Add more payment options', 'SUGGESTION', 'cust-101');

INSERT INTO FEEDBACK (ID, FEEDBACK_COMMENT, FEEDBACK_TYPE, CUSTOMER_ID)
VALUES ('fd-103', 'Slow response time', 'COMPLAIN', 'cust-102');


-- READ: All customers

SELECT * FROM CUSTOMER;


-- READ: Suggestions

SELECT * FROM FEEDBACK
WHERE FEEDBACK_TYPE = 'SUGGESTION';


-- READ: Join customer and feedback

SELECT F.ID, C.NAME, F.FEEDBACK_COMMENT, F.FEEDBACK_TYPE
FROM FEEDBACK F
         JOIN CUSTOMER C
              ON F.CUSTOMER_ID = C.ID;


-- READ: Count feedback by type

SELECT FEEDBACK_TYPE, COUNT(*) AS TOTAL
FROM FEEDBACK
GROUP BY FEEDBACK_TYPE;


-- UPDATE: Feedback comment

UPDATE FEEDBACK
SET FEEDBACK_COMMENT = 'Add more online payment options'
WHERE ID = 'fd-102';


-- UPDATE: Customer name

UPDATE CUSTOMER
SET NAME = 'Noor Ahmed'
WHERE ID = 'cust-101';


-- DELETE: Feedback

DELETE FROM FEEDBACK
WHERE ID = 'fd-103';


-- Save changes

COMMIT;