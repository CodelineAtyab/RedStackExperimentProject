
CustomerServiceTest
Number of tests: 4 test passed
Tested adding a customer, getting all customers, finding an existing customer, and checking an unknown customer ID.

FeedbackServiceTest
Number of tests: 5 test passed
Tested adding feedback for an existing customer, rejecting feedback for an unknown customer, getting all feedback, finding existing feedback, and checking an unknown feedback ID.

Tests run: 10, Failures: 0, Errors: 0, Skipped: 0

Assertions Used
assertEquals
assertNotNull
assertSame 
assertTrue
assertNull

 Bug or Surprise
FeedbackService needs CustomerService to check whether the customer exists before adding feedback.

Blockers
Maven commands were not recognized in PowerShell because Maven was not available in PATH and the project did not contain mvnw.cmd.
Both test classes were successfully run from IntelliJ.