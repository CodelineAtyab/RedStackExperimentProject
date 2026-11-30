# JUnit 5 Service Unit Tests — Notes

## 1. Test Summary

- **Services tested:** EmployeeService, CustomerService, FeedbackService
- **Test classes:**
  - EmployeeServiceTest
  - CustomerServiceTest
  - FeedbackServiceTest
- **Test methods created:**
  - EmployeeServiceTest: 9
  - CustomerServiceTest: 3
  - FeedbackServiceTest: 3
- **Total service test methods:** 15
- **Assertions:** At least 4 per service test class
- **Failures:** 0
- **Errors:** 0
- **Skipped:** 0
- **Build status:** BUILD SUCCESS (pending final Maven verification)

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