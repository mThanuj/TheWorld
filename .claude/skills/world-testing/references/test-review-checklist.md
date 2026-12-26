# Test review checklist

Use this list when reviewing tests in a change, a coverage report or a mutation report.

## A test in a change

- [ ] It fails without the change. For a bug fix, it reproduced the bug.
- [ ] It asserts the specific outcome: the value, the state, or the exception type with its stable rule statement, or with its exact message when the message is user-facing. It does not just assert that "no exception was thrown" or "something failed".
- [ ] Boundaries are covered on both sides: minimum, maximum, just inside, just outside, zero, negative and overflow, wherever they apply.
- [ ] Rejections assert that the state did not change.
- [ ] Its level and suffix match [testing-levels.md](testing-levels.md).
- [ ] It is deterministic: no sleeps, no wall clock, no unseeded randomness, no shared mutable state between tests, no dependence on test order.
- [ ] It follows [test-standards.md](test-standards.md): AssertJ, package-private, behaviour name, no comments.
- [ ] Expected values come from the specification, not from running the code and copying its output.
- [ ] No production behaviour or gate was weakened to make it pass.

## Coverage

Run `./mvnw -B verify`, then read `target/site/jacoco/index.html`, or summarise `target/site/jacoco/jacoco.csv`.

- The gate is 95% line and branch coverage across all production classes. Never lower it, and never exclude a class to meet it.
- For each uncovered line, decide whether it is a missing test, dead code, or reachable only out of process, like `Main`'s exit path. Report dead code instead of deleting it in a test change.
- Coverage shows only what ran. A covered line with a weak assertion still needs the mutation check.

## Mutation

Run `JAVA_HOME=<jdk-25> ./mvnw -B verify -Pmutation`, then read `target/pit-reports/index.html` or `target/pit-reports/mutations.xml`.

- `SURVIVED`: a test ran the code but no assertion noticed the change. Strengthen or add an assertion.
- `NO_COVERAGE`: no test ran the code. Add a test.
- The score must stay at or above `mutation.threshold` in `pom.xml`. Never lower it to pass.
- An equivalent mutant, one that no test could ever detect, is reported to the owner with the reason. Excluding it or lowering the threshold is the owner's decision.

## Testing architecture

- [ ] Every test class appears in exactly one category profile, and the profiles together run the same tests as `verify`.
- [ ] `TestSuiteArchitectureTest` and `ArchitectureTest` pass, and no rule was loosened without a recorded reason.
- [ ] New tools or techniques are recorded in the [testing strategy](../../../../docs/testing/testing-strategy.md) and, if significant, as a decision.
