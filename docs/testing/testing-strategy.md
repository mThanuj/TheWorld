# Testing strategy

This is the canonical testing strategy for The World. It defines the test levels, the techniques, the tooling, the naming and implementation conventions, the quality gates, and the commands that run them.

What the tests must prove is specified elsewhere:

| Content | Canonical home |
|---|---|
| The testing requirement | [NFR-TEST-001](../phase-1/scope.md#non-functional-requirements) |
| State invariants INV-001 to INV-008 | [Phase 1 scope](../phase-1/scope.md#state-invariants) |
| Phase 1 acceptance criteria | [Phase 1 scope](../phase-1/scope.md#acceptance-criteria) |
| Engine-specific test coverage | [Core simulation engine](../phase-1/systems/core-simulation-engine.md#testing-strategy) |
| Testing decisions | [D-030](../decisions/README.md#d-030-testing), [D-071](../decisions/README.md#d-071-engine-testing-approach), [D-072](../decisions/README.md#d-072-testing-architecture-and-tooling), [D-073](../decisions/README.md#d-073-test-source-layout) |
| Contributor checklist | [CONTRIBUTING.md](../../CONTRIBUTING.md#testing-expectations) |
| Tool versions | [README technology stack](../../README.md#technology-stack) |

## Philosophy

- Tests are the evidence behind every VERIFIED label. A behaviour without a passing test is not VERIFIED.
- Each behaviour is tested at the lowest level that can observe it. Higher levels cover only what lower levels cannot see, such as resource loading, the entry point or the packaged jar.
- Tests are deterministic. The same code gives the same result on every machine and every run.
- Tests check observable behaviour through public or package-private APIs, not implementation details.
- A test that cannot fail is not a test. A new test should be seen failing at least once, for example against a deliberately broken copy of the code.
- Production behaviour is never weakened to make a test pass. When a test and the specification disagree, the discrepancy is reported and settled in the documentation first.

## Levels

The level of a test class is encoded in its name suffix. The suffix decides which Maven plugin runs it and which profile selects it. Property and architecture tests are techniques rather than levels, but they have their own suffixes so they can be run and reported on their own.

| Level | Verifies | Suffix | Runner | Profile | Examples |
|---|---|---|---|---|---|
| Unit | One class in isolation, in memory | `*Test` | Surefire | `unit` | `SimulationDateTimeTest`, `EngineStatusTest`, `SimulationContextTest` |
| Component | Several classes of one concern working together, in memory, with no threads or I/O | `*ComponentTest` | Surefire | `component` | `SimulationTimeComponentTest` (configuration, clock and calendar) |
| Property | Invariants over many generated inputs | `*PropertyTest` | Surefire | `property` | `SimulationCalendarPropertyTest`, `EngineLifecyclePropertyTest` |
| Architecture | Structural rules over the compiled classes | `*ArchitectureTest` | Surefire | `architecture` | `ArchitectureTest`, `TestSuiteArchitectureTest` |
| Integration | A real infrastructure boundary: class-path resources, Jackson binding, files, threads | `*IT` | Failsafe | `integration` | `ConfigLoaderIT` |
| System | The whole application in-process, through its entry point | `*SystemIT` | Failsafe | `system` | `ApplicationStartupSystemIT` |
| End-to-end | The packaged jar in a separate JVM, as a user runs it | `*E2EIT` | Failsafe | `e2e` | `PackagedApplicationE2EIT` |

Surefire runs in the `test` phase, before packaging. Failsafe runs in the `integration-test` and `verify` phases, after the jar is built, so end-to-end tests run against the real artifact.

## Techniques

| Technique | Status | Convention |
|---|---|---|
| Parameterized | IMPLEMENTED | Every row gets a readable name in the report: a leading `scenario` column with `@ParameterizedTest(name = "{0}")` when the values alone do not explain the case, otherwise a `name` pattern built from the arguments, such as `"{0} -> {1}: {2}"`. `@MethodSource` for typed values, `@EnumSource` to cover every constant. |
| Property-based | IMPLEMENTED | `PropertyCheck.forAll(generator, property)` in a `*PropertyTest` class. See [Property tests](#property-tests). |
| Deterministic simulation | IMPLEMENTED for simulated time | Ticks are advanced explicitly (`SimulationClocks.advancedBy`), with no thread, no pacing and no wall clock. Seeded whole-engine runs arrive with task 1.3.14. |
| State-transition | IMPLEMENTED | The full transition matrix as a table (`EngineStatusTest.followsTransitionMatrix`, 25 rows). Every valid and invalid operation from every reachable status (`EngineLifecycleTest`). Random operation sequences checked against the matrix (`EngineLifecyclePropertyTest`). |
| Regression | IMPLEMENTED | A bug fix starts with a test that fails without the fix. The test is named after the behaviour, not the bug, for example `advanceThatWouldOverflowElapsedMinutesFailsWithoutChangingTheClock`. |
| Architecture | IMPLEMENTED | ArchUnit rules called from Jupiter tests. See [Architecture rules](#architecture-rules). |
| Mutation | IMPLEMENTED | PIT through the `mutation` profile and the weekly mutation workflow. See [Coverage and mutation](#coverage-and-mutation). |
| Scenario | DEFERRED | Needs a world and humans (milestones 1.4 and 1.7). **PROPOSED:** in-process `*ComponentTest` classes that build a small seeded world from a fixture under `src/test/component/resources/scenarios/`, advance it a fixed number of ticks, and assert outcomes and the [state invariants](../phase-1/scope.md#state-invariants). |
| Concurrency | IMPLEMENTED for engine startup | `SimulationEngineStartupIT` (increment 1.3.7.4) calls the engine from separate platform caller threads, releases racing callers together through latches, repeats each race 200 times and bounds every wait at 10 seconds. The threaded engine (tasks 1.3.7 to 1.3.9) is not implemented yet. Tests are `*IT` classes that wait on observable conditions, such as latches and published snapshots, and never on fixed sleeps ([D-071](../decisions/README.md#d-071-engine-testing-approach)). |
| Determinism and replay | DEFERRED | Task 1.3.14: run the same configuration, seed and applied commands twice and compare snapshots ([D-061](../decisions/README.md#d-061-determinism-scope)). |
| Statistical | DEFERRED | Needs the seeded random source (task 1.3.12, [D-060](../decisions/README.md#d-060-random-source)). **PROPOSED:** fixed seeds, a stated sample size, and a tolerance derived from the expected distribution, with the false-failure probability recorded in the test name or the strategy. |
| Performance | DEFERRED | Milestone 1.19. The tool is [OQ-025](../phase-1/scope.md#open-questions) and the numeric targets are TBD ([OQ-024](../phase-1/scope.md#open-questions)). |

### Stress, soak, contract and resilience

None of these exists yet, because the behaviour they would exercise does not exist yet.

| Kind | What it would verify | Trigger |
|---|---|---|
| Stress | The engine at and beyond the scale profiles ([NFR-SCALE](../phase-1/scope.md#non-functional-requirements)) | Milestone 1.19, with the benchmark tool from OQ-025 |
| Soak | Long runs without unbounded growth, such as the bounded event history ([D-066](../decisions/README.md#d-066-event-history)) | Task 1.3.12 and milestone 1.19 |
| Contract | Formats that outlive one run. Today the only one is the configuration JSON, covered by `ConfigLoaderIT`. Save files follow in milestone 1.17 ([INV-008](../phase-1/scope.md#state-invariants)). | Milestone 1.17 |
| Resilience | Tick failure handling and shutdown ([D-040](../decisions/README.md#d-040-tick-failure-handling), [D-070](../decisions/README.md#d-070-application-shutdown)) | Tasks 1.3.6 and 1.3.9 |

## Tools

| Tool | Used for | Notes |
|---|---|---|
| JUnit Jupiter | Every test | Parameterized tests come from `junit-jupiter-params` |
| AssertJ | Every assertion | The only assertion style |
| ArchUnit (`archunit`) | Architecture rules | Plain library called from Jupiter tests; the `archunit-junit5` engine targets JUnit Platform 1.x |
| `PropertyCheck` (test code) | Property-based tests | A seeded sample generator in `com.theworld.testing`; no external library |
| Maven Surefire and Failsafe | Running the levels | Disjoint includes, `failIfNoTests` on both |
| JaCoCo | Line and branch coverage | Checked on every `verify` |
| PIT with `pitest-junit5-plugin` | Mutation testing | Profile only; needs Maven itself on JDK 25 |

Versions are in the [README technology stack](../../README.md#technology-stack), taken from `pom.xml`.

## Layout and naming

- Tests live in the same package as the code they test, in the source root of their level (see [Source roots](#source-roots)). Package-private production members are testable without widening their visibility.
- Architecture tests live in `com.theworld.architecture`. Shared test infrastructure lives in `com.theworld.testing`.
- Package-private helpers are fixtures, not tests. They live in `src/test/fixtures/java`, in the package of the code they serve, carry no suffix and declare no test methods. Examples: `SimulationClocks`, `EngineLifecycles`, `LifecycleOperation`.
- Test classes and test methods are package-private.
- Method names describe the behaviour in camel case, without a `test` prefix: `rejectsNegativeStartingTicks`, `tickRateDoesNotChangeTheSimulatedDateTime`.
- Surefire includes only `**/*Test.java` and Failsafe only `**/*IT.java`. Names such as `IT*` or `*ITCase` are not run. `TestSuiteArchitectureTest.testClassesUseARunnerSuffix` fails the build if a class with test methods has any other name.

### Source roots

Each level has its own source root ([D-073](../decisions/README.md#d-073-test-source-layout)). Every root keeps the production packages, and Maven compiles them all into `target/test-classes`, so the suffix still decides the runner and the profile. The folder must agree with it.

| Root | Java | Resources |
|---|---|---|
| `src/test/unit/` | `*Test` other than the three below | |
| `src/test/component/` | `*ComponentTest` | |
| `src/test/property/` | `*PropertyTest` | |
| `src/test/architecture/` | `*ArchitectureTest` | |
| `src/test/integration/` | `*IT` other than `*SystemIT` and `*E2EIT` | `config/*.json` for `ConfigLoaderIT` |
| `src/test/system/` | `*SystemIT` | |
| `src/test/e2e/` | `*E2EIT` | `e2e/<case>/config/simulation.json` class-path overlays |
| `src/test/fixtures/` | Every class without a test suffix | `logback-test.xml` |

- Each root holds `java/` and, when needed, `resources/`. Nothing else lives under `src/test`.
- A test of a fixture is a test: `PropertyCheckTest` lives in `unit`.
- A resource lives in the root of the level whose tests read it. A resource that several levels or the test runtime need lives in `fixtures`.
- No resource path appears in two roots. All roots share one output folder, so a duplicate would silently replace the other copy.

## Implementation standards

- **Assertions.** AssertJ only. Assert the resulting state or value, not that "something happened".
- **Exceptions.** A rule the project enforces throws a `RejectedArgumentException` or `RejectedStateException` carrying a reason from that rule's enum ([D-074](../decisions/README.md#d-074-typed-rejection-reasons)). Assert the exact type and the reason with `Rejections.assertRejected(type, reason, call)`, or with `Rejections.assertRejection(thrown, type, reason)` for a throwable already caught. Do not assert message text, except in each enum's catalogue test, which pins every reason's kind and message, and where the message is a user-facing contract, such as the configuration errors that `Main` logs, which are asserted exactly. A throwable that the code propagates unchanged is asserted by identity, with `isSameAs`. A JDK exception, such as `ArithmeticException` from `Math.multiplyExact` or `UnsupportedOperationException` from an unmodifiable list, is asserted by type.
- **Structure.** Arrange, act and assert, separated by blank lines. One behaviour per test method. No conditional logic in example-based tests. A property may branch only to choose the expected outcome for a sample, and each branch must assert.
- **No comments.** The project's no-comments rule applies to test code. Names and table scenarios carry the intent.
- **No mocks.** Collaborators are real objects. Constructor injection ([D-064](../decisions/README.md#d-064-dependency-wiring)) keeps test doubles simple if one is ever needed.
- **No skipped tests.** `@Disabled` and assumptions that silently skip are not used. A failing test is fixed or the behaviour is re-specified.

## Determinism

| Rule | Enforcement |
|---|---|
| Simulation code never reads the wall clock | `ArchitectureTest.simulationDoesNotReadTheWallClock`: calls and method references to `System.currentTimeMillis`, `now` and `system*` on `java.time` types, `new Date()`, `new GregorianCalendar()` and `Calendar.getInstance` |
| Simulation code uses no unseeded randomness | `ArchitectureTest.simulationUsesNoUnseededRandomness`: `Math.random`, `StrictMath.random`, `ThreadLocalRandom.current`, `RandomGenerator.getDefault` and `of`, `RandomGeneratorFactory.create()`, no-argument `Random` and `SplittableRandom`, one-argument `Collections.shuffle`, `UUID.randomUUID` and any `SecureRandom` |
| Only the monotonic time adapter reads the monotonic clock | `ArchitectureTest.onlyTheSystemMonotonicTimeSourceReadsTheMonotonicClock`: in `com.theworld.simulation`, `System.nanoTime()` may be called only from the no-argument `SystemMonotonicTimeSource.nanoTime()`; `theSystemMonotonicTimeSourceReturnsSystemNanoTimeDirectly` checks that this method accesses nothing else. The adapter stays subject to the wall-clock rule above. This is a narrow infrastructure exception, not a relaxation of [NFR-DET-002](../phase-1/scope.md#non-functional-requirements). |
| Simulated time, systems and their context are independent of real-time pacing | `ArchitectureTest.simulatedTimeDoesNotDependOnRealTimePacing` (`com.theworld.simulation.time`) and `simulationSystemsAndTheirContextDoNotDependOnRealTimePacing` (`SimulationSystem` implementations and `SimulationContext`) forbid direct dependencies on `com.theworld.simulation.pacing`. They do not detect every indirect flow of a real-time value. |
| Test code uses no unseeded randomness | `TestSuiteArchitectureTest.testsUseOnlySeededRandomness`, with the same list except `SecureRandom` |
| Tests never sleep | `TestSuiteArchitectureTest.testsDoNotSleep` |
| Simulated time moves only when a test advances it | Convention: `SimulationClocks.advancedBy` and explicit `advance()` calls |
| Real time moves only when a test advances it | Convention: pacing tests use `ManualMonotonicTimeSource`, or `FaultyMonotonicTimeSource`, which is built on it. `SystemMonotonicTimeSourceIT` is the only test that reads the real monotonic clock, approved by the owner on 2026-12-25: it brackets one adapter reading between two `System.nanoTime()` readings, and its result does not depend on how much time passes |
| Out-of-process waits are bounded | `PackagedApplicationE2EIT` waits at most 30 seconds and force-destroys the process |
| Tests write only to temporary directories | End-to-end tests set `-DLOG_DIR` to a JUnit `@TempDir`; in-process tests log to the console only (`logback-test.xml`) |

### Property tests

`PropertyCheck.forAll(generator, property)` draws 1,000 samples from a `SplittableRandom` with a fixed seed, so every run checks the same inputs.

- The numeric generators `longBetween`, `intBetween` and `listOf` return each end of the range in at least one sample in eight. The other samples are offsets from either end whose magnitudes are spread evenly across the bit widths up to the range's width, so small and large values both appear. `oneOf` and `nextBoolean` are uniform.
- Ranges must satisfy `min <= max` and be at most `Long.MAX_VALUE` wide; anything else is rejected with `IllegalArgumentException`.
- Multi-value samples are records, so a failure prints every component.
- A failing sample is reported as `Property failed on sample <i> of 1000: <sample> (reproduce with -Dtheworld.property.seed=<seed>)`, with the original assertion as the cause.
- `-Dtheworld.property.seed=<n>` runs the same properties over a different sample set.
- There is no automatic shrinking. Copy a failing sample into a unit test row to keep it as a regression case.
- Calls to `forAll` are allowed only in `*PropertyTest` classes (`TestSuiteArchitectureTest.propertyChecksLiveInPropertyTests`).

### Architecture rules

| Rule | Protects |
|---|---|
| `configurationDependsOnlyOnConfigurationAndValidationTypes` | Configuration stays independent of the engine and the entry point |
| `simulationDependsOnlyOnSimulationConfigurationAndValidationTypes` | The engine does not reach into presentation or startup code ([NFR-ARCH-007](../phase-1/scope.md#non-functional-requirements)) |
| `validationDependsOnNoOtherApplicationPackage` | The rejection types stay independent of every other package ([D-074](../decisions/README.md#d-074-typed-rejection-reasons)) |
| `onlyValidationConstructsIllegalArgumentAndIllegalStateExceptions` | Every enforced rule goes through its reason, so each message exists once ([D-074](../decisions/README.md#d-074-typed-rejection-reasons)) |
| `applicationPackagesAreFreeOfCycles` | No package cycles, at the top level or inside `simulation` |
| `simulationDoesNotReadTheWallClock`, `simulationUsesNoUnseededRandomness` | Determinism ([NFR-DET](../phase-1/scope.md#non-functional-requirements)) |
| `onlyTheSystemMonotonicTimeSourceReadsTheMonotonicClock`, `theSystemMonotonicTimeSourceReturnsSystemNanoTimeDirectly`, `simulatedTimeDoesNotDependOnRealTimePacing`, `simulationSystemsAndTheirContextDoNotDependOnRealTimePacing` | Real-time pacing stays an infrastructure boundary: one adapter reads `System.nanoTime()`, and simulated time, systems and their context do not depend on `com.theworld.simulation.pacing` ([FR-TIME-004](../phase-1/scope.md#simulation-time), [D-067](../decisions/README.md#d-067-performance-metrics)) |
| `staticFieldsAreFinal` | No static mutable state |
| `noClassWritesToStandardStreams`, `noClassUsesJavaUtilLogging`, `loggersArePrivateStaticFinalAndNamedLog` | The logging conventions in [CONTRIBUTING.md](../../CONTRIBUTING.md#java-coding-standards) |
| `testClassesUseARunnerSuffix`, `propertyChecksLiveInPropertyTests`, `testsUseOnlySeededRandomness`, `testsDoNotSleep` | The test suite's own conventions |
| `theTestSourceTreeHasOnlyTheLevelRootsWithJavaAndResourcesFolders`, `everyTestClassLivesInTheRootOfItsSuffix`, `fixturesHoldNoTestClasses`, `noResourcePathIsInMoreThanOneRoot` | The test source layout ([Source roots](#source-roots)). They read the source tree from the `theworld.basedir` property that Surefire sets. |

## Fixtures

Java fixtures live in `src/test/fixtures/java`, in the package shown.

| Fixture | Location | Use |
|---|---|---|
| `SimulationClocks.advancedBy(minutesPerTick, ticksPerSecond, ticks)` | `com.theworld.simulation.time` | A clock advanced through its public API |
| `EngineLifecycles.inStatus(status)` | `com.theworld.simulation.engine` | A lifecycle driven to any status through valid operations; fails if setup does not reach it |
| `LifecycleOperation` | `com.theworld.simulation.engine` | The five lifecycle operations as values, for tables and generated sequences |
| `RecordingSimulationSystem` | `com.theworld.simulation.engine` | A `SimulationSystem` with a given identifier that records each context it receives; `receivedContexts()` returns an immutable copy of that history. An optional behaviour runs after each recording, for example to note the execution order or to throw |
| `SystemFailures.throwing(failure)`, `throwingAfter(successfulExecutions, failure)` | `com.theworld.simulation.engine` | Behaviours for `RecordingSimulationSystem` that throw the given `RuntimeException` or `Error` at once or after a number of successful executions |
| `TickExecutorFixture.running(…)`, `clockAt(…)`, `frozenScheduleOf(…)` | `com.theworld.simulation.engine` | A RUNNING lifecycle, a frozen schedule of the given systems, a clock advanced through its public API, and a `TickExecutor` over them; fails if setup does not reach the requested state |
| `FaultySimulationClock` | `com.theworld.simulation.engine` | A hand-written `SimulationClock` subclass, not a mock. `failNextReadWith(failure)` makes the next read of the tick count, elapsed minutes or minutes per tick throw once, and a second constructor argument makes `minutesPerTick()` report a different value, so tests can produce failures while a tick prepares its context. It depends on `SimulationClock` staying non-final |
| `ManualMonotonicTimeSource(initialNanos)`, `nanoTime()`, `advanceNanos(nanos)` | `com.theworld.simulation.pacing` | A `MonotonicTimeSource` whose reading changes only when a test advances it. The reading is an `AtomicLong`; advancing adds a non-negative number of nanoseconds with ordinary `long` wraparound, and a negative advance fails the test. It never reads real time |
| `FaultyMonotonicTimeSource(initialNanos)`, `nanoTime()`, `advanceNanos(nanos)`, `failNextReadWith(failure)` | `com.theworld.simulation.pacing` | A deterministic `MonotonicTimeSource` test double built on `ManualMonotonicTimeSource`, not a mock. `failNextReadWith(failure)` makes the next read throw the given `RuntimeException` or `Error` once, without consuming a reading; arming a second failure before the first is thrown, or passing another kind of throwable, fails the test. It never reads real time |
| `Rejections.assertRejected(type, reason, call)`, `assertRejection(thrown, type, reason)` | `com.theworld.testing` | Asserts that a rejection is exactly the given `RejectedArgumentException` or `RejectedStateException` type and carries the given reason ([D-074](../decisions/README.md#d-074-typed-rejection-reasons)) |
| Configuration files | `src/test/integration/resources/config/<case>.json` | One file per case, named after it, for example `null-minutes-per-tick.json` |
| End-to-end class-path overlays | `src/test/e2e/resources/e2e/<case>/config/simulation.json` | Placed before the jar on the class path to replace the bundled configuration |
| Test logging | `src/test/fixtures/resources/logback-test.xml` | Console only, so tests never write to `logs/` |

## Change-impact assessment

Before finishing a change, find its row and add or update the tests it requires. "Required" means the change is incomplete without them. "Recommended" means add them unless they would duplicate existing coverage. Categories not listed are not applicable. Every change also runs `./mvnw -B verify`.

The fourteen categories are: unit, component, property, state-transition, regression, architecture, integration, system, end-to-end, concurrency, scenario, determinism, performance and mutation.

| Change | Required | Recommended |
|---|---|---|
| Value record or validation rule | Unit: every accepted boundary and every rejected rule | Property, mutation |
| Arithmetic, conversion or overflow handling | Unit at the boundaries, property over the full range | Mutation |
| Lifecycle or other state machine | State-transition: the full matrix, valid and invalid operations | Property over operation sequences |
| Collaboration between classes of one concern | Component | Property |
| New package, or a new dependency between packages | Architecture: add or adjust a rule | |
| Configuration format or loading | Unit for validation, integration for resource loading and binding | End-to-end, if startup behaviour changes |
| Startup, logging or exit status | System for in-process behaviour, end-to-end for the exit status and output | |
| Packaging, dependencies or build plugins | End-to-end (`bundlesNoTestOnlyClasses`, startup) | |
| Bug fix | Regression at the lowest level that reproduces it | Mutation |
| Refactor with no behaviour change | Existing tests pass unchanged | Mutation |
| Threads, queues or pacing (tasks 1.3.7 to 1.3.10) | Concurrency, waiting on observable conditions | Determinism |
| Randomness or seeded generation (task 1.3.12, milestone 1.5) | Determinism: same seed, same result | Statistical, property |
| A simulation system (milestone 1.4 onwards) | Unit, scenario, invariant checks for the INV items it touches | Determinism, property |
| Performance-sensitive code (milestone 1.19) | Performance benchmark, once OQ-025 is resolved | |

## Coverage and mutation

| Measure | Before the refactor | After the refactor | Gate |
|---|---|---|---|
| Tests | 173 (Surefire only) | 204 (187 Surefire, 17 Failsafe) | Every required category runs at least one test in CI |
| Line coverage | 97.4% (150 of 154) | 97.5% (155 of 159) | At least 95%, on every `verify` |
| Branch coverage | 100% (73 of 73) | 100% (75 of 75) | At least 95%, on every `verify` |
| Mutation score, `com.theworld.config` and `com.theworld.simulation` | 97% (88 of 91 mutants killed) | 100% (93 of 93 mutants killed) | `mutation.threshold` in `pom.xml`, currently 100%, under `-Pmutation`, `-Pfull` and the weekly workflow |

The figures were measured on 2026-12-25 with JaCoCo and PIT, before and after the refactor, using the same PIT configuration. The three mutants that survived before were removed validation calls in the `SimulationContext` constructor; the two extra mutants after come from the new `SimulationClock` constructor. Coverage is measured in Surefire and Failsafe JVMs only. The 4 uncovered lines are `Main`'s `System.exit(1)` path, which only `PackagedApplicationE2EIT` exercises, in a separate JVM.

- No class is excluded from coverage.
- PIT mutates only `com.theworld.config`, `com.theworld.simulation` and `com.theworld.validation`. `Main` is left out because its behaviour is observable only through the packaged jar, and PIT does not run `*E2EIT` or `*ArchitectureTest` classes.
- The threshold is the measured score rounded down to the nearest 5, so every mutant must be killed today. A surviving mutant is killed with a new test. If one is equivalent, meaning no test could ever detect it, excluding it or lowering the threshold needs an owner decision recorded here.

**PROPOSED** long-term targets: keep line and branch coverage at or above 95%, and keep `mutation.threshold` at the measured score rounded down to the nearest 5, never lowering it without a recorded reason.

## CI gates

| Workflow | Trigger | Runs | Fails when |
|---|---|---|---|
| `ci.yml` | Push to `main`, pull request, manual | `./mvnw -B -V verify`, then `summarize_tests.py`, then uploads the Surefire, Failsafe and JaCoCo reports for 14 days | Any build check or test fails, coverage is under the gate, or a required category ran no tests |
| `mutation.yml` | Mondays at 03:00 UTC, manual | `./mvnw -B -V verify -Pmutation`, then uploads `target/pit-reports/` for 14 days | The mutation score is under `mutation.threshold` |

Mutation testing stays out of `ci.yml` so pull-request feedback stays fast. Both workflows have read-only permissions and cancel superseded runs.

## Commands

Run from the repository root. On Windows, use `mvnw.cmd`. Counts are the per-level totals of CI run 51904617833, which ran `./mvnw -B -V verify` on `dd74778`. Each category profile was also run locally on `dd74778` on 2026-12-26 and ran the count shown.

| Command | Runs | Tests |
|---|---|---|
| `./mvnw -B verify` | Everything CI runs: enforcer, compilation, every Surefire and Failsafe level, packaging and the coverage gate | 671 + 28 |
| `./mvnw -B test` | Surefire levels only, without packaging | 671 |
| `./mvnw -B test -Punit` | Unit tests | 537 |
| `./mvnw -B test -Pcomponent` | Component tests | 72 |
| `./mvnw -B test -Pproperty` | Property tests | 39 |
| `./mvnw -B test -Parchitecture` | Architecture tests | 23 |
| `./mvnw -B verify -Pintegration` | Integration tests, after packaging | 24 |
| `./mvnw -B verify -Psystem` | System tests, after packaging | 1 |
| `./mvnw -B verify -Pe2e` | End-to-end tests against the packaged jar | 3 |
| `./mvnw -B verify -Pmutation` | PIT only. Maven must run on JDK 25. | Mutation report in `target/pit-reports/` |
| `./mvnw -B verify -Pfull` | Everything in `verify`, then PIT. Maven must run on JDK 25. | 671 + 28, then mutation |
| `./mvnw -B test -Dtest=SimulationClockTest` | One Surefire class | |
| `./mvnw -B test -Dtest=SimulationCalendarPropertyTest -Dtheworld.property.seed=42` | Property tests over another sample set | |

The category profiles turn off the coverage gate, because a single category cannot reach the bundle-wide threshold. Each test class runs in exactly one category profile, and together the seven profiles run the same 699 tests as `verify`.

## Troubleshooting

| Symptom | Cause and fix |
|---|---|
| `No JDK 25 toolchain found` | Maven compiles and tests on a JDK 25 found through `maven-toolchains-plugin`. Install a JDK 25 or register one in `~/.m2/toolchains.xml`. |
| `-Pmutation` or `-Pfull` fails with "PIT runs its worker JVMs on the JDK that runs Maven" | PIT ignores toolchains. Run Maven itself on JDK 25, for example `JAVA_HOME=<jdk-25> ./mvnw -B verify -Pmutation`. |
| PIT fails with `SocketException: Operation not permitted` | PIT talks to its worker JVMs over a local socket, which some sandboxes block. Run it in an unrestricted terminal or in CI. |
| The build fails with "No tests to run" | `failIfNoTests` is on. The class name does not match its runner's include pattern; check the suffix. |
| `Property failed on sample …` | Rerun with the printed `-Dtheworld.property.seed`, then copy the sample into a unit test row before fixing. |
| `theworld.jar` is not set when an `*E2EIT` runs from an IDE | End-to-end tests need the packaged jar. Run them through Maven, or run `./mvnw -B package` and pass `-Dtheworld.jar=target/theworld-1.0-SNAPSHOT.jar`. |
| Old classes still appear in `target/surefire-reports` | Reports from renamed classes stay until `target/` is deleted. |

## Deferred capabilities

| Capability | Status | Brought in by |
|---|---|---|
| Mockito | DEFERRED | The first collaborator that cannot be built for real. None exists. |
| Awaitility | DEFERRED | Concurrency tests in task 1.3.7, if latches and snapshots are not enough |
| JCStress | DEFERRED | Lock-free structures in tasks 1.3.8 and 1.3.9 ([D-048](../decisions/README.md#d-048-thread-coordination)), if any are built |
| JMH or another benchmark tool | DEFERRED | [OQ-025](../phase-1/scope.md#open-questions), milestone 1.19 |
| Testcontainers | DEFERRED | Nothing to containerize: Phase 1 has no database ([NFR-TECH-002](../phase-1/scope.md#non-functional-requirements)) |
| Scenario fixtures | DEFERRED | Milestones 1.4 (world) and 1.7 (humans) |
| Determinism and replay tests | DEFERRED | Task 1.3.14 ([D-061](../decisions/README.md#d-061-determinism-scope)) |
| Statistical tests | DEFERRED | Task 1.3.12 ([D-060](../decisions/README.md#d-060-random-source)) |
| Invariant checks after every tick | DEFERRED | Each system that touches an INV item, from milestone 1.4 |
| Save and load round-trip tests | DEFERRED | Milestone 1.17 ([INV-008](../phase-1/scope.md#state-invariants)) |
| CLI end-to-end tests | DEFERRED | Task 1.3.13 |

## Definition of done

A change is done, as far as testing goes, when all of these hold:

- The tests its [change-impact row](#change-impact-assessment) requires exist, and were seen failing without the change.
- A bug fix includes a regression test.
- `./mvnw -B verify` passes locally, and the CI run for the commit succeeds.
- No test is skipped, disabled, sleeping or unseeded.
- For changes to configuration or simulation logic, `./mvnw -B verify -Pmutation` leaves no new surviving mutant without a recorded reason.
- The documentation affected by the change is updated through the documentation synchronization steps of the [development workflow](../../CONTRIBUTING.md#development-workflow).
