# Testing levels

How to choose the level for a test. The level table, with runners, profiles and examples, is canonical in the [testing strategy](../../../../docs/testing/testing-strategy.md#levels).

## Choosing a level

Answer these in order and stop at the first yes.

| Question | Level | Suffix | Source root |
|---|---|---|---|
| Is it a structural rule about packages, dependencies or naming? | Architecture | `*ArchitectureTest` in `com.theworld.architecture` | `src/test/architecture/java` |
| Is it a claim "for all inputs" or "for any sequence"? | Property | `*PropertyTest` | `src/test/property/java` |
| Does it need the packaged jar, a separate JVM, the exit status or the real log file? | End-to-end | `*E2EIT` | `src/test/e2e/java` |
| Does it go through `Main` or the whole application in-process? | System | `*SystemIT` | `src/test/system/java` |
| Does it cross a real infrastructure boundary: class-path resources, Jackson, files, threads, clocks? | Integration | `*IT` | `src/test/integration/java` |
| Does it need several production classes of one concern working together? | Component | `*ComponentTest` | `src/test/component/java` |
| Otherwise | Unit | `*Test` | `src/test/unit/java` |

The class goes in the package of the code it tests, under the root of its level. Helpers that are not tests go in `src/test/fixtures/java`, and resources in the `resources` folder of the level whose tests read them ([source roots](../../../../docs/testing/testing-strategy.md#source-roots)).

Prefer the lowest level that can observe the behaviour. Add a higher level only for what the lower one cannot see.

## Examples from this repository

| Behaviour | Level | Class |
|---|---|---|
| `SimulationDateTime` rejects month 13 | Unit | `SimulationDateTimeTest` |
| The calendar round-trips every non-negative minute | Property | `SimulationCalendarPropertyTest` |
| Ticks of a configured clock map to the expected calendar dates | Component | `SimulationTimeComponentTest` |
| A JSON file with an unknown property is rejected with its path | Integration | `ConfigLoaderIT` |
| Startup logs the loaded configuration at INFO | System | `ApplicationStartupSystemIT` |
| Invalid configuration makes the jar exit with status 1 | End-to-end | `PackagedApplicationE2EIT` |
| Simulation code never reads the wall clock | Architecture | `ArchitectureTest` |

## Runner facts

- Surefire runs `*Test` classes in the `test` phase. Failsafe runs `*IT` classes in `integration-test`, after the jar is built.
- Both plugins fail when they discover no tests. A class with any other suffix fails `TestSuiteArchitectureTest`.
- A test in the wrong root, a helper in a test root, a test in `fixtures`, an extra folder under `src/test` or a resource path used by two roots fails the layout rules in `TestSuiteArchitectureTest` (D-073).
- Failsafe tests get the jar path in the system property `theworld.jar`.
- Each category profile skips the coverage gate. Only plain `verify` and `-Pfull` check coverage.
