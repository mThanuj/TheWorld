# Simulation testing

How to test simulation code so that results never depend on timing, the machine or the run. The rules and their enforcement are canonical in the [testing strategy](../../../../docs/testing/testing-strategy.md#determinism).

## Time

- Advance ticks explicitly, with `SimulationClocks.advancedBy` or `advance()` calls. Never wait for real time to pass.
- Test calendar boundaries at the exact ticks where they occur: the epoch, the last minute of a day, a month and a year, the first tick after each, and the largest representable value.
- Test overflow by starting near the limit with the package-private `SimulationClock(config, completedTicks)` constructor, not by advancing billions of ticks.
- A rejected operation must leave the clock unchanged. Assert the state after the exception.

## State machines

- Cover the whole transition matrix as a table: every source status against every target status (`EngineStatusTest.followsTransitionMatrix`).
- For every operation from every reachable status, assert either the new status or the exception and the unchanged status (`EngineLifecycleTest`).
- Add a property over random operation sequences that checks each step against the matrix (`EngineLifecyclePropertyTest`).
- Reach a status through valid operations (`EngineLifecycles.inStatus`), never by reflection or a test-only setter.
- Where the specification is silent or ambiguous, test the implemented behaviour and report the gap as an open question. Do not change the behaviour to match a guess.

## Records with invariants

For a record that validates several rules, such as `SimulationContext`:

- One table row per rule, with the rule's reason as an `expectedReason` column of the enum type, asserted with `Rejections.assertRejected` (D-074).
- A row for each boundary of each rule, and for inputs where two rules interact, such as an overflowing product.
- Properties that build valid instances from real clock and calendar values, and invalid ones by perturbing a single field.

## Invariants

When a system touches an INV item from the [Phase 1 scope](../../../../docs/phase-1/scope.md#state-invariants), check that invariant:

- in unit tests at the boundaries that could break it, and
- after every tick of the scenario tests for that system, once scenario tests exist.

## Coming with later tasks

| Area | Approach | Source |
|---|---|---|
| Threaded engine (1.3.7 to 1.3.10) | `*IT` tests that wait on latches or published snapshots with a bounded timeout, never on sleeps | [D-071](../../../../docs/decisions/README.md#d-071-engine-testing-approach) |
| Randomness (1.3.12) | Same seed gives the same sequence. Statistical checks use fixed seeds and stated tolerances. | [D-060](../../../../docs/decisions/README.md#d-060-random-source) |
| Determinism and replay (1.3.14) | Run the same configuration, seed and commands twice, and compare snapshots and applied-command records | [D-061](../../../../docs/decisions/README.md#d-061-determinism-scope) |
| Scenarios (1.4 onwards) | A seeded world from a fixture, advanced a fixed number of ticks, with outcomes and invariants asserted | [Testing strategy](../../../../docs/testing/testing-strategy.md#techniques) |
