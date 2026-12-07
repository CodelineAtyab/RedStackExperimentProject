

-- 1. INSERT 2 customeers


INSERT INTO CUSTOMER (ID, NAME)
VALUES ('CUST001', 'Ahmed');

INSERT INTO CUSTOMER (ID, NAME)
VALUES ('CUST002', 'Mohammed');



-- 2. 3 INSERTS INTO FEEDBACK


INSERT INTO FEEDBACK (ID, BELONGS_TO_ID, FEEDBACK_COMMENT, TYPE, BY_CUSTOMER_ID)
VALUES ('FB001', 'CUST001', 'Excellent service', 'PRAISE', 'CUST002');

INSERT INTO FEEDBACK (ID, BELONGS_TO_ID, FEEDBACK_COMMENT, TYPE, BY_CUSTOMER_ID)
VALUES ('FB002', 'CUST002', 'Needs improvement', 'COMPLAIN', 'CUST001');

INSERT INTO FEEDBACK (ID, BELONGS_TO_ID, FEEDBACK_COMMENT, TYPE, BY_CUSTOMER_ID)
VALUES ('FB003', 'CUST001', 'Thank you for the support', 'PRAISE', 'CUST002');


-- 3. 4 SELECT QUERIES (4 SELECTS)


-- Select all customers
SELECT * FROM CUSTOMER;

-- Select all feedback records
SELECT * FROM FEEDBACK;

-- JOIN: Show feedback with the customer it belongs to
SELECT
    F.ID,
    F.FEEDBACK_COMMENT,
    F.TYPE,
    C.NAME AS CUSTOMER_NAME
FROM FEEDBACK F
         JOIN CUSTOMER C
              ON F.BELONGS_TO_ID = C.ID;

SELECT
    TYPE,
    COUNT(*) AS FEEDBACK_COUNT
FROM FEEDBACK
GROUP BY TYPE; -- The group by removes any duplicates returned from the TYPE column, giving us ONLY one version of everything


-- ==========================================
-- 4. UPDATE QUERIES (2 UPDATES)
-- ==========================================

UPDATE CUSTOMER
SET NAME = 'Ahmed Updated'
WHERE ID = 'CUST001';

UPDATE FEEDBACK
SET FEEDBACK_COMMENT = 'Updated feedback comment'
WHERE ID = 'FB001';


-- ==========================================
-- 5. DELETE QUERY (1 DELETE)
-- ==========================================

DELETE FROM FEEDBACK
WHERE ID = 'FB003';


COMMIT;
