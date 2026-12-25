# Change-impact matrix

How to build the testing impact matrix for a change. The change types and what each requires are canonical in the [testing strategy](../../../../docs/testing/testing-strategy.md#change-impact-assessment).

## Procedure

1. List every production file the change touches, and every file that depends on them.
2. For each, find its row or rows in the strategy's change-impact table. A change usually matches more than one row, such as a validation rule that is also a bug fix.
3. Merge the rows. A category that any row requires is Required.
4. Fill one row per category below. Give a reason for every "Not applicable".
5. Write or update the tests for every Required row before reporting completion.

## Report table

| Testing category | Applicability | Reason | Status |
|---|---|---|---|
| Unit | | | |
| Component | | | |
| Property | | | |
| State-transition | | | |
| Regression | | | |
| Architecture | | | |
| Integration | | | |
| System | | | |
| End-to-end | | | |
| Concurrency | | | |
| Scenario | | | |
| Determinism | | | |
| Performance | | | |
| Mutation | | | |

- **Applicability:** Required, Recommended or Not applicable.
- **Status:** Added, Updated, Unchanged and passing, Not run (with the reason), or DEFERRED (with the trigger from the strategy's [deferred capabilities](../../../../docs/testing/testing-strategy.md#deferred-capabilities)).

## Worked example

Adding a rule that `SimulationConfig.minutesPerTick` must divide 1,440 evenly:

| Testing category | Applicability | Reason | Status |
|---|---|---|---|
| Unit | Required | New validation rule on a record | Added: accepted divisors, rejected non-divisors, boundaries |
| Property | Recommended | "Every accepted value divides a day" is a law over all ints | Added |
| Integration | Required | The rule is reached through JSON binding | Added a fixture file and a `ConfigLoaderIT` row |
| End-to-end | Recommended | Startup now fails for more files | Unchanged and passing; the exit path is already covered |
| Mutation | Recommended | Validation logic | Run: no surviving mutants in `SimulationConfig` |
| State-transition, Concurrency, Scenario, Determinism, Performance | Not applicable | No state machine, threads, world or timing involved | |
