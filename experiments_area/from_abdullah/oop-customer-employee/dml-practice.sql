-- #860 Oracle DML practice. Run once in SQL Commander against FREEPDB1.
-- Disable auto-commit so the final COMMIT saves these changes together.
-- Roll back if a statement fails. These IDs belong only to this exercise.

-- Create two customers, then the three linked feedback rows.
INSERT INTO employees_api_customers (customer_id, customer_name)
VALUES ('86000000-0000-4000-8000-000000000001', 'Salma 860');

INSERT INTO employees_api_customers (customer_id, customer_name)
VALUES ('86000000-0000-4000-8000-000000000002', 'Khalid 860');

INSERT INTO employees_api_feedback (feedback_id, customer_id, feedback_message, feedback_type)
VALUES ('86000000-0000-4000-8000-000000000101', '86000000-0000-4000-8000-000000000001',
        'Add a quieter waiting area', 'SUGGESTION');

INSERT INTO employees_api_feedback (feedback_id, customer_id, feedback_message, feedback_type)
VALUES ('86000000-0000-4000-8000-000000000102', '86000000-0000-4000-8000-000000000002',
        'The support team was helpful', 'PRAISE');

INSERT INTO employees_api_feedback (feedback_id, customer_id, feedback_message, feedback_type)
VALUES ('86000000-0000-4000-8000-000000000103', '86000000-0000-4000-8000-000000000002',
        'The wait was long', 'COMPLAIN');

-- Read customer rows, suggestions, feedback with the customer name, and type counts.
SELECT customer_id, customer_name
FROM employees_api_customers
ORDER BY customer_name, customer_id;

SELECT feedback_id, customer_id, feedback_message, feedback_type
FROM employees_api_feedback
WHERE feedback_type = 'SUGGESTION'
ORDER BY feedback_id;

SELECT f.feedback_id, f.feedback_message, f.feedback_type, c.customer_name
FROM employees_api_feedback f
JOIN employees_api_customers c ON c.customer_id = f.customer_id
ORDER BY c.customer_name, f.feedback_id;

SELECT feedback_type, COUNT(*) AS feedback_count
FROM employees_api_feedback
GROUP BY feedback_type
ORDER BY feedback_type;

-- Update and delete only rows created by this exercise.
UPDATE employees_api_feedback
SET feedback_message = 'Add a quieter waiting area near reception'
WHERE feedback_id = '86000000-0000-4000-8000-000000000101';

UPDATE employees_api_customers
SET customer_name = 'Salma 860 Updated'
WHERE customer_id = '86000000-0000-4000-8000-000000000001';

DELETE FROM employees_api_feedback
WHERE feedback_id = '86000000-0000-4000-8000-000000000103';

COMMIT;
