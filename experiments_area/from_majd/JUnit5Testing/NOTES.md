# JUnit 5 Service Unit Tests — Notes

## 1. Test Summary

** Tests run: 7, Failures: 0, Errors: 0, Skipped: 0 **

## 2. Methods Tested


### CustomerService
- `getCustomerById()`
- `registerNewCustomer()`

### FeedbackService
- `createFeedback()`
- `getFeedbackById()`

Tests cover existing and non-existing IDs where applicable, as well as successful registration and creation.

## 3. Bugs or Surprises

No bugs identified during the test-writing process.

## 4. Blockers

Package naming and imports needed attention while setting up CustomerService and its test class.

## 5. How Tests Were Executed

Tests are executed using Maven:

```powershell
.\mvnw.cmd test
```

Final Maven test results should be recorded after running all three service test classes.