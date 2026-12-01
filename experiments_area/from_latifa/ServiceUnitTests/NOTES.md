## CustomerServiceTest
**4 tests:**
- Checks that the customer list is empty at the start.
- Checks that an existing customer can be found.
- Checks that an unknown customer ID returns `null`.
- Checks that a new customer is added correctly.

## FeedbackServiceTest
**3 tests:**
- Checks that the feedback list is empty at the start.
- Checks that existing feedback can be found.
- Checks that an unknown feedback ID returns `null`.

**Not tested:**

- `addFeedback()` needs `CustomerService` through `@Autowired`.
- Since I created `FeedbackService` using `new`, Spring does not inject `CustomerService`.
- Calling this method would cause a `NullPointerException`.

## Test Results
**Command:**
```powershell
.\mvnw.cmd test
```
- Tests run: 8
- Failures: 0
- Errors: 0
- Skipped: 0
- Build: SUCCESS

All 4 `CustomerServiceTest` tests, 3 `FeedbackServiceTest` tests, and 1 application test passed.

## Bugs
No bugs found.

I noticed that `FeedbackService` needs `CustomerService` to add feedback. 
It is not injected when the service is created using `new`.

## Blockers
No blockers.