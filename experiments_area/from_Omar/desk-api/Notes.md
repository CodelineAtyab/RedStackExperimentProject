# Notes

## Changes Made
- Removed `Datastore` usage and kept lists inside `CustomerService` and `FeedbackService`.
- Updated `CustomerController` and `FeedbackController` to use `ResponseEntity` and standard loops/lists without enums.
- Added JUnit 5 unit tests in `CustomerServiceTest` and `FeedbackServiceTest` using `new` instantiation in `@BeforeEach`.

## Test Results
- Ran `mvn test` with all service unit tests passing.

## Blockers
- None.