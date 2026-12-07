
-- Create two customers and three feedback entries linked to them.
INSERT INTO CUSTOMER (ID, NAME)
VALUES ('cust-860-01', 'Salma SQL');

INSERT INTO CUSTOMER (ID, NAME)
VALUES ('cust-860-02', 'Khalid SQL');

INSERT INTO FEEDBACK (ID, FEEDBACK_MESSAGE, FEEDBACK_TYPE, CUSTOMER_ID)
VALUES ('fb-860-01', 'Add an online booking calendar.', 'SUGGESTION', 'cust-860-01');

INSERT INTO FEEDBACK (ID, FEEDBACK_MESSAGE, FEEDBACK_TYPE, CUSTOMER_ID)
VALUES ('fb-860-02', 'Add appointment reminders.', 'SUGGESTION', 'cust-860-02');

INSERT INTO FEEDBACK (ID, FEEDBACK_MESSAGE, FEEDBACK_TYPE, CUSTOMER_ID)
VALUES ('fb-860-03', 'The staff were helpful.', 'PRAISE', 'cust-860-01');

-- Read all customers.
SELECT ID, NAME, PROFILE_KEY
FROM CUSTOMER
ORDER BY NAME, ID;

-- Read feedback of type SUGGESTION.
SELECT ID, FEEDBACK_MESSAGE, FEEDBACK_TYPE, CUSTOMER_ID
FROM FEEDBACK
WHERE FEEDBACK_TYPE = 'SUGGESTION'
ORDER BY ID;

-- Read feedback alongside the customer's name.
SELECT f.ID, f.FEEDBACK_MESSAGE, f.FEEDBACK_TYPE, c.NAME AS CUSTOMER_NAME
FROM FEEDBACK f
JOIN CUSTOMER c ON c.ID = f.CUSTOMER_ID
ORDER BY f.ID;

-- Count feedback entries per type.
SELECT FEEDBACK_TYPE, COUNT(*) AS FEEDBACK_COUNT
FROM FEEDBACK
GROUP BY FEEDBACK_TYPE
ORDER BY FEEDBACK_TYPE;

-- Update one feedback message and one customer name.
UPDATE FEEDBACK
SET FEEDBACK_MESSAGE = 'Add an online booking calendar with available time slots.'
WHERE ID = 'fb-860-01';

UPDATE CUSTOMER
SET NAME = 'Salma SQL Updated'
WHERE ID = 'cust-860-01';

-- Delete one feedback entry and leave both suggestions for the API check.
DELETE FROM FEEDBACK
WHERE ID = 'fb-860-03';

COMMIT;
