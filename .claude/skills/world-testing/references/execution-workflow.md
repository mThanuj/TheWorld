# Execution workflow

The fifteen steps for any test-writing or implementation task. Each step names what to do and what to look at.

| Step | Do | Look at |
|---|---|---|
| 1. Understand the behaviour | Restate the requested behaviour in one sentence. Note inputs, outputs, errors and state changes. | The request, the roadmap task |
| 2. Read the specification | Find the requirement IDs, decisions and acceptance criteria that govern it. | `docs/phase-1/scope.md`, `docs/decisions/README.md`, `docs/phase-1/systems/` |
| 3. Inspect the production code | Read the affected classes and their callers. Note validation rules, boundaries and exception messages. | `src/main/java/com/theworld/` |
| 4. Inspect the existing tests | Find the tests and fixtures for those classes, and what they already cover. | The same package under `src/test/<level>/java/` and `src/test/fixtures/java/` |
| 5. Assess the impact | List the directly changed classes and the indirectly affected ones, such as callers and the packaged jar. | `git diff`, callers |
| 6. Classify the levels | Fill the impact matrix. | [change-impact-matrix.md](change-impact-matrix.md) |
| 7. Enumerate the cases | Positive, negative, boundary (minimum, maximum, just inside, just outside, zero, overflow) and exceptional cases. | The validation rules from step 3 |
| 8. Find invariants and transitions | Which INV items, state machines or round trips apply. | [simulation-testing.md](simulation-testing.md) |
| 9. Design the minimum set | One test per behaviour. Tables for families of cases. Properties for "for all inputs" claims. | [test-standards.md](test-standards.md) |
| 10. Implement | Follow the repository conventions. Create each test class in the source root of its suffix (`src/test/<level>/java`) and each new helper in `src/test/fixtures/java`, in the package of the code under test. A bug fix starts with the failing test. | [test-standards.md](test-standards.md) |
| 11. Run targeted tests | Run the new or changed classes and see them pass. For a new test, also see it fail against a broken copy of the code, or before the fix. | Commands below |
| 12. Run the mandatory suites | `./mvnw -B verify`. For configuration or simulation logic, also `-Pmutation`. | Commands below |
| 13. Investigate failures | Find the root cause. Do not retry blindly, weaken assertions or skip tests. | Surefire or Failsafe reports |
| 14. Review quality | Check assertion strength, coverage gaps and surviving mutants. | [test-review-checklist.md](test-review-checklist.md) |
| 15. Report | The completion report in `SKILL.md`, with observed results only. | |

In the RED stage of the [development workflow](../../../../CONTRIBUTING.md#development-workflow), steps 1 to 11 apply without any production code change, except the base rejection reasons the prompt lists (D-074): their enum constants, or a new `*Rejection` enum, and the catalogue test rows. Throw sites and validation logic are the owner's. At step 11 the new tests are expected to fail: confirm that each fails for the expected reason, and record whether it fails to compile or fails on its assertions. Steps 12 to 14 follow once the owner has implemented the code.

## Commands

The full table, with expected counts, is in the [testing strategy](../../../../docs/testing/testing-strategy.md#commands).

| Purpose | Command |
|---|---|
| One Surefire class | `./mvnw -B test -Dtest=<ClassName>` |
| One Failsafe class | `./mvnw -B verify -Dit.test=<ClassName> -Dsurefire.skip=true -Dcoverage.check.skip=true` |
| One level | `./mvnw -B test -P<unit\|component\|property\|architecture>` or `./mvnw -B verify -P<integration\|system\|e2e>` |
| Everything CI runs | `./mvnw -B verify` |
| Mutation testing | `JAVA_HOME=<jdk-25> ./mvnw -B verify -Pmutation` |
| Property tests with another sample set | `./mvnw -B test -Dtest=<Name>PropertyTest -Dtheworld.property.seed=<n>` |

## Environment notes

- Maven compiles and tests on a JDK 25 toolchain. Maven itself may run on an older JDK, except for PIT, which needs Maven on JDK 25.
- In a sandboxed Claude Code session, Maven may be unable to download artifacts and PIT may be unable to open its local socket (`SocketException: Operation not permitted`). Run Maven offline from the local repository with `-o` when artifacts are cached. Otherwise give the user the exact command with absolute paths, say which output to send back, and wait. Never infer the result.
- Do not run two Maven builds in the same `target/` at once. One build's reports and jar overwrite the other's.
- Reports from renamed or deleted classes stay in `target/` until it is deleted. Delete `target/` before counting tests from the XML reports.
