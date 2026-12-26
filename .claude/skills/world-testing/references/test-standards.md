# Test standards

How tests in this repository are written. The rules are canonical in the [testing strategy](../../../../docs/testing/testing-strategy.md#implementation-standards); this file shows the patterns.

## Checklist

- [ ] The class is package-private, its name has the right suffix, and it lives in the source root of that suffix (`src/test/<level>/java`), in the package of the code under test.
- [ ] New helpers live in `src/test/fixtures/java`, and new resources in the `resources` folder of the level that reads them, at a path no other root uses.
- [ ] Each method is package-private, tests one behaviour, and is named after it: `rejectsNegativeStartingTicks`, not `testClock2`.
- [ ] Arrange, act and assert are separated by blank lines.
- [ ] Every assertion is AssertJ. No JUnit `Assertions`, no Hamcrest.
- [ ] Every expected exception asserts its type and its stable rule statement with `withMessageStartingWith`, or its exact message with `withMessage` when the message is user-facing.
- [ ] No comments in the Java source.
- [ ] No `Thread.sleep`, no wall clock, no unseeded randomness, no `@Disabled`. Real time comes from `ManualMonotonicTimeSource`; only `SystemMonotonicTimeSourceIT` reads the real monotonic clock.
- [ ] Fixtures are reused before new ones are written.

## Parameterized tables

Every row needs a readable name in the report. When the values alone do not explain the case, put a `scenario` column first and use `name = "{0}"`:

```java
@ParameterizedTest(name = "{0}")
@CsvSource({
        "initial context,  0, 0,  10",
        "single tick,      1, 10, 10"
})
void acceptsConsistentContext(String scenario, long completedTicks, long elapsedMinutes, int minutesPerTick) {
```

When the values explain themselves, build the name from the arguments instead, as in `@ParameterizedTest(name = "{0} -> {1}: {2}")` for the transition matrix.

Use `@EnumSource` to cover every constant, and `@MethodSource` for typed values such as classes or lists.

## Exceptions

For every exception the code under test throws, assert both the type and the stable rule statement at the start of the message, even when only one rule could reject the input. Never assert interpolated values.

```java
assertThatIllegalArgumentException()
        .isThrownBy(() -> new SimulationClock(config, -1))
        .withMessageStartingWith("completedTicks must not be negative");
```

When users see the message, such as configuration errors that `Main` logs, assert the exact message:

```java
.withMessage("Configuration resource not found: config/does-not-exist.json");
```

A throwable that the code propagates unchanged is asserted by identity, as in `assertThat(thrown).isSameAs(failure)`. A JDK exception that carries no message defined by the project, such as `UnsupportedOperationException` from an unmodifiable list, is asserted by type.

When a failed operation must leave state unchanged, assert the state after the exception too.

## Property tests

```java
@Test
void conversionRoundTripsToElapsedMinutes() {
    forAll(samples -> samples.longBetween(0, Long.MAX_VALUE), elapsedMinutes ->
            assertThat(toElapsedMinutes(SimulationCalendar.fromElapsedMinutes(elapsedMinutes)))
                    .isEqualTo(elapsedMinutes));
}
```

- Use `PropertyCheck.forAll` only in `*PropertyTest` classes.
- Bound the generators to the valid domain instead of filtering samples afterwards.
- Combine several values into a private record, so a failure prints all of them.
- A property states a law, such as a round trip, an ordering, a conservation rule or "no change on rejection". It does not repeat a single example.

## Fixtures

| Need | Use |
|---|---|
| A clock after N ticks | `SimulationClocks.advancedBy(minutesPerTick, ticksPerSecond, ticks)` |
| A real-time reading that a test controls | `ManualMonotonicTimeSource(initialNanos)`, advanced with `advanceNanos(nanos)` |
| A lifecycle in a given status | `EngineLifecycles.inStatus(status)` |
| Lifecycle operations as data | `LifecycleOperation` |
| A configuration file | `src/test/integration/resources/config/<case>.json`, one per case |
| Replacing the bundled configuration in an end-to-end test | `src/test/e2e/resources/e2e/<case>/config/simulation.json`, first on the class path |

A new fixture lives in `src/test/fixtures/java`, in the package of the tests that use it, is package-private, has no test methods, and asserts that its own setup succeeded.
