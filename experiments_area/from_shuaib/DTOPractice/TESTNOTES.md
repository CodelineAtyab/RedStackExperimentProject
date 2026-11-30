# NOTES.md: Service unit tests

## Tests per service

- `CustomerServiceTest`: 8 tests (create: 5, findById: 3)
- `FeedbackServiceTest`: 6 tests (create: 3, findById: 3)
- Total: 14 service tests. Maven reports 15 because Spring Initializr also
  adds the default `DtoPracticeApplicationTests` (`contextLoads`).

Both services only have two public methods, `create` and `findById`, so every
public method has at least one test, and each `findById` has an unknown-id test.

## Result

```
[INFO] Tests run: 15, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

(Screenshot of the Maven output is in the PR.)

## How the tests are set up

- Test classes are in `src/test/java/com/example/DTOPractice/service/`, in the
  same package as the services, named `<ServiceName>Test`.
- Each class has a `@BeforeEach` method that creates a fresh service with
  `new`, so every test starts with an empty map and the id counter at 0.
- No Spring context is used, so no `@SpringBootTest` and no mocking.
- Assertions used: `assertEquals`, `assertNotEquals`, `assertNotNull`,
  `assertNull`, `assertTrue`, `assertSame`.
- Test names follow `methodName_situation_expectedResult`.

## Bug or surprise

No bugs found. One surprise: an unknown id does not throw an exception.
`findById` returns `null` because it uses `HashMap.get`, so the controller has
to check for `null` itself (that is how the 404 response is produced). My
unknown-id tests use `assertNull` for this reason, not `assertThrows`.

## Blockers

getting fimiliar with the test methods(asserts)