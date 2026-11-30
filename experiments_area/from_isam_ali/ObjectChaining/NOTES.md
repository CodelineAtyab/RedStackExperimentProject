# NOTES: Service unit tests (#708)

## Tests per service
| Service | Tests written |
|---|---|
| `CustomerService` | 6 |
| `EmployeeService` | 14 |
| `FeedbackService` | 11 |
| **Total** | **31** |

## What I skipped and why
- `FeedbackService.customerExists(...)` is not tested. It uses `@Autowired CustomerService`, which is `null` when I create the service with plain `new` (no Spring).
- `CustomerService` has no `update` or `deleteOne` yet (they are still a TODO), so there was nothing to test for them.
- No service has `@PostConstruct` dummy data, so there was nothing to call by hand.

## One bug or surprise the tests showed
No bugs found. All 31 tests passed on the first full run.

While reading the code I noticed two possible problems that the tests do not cover:
- `getAll()` returns the internal list itself, so a caller could change it.
- `getOne`, `update` and `deleteOne` call `getId().equals(id)`, which would throw a `NullPointerException` if a stored object had a null id.

## Blockers
Putting CustomerServiceTest , EmployeeServiceTest and FeedbackServiceTest needed to be put in test/java so the Beforeeach can work so instead of making a services package , it was easier to just use intelij suggestion for it to work.

## Maven result
Command: `mvn test`

```
Running org.example.tests.CustomerServiceTest
Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
Running org.example.tests.EmployeeServiceTest
Tests run: 14, Failures: 0, Errors: 0, Skipped: 0
Running org.example.tests.FeedbackServiceTest
Tests run: 11, Failures: 0, Errors: 0, Skipped: 0

Results:
Tests run: 31, Failures: 0, Errors: 0, Skipped: 0

BUILD SUCCESS
Total time: 6.915 s
Finished at: 2026-11-30T14:21:59+04:00
```