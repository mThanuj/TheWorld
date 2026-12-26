# The World: instructions for Claude Code

Read these before changing anything. The repository documents are the source of truth, not conversation history or local memory.

| Need | Document |
|---|---|
| Requirements, invariants, acceptance criteria | [docs/phase-1/scope.md](docs/phase-1/scope.md) |
| Decisions | [docs/decisions/README.md](docs/decisions/README.md) |
| Current task | [docs/roadmap.md](docs/roadmap.md#current-position) |
| Testing strategy (canonical) | [docs/testing/testing-strategy.md](docs/testing/testing-strategy.md) |
| Coding, commit and documentation standards | [CONTRIBUTING.md](CONTRIBUTING.md) |
| Development workflow, including Claude's steps | [CONTRIBUTING.md](CONTRIBUTING.md#development-workflow) |

## Mandatory testing rules

1. Every behavioural change to production code gets a testing impact assessment ([change-impact assessment](docs/testing/testing-strategy.md#change-impact-assessment)).
2. Use the `world-testing` skill for writing, reviewing, running or investigating tests, and before declaring any code change complete.
3. Consult the canonical testing strategy. Where this file or the skill disagrees with it, the strategy wins.
4. New features get the tests their impact assessment requires.
5. Bug fixes get a regression test that fails before the fix.
6. Refactoring preserves the existing behavioural contracts; existing tests must pass unchanged.
7. Simulation tests are deterministic: explicit tick advancement, fixed seeds, no sleeps, no wall clock.
8. Run the required suites, at least `./mvnw -B verify`, before declaring an implementation complete.
9. Investigate every test failure to its root cause.
10. Never weaken a test, an assertion, a quality gate or production behaviour just to make the build pass.
11. Report every test that was not executed, and every deferred testing category, explicitly.
12. Never fabricate or estimate coverage, mutation scores or test counts. Report only results you observed.

## Project rules

- No comments in Java main or test source code.
- For a test-only request, do not modify production code without explaining why it is necessary.
- In the RED stage of the [development workflow](CONTRIBUTING.md#development-workflow), write tests only and implement no production code, except the base rejection reasons the TDD prompt lists: their `*Rejection` enum constants, or a new enum, and the catalogue test rows (D-074). Write no throw sites or validation logic. Report whether each new test's RED is an expected compilation failure or a behavioural failure.
- Report pre-existing defects and documentation gaps as out of scope instead of fixing them silently.

## Environment notes

- Maven compiles and tests on a JDK 25 toolchain. PIT (`-Pmutation`, `-Pfull`) needs Maven itself on JDK 25.
- In a sandboxed session, Maven may only work offline from `~/.m2` (`./mvnw -o`), and PIT cannot open its local socket. Hand such commands to the user with absolute paths and wait for the output.
