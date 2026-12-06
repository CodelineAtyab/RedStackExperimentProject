CustomerServiceTest
Number of tests: 4 passed.
Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.158 s -- in Tests.JUnitTests.CustomerServiceTest

Tested:
Adding a customer.
Getting all customers.
Finding an existing customer.
Checking an unknown customer ID.

FeedbackServiceTest
Number of tests: 3 passed.
Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.016 s -- in Tests.JUnitTests.FeedbackServiceTest

Tested:
Getting all feedback.
Finding existing feedback.
Checking an unknown feedback ID.
......................................................................................................................................................................................

The addFeedback() method was not tested because it requires CustomerService through @Autowired. According to the task instructions,
only methods that do not require the injected service were tested.

Test Results
Tests run: 7, Failures: 0, Errors: 0, Skipped: 0.
Assertions Used

assertEquals
assertNotNull
assertSame
assertTrue
assertNull

Bug or Surprise
FeedbackService depends on CustomerService to check whether a customer exists before adding feedback.

No blockers.