---
paths:
  - "src/main/**"
  - "src/test/**"
  - "pom.xml"
---

# Testing conventions

These apply whenever you read or change production code, tests or the build. The canonical rules are in [docs/testing/testing-strategy.md](../../docs/testing/testing-strategy.md); the procedure is the `world-testing` skill.

- The class suffix decides the runner: `*Test`, `*ComponentTest`, `*PropertyTest` and `*ArchitectureTest` run on Surefire; `*IT`, `*SystemIT` and `*E2EIT` run on Failsafe after packaging. Any other name fails the build.
- Tests mirror the production package, in the source root of their level: `src/test/<level>/java`, where the level matches the suffix. Helpers that are not tests live in `src/test/fixtures/java`, and resources in the `resources` folder of the level that reads them (D-073). Test classes and methods are package-private and named after the behaviour.
- AssertJ only. For every exception the code under test throws, assert the type and the stable rule statement with `withMessageStartingWith`, even when only one rule could reject the input. Assert the exact message with `withMessage` for user-facing errors.
- No comments in Java main or test code.
- No `Thread.sleep`, no wall clock and no unseeded randomness in tests or simulation code. ArchUnit enforces the bans on sleeps and unseeded randomness in tests, and on the wall clock and unseeded randomness in simulation code. Advance simulated time explicitly.
- The monotonic clock (`System.nanoTime()`) is separate from the wall clock. In simulation code only `SystemMonotonicTimeSource.nanoTime()` may read it, and simulated time, systems and `SimulationContext` must not depend on `com.theworld.simulation.pacing`. Tests control real time with `ManualMonotonicTimeSource`; `SystemMonotonicTimeSourceIT` is the only test allowed to read the real monotonic clock.
- Property tests use `PropertyCheck.forAll` in `*PropertyTest` classes, with bounded generators and a fixed seed.
- A changed production behaviour needs a test that fails without it; a bug fix starts with a failing regression test.
- Never lower the JaCoCo gate (95% line and branch), the `mutation.threshold`, or any enforcer rule, and never exclude a class, to get a build through.
