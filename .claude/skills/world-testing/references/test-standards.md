# Test standards

How tests in this repository are written. The rules are canonical in the [testing strategy](../../../../docs/testing/testing-strategy.md#implementation-standards); this file shows the patterns.

## Checklist

- [ ] The class is package-private, its name has the right suffix, and it lives in the source root of that suffix (`src/test/<level>/java`), in the package of the code under test.
- [ ] New helpers live in `src/test/fixtures/java`, and new resources in the `resources` folder of the level that reads them, at a path no other root uses.
- [ ] Each method is package-private, tests one behaviour, and is named after it: `rejectsNegativeStartingTicks`, not `testClock2`.
- [ ] Arrange, act and assert are separated by blank lines.
- [ ] Every assertion is AssertJ. No JUnit `Assertions`, no Hamcrest.
- [ ] Every project exception asserts its exact type and its reason with `Rejections`. Message text appears only in the enum catalogue tests and for user-facing messages.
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

A rule the project enforces throws a `RejectedArgumentException` or `RejectedStateException` carrying a reason from that rule's enum (D-074). Assert the exact type and the reason with the `Rejections` fixture, not the message text:

```java
assertRejected(RejectedArgumentException.class, SystemScheduleRejection.DUPLICATE_IDENTIFIER,
        () -> schedule.register(duplicate));
```

For a throwable already caught, use `assertRejection(thrown, RejectedStateException.class, TickPacerRejection.TICK_NOT_DUE)`. A table of rejections has a reason column of the enum type; `@CsvSource` rows hold the constant name.

Message text is asserted in two places only. Each enum's catalogue test, `<Enum>Test` in the enum's package, pins every reason's kind and exact message. Where users see the message, such as the configuration errors that `Main` logs, the exact text is asserted too:

```java
assertRejection(thrown, RejectedArgumentException.class, ConfigLoaderRejection.RESOURCE_NOT_FOUND);
assertThat(thrown).hasMessage("Configuration resource not found: config/does-not-exist.json");
```

A throwable that the code propagates unchanged is asserted by identity, as in `assertThat(thrown).isSameAs(failure)`. A JDK exception, such as `ArithmeticException` from `Math.multiplyExact` or `UnsupportedOperationException` from an unmodifiable list, is asserted by type.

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
| A rejection's exact type and reason | `Rejections.assertRejected(type, reason, call)` or `assertRejection(thrown, type, reason)` |
| A real-time reading that a test controls | `ManualMonotonicTimeSource(initialNanos)`, advanced with `advanceNanos(nanos)` |
| A lifecycle in a given status | `EngineLifecycles.inStatus(status)` |
| Lifecycle operations as data | `LifecycleOperation` |
| A configuration file | `src/test/integration/resources/config/<case>.json`, one per case |
| Replacing the bundled configuration in an end-to-end test | `src/test/e2e/resources/e2e/<case>/config/simulation.json`, first on the class path |

A new fixture lives in `src/test/fixtures/java`, in the package of the tests that use it, is package-private, has no test methods, and asserts that its own setup succeeded.
