# Contributing to The World

This guide covers how to build, test, write, commit and document changes in The World. It defines the development standards and the documentation status labels used across the repository.

The canonical documents are:

- [docs/architecture.md](docs/architecture.md): architecture and architectural constraints.
- [docs/phase-1/scope.md](docs/phase-1/scope.md): Phase 1 requirements, invariants, acceptance criteria and open questions.
- [docs/testing/testing-strategy.md](docs/testing/testing-strategy.md): test levels, techniques, tooling, conventions, quality gates and commands.
- [docs/decisions/README.md](docs/decisions/README.md): the decision register.
- [docs/roadmap.md](docs/roadmap.md): milestones, tasks and status.

## Development workflow

The project follows incremental development (D-031), described in [Incremental development methodology](#incremental-development-methodology). Take each task from [docs/roadmap.md](docs/roadmap.md), check the requirements and decisions it references, and make small increments that each pass `./mvnw -B verify`.

The project owner approved this ongoing process on 2026-12-25:

1. Requirements and architecture are established with ChatGPT.
2. ChatGPT produces an implementation specification.
3. ChatGPT prepares a task-specific Claude TDD prompt.
4. Claude performs the testing impact assessment ([change-impact assessment](docs/testing/testing-strategy.md#change-impact-assessment)).
5. Claude writes the applicable tests before the production implementation.
6. The expected RED phase is established.
7. The project owner implements the production code.
8. Targeted tests and full verification (`./mvnw -B verify`) establish GREEN.
9. Refactoring preserves the behavioural contracts: the existing tests pass unchanged.
10. The required architecture, coverage and mutation gates are verified ([testing strategy](docs/testing/testing-strategy.md#coverage-and-mutation)).
11. The owner commits and pushes the implementation.
12. ChatGPT independently reviews the repository and the CI evidence.
13. After approval, ChatGPT supplies a separate Claude documentation synchronization prompt.
14. Claude updates the affected canonical documentation.
15. The documentation checks are executed (`python3 -I .claude/skills/world-docs/scripts/check_docs.py`).
16. The owner commits and pushes the documentation changes.
17. Development proceeds to the next task.

Rules for the RED stage, steps 4 to 6:

- The assignment is test-only. It adds or changes tests and test fixtures, and implements no production code, with one exception: the base rejection reasons ([D-074](docs/decisions/README.md#d-074-typed-rejection-reasons)). When the TDD prompt lists new rejection reasons, Claude adds each constant, with its kind and message, to its `*Rejection` enum, or creates a new enum in the standard shape, and adds the matching rows to the enum's catalogue test. Claude writes no throw sites and no validation logic; the owner adds those in GREEN.
- RED comes in two kinds, and the report says which one each new test shows:
  - An **expected compilation failure**: the tests use a type or member that does not exist yet, so the test sources do not compile. A task that introduces a new type may start this way.
  - A **behavioural failure**: the tests compile against the existing production code and fail on their assertions, because the behaviour is missing or wrong.

The documentation is synchronized in a separate change, after the implementation has been pushed and reviewed (steps 12 to 16).

CI runs on pushes to `main`, on pull requests and on manual dispatch. A change is complete when the CI run for its commit succeeds.

On Windows, use `mvnw.cmd` in place of `./mvnw`.

## Build verification

Run the same command that CI runs:

```sh
./mvnw -B verify
```

The build requires a JDK 25 on the machine, discovered through a Maven toolchain. The following fail the build:

| Check | What fails the build |
|---|---|
| Enforcer `requireMavenVersion` | Maven older than 3.9. The Maven Wrapper provides Maven 3.9.11. |
| Enforcer `banDuplicatePomDependencyVersions` | A dependency declared more than once with versions in the POM. |
| Enforcer `dependencyConvergence` | Transitive dependencies that resolve to different versions of the same artifact. |
| Enforcer `banDynamicVersions` | Version ranges, `LATEST`, `RELEASE` or `SNAPSHOT` dependencies. |
| Enforcer `requirePluginVersions` | A plugin without an explicit version. |
| JDK toolchain | No JDK 25 toolchain found (`maven-toolchains-plugin`, version `[25,26)`). |
| Compiler warnings | Any compiler warning. The compiler runs with `-Xlint:all` and `failOnWarning=true`. |
| Surefire tests | A failing unit, component, property or architecture test: classes named `*Test`. |
| Architecture tests | A violated ArchUnit rule, including a test class whose name has no runner suffix. |
| Failsafe tests | A failing integration, system or end-to-end test, run after packaging: classes named `*IT`. |
| Test discovery | A Surefire or Failsafe run that finds no tests (`failIfNoTests`). |
| Packaging | A failure to build the shaded jar `target/theworld-1.0-SNAPSHOT.jar`. |
| Coverage gate | JaCoCo line or branch coverage below 95% across all production classes. |

Mutation testing is not part of `verify`. It runs with `-Pmutation` and weekly in CI; see the [testing strategy commands](docs/testing/testing-strategy.md#commands).

Do not weaken these checks or skip tests to get a build through.

## Testing expectations

The [testing strategy](docs/testing/testing-strategy.md) is canonical. It defines the test levels, naming, techniques, standards, gates and commands. The state invariants and acceptance criteria are in the [Phase 1 scope](docs/phase-1/scope.md#testing-strategy). The expectations below apply to every change.

- Every behaviour change has tests that would fail without it, at the levels its [change-impact row](docs/testing/testing-strategy.md#change-impact-assessment) requires.
- A bug fix starts with a test that reproduces the bug.
- Name test classes by level. `*Test`, `*ComponentTest`, `*PropertyTest` and `*ArchitectureTest` run on Surefire; `*IT`, `*SystemIT` and `*E2EIT` run on Failsafe. Any other name fails the build.
- Use AssertJ for every assertion. Make test classes and methods package-private, and name methods after the behaviour.
- Put each test class in the source root of its level, `src/test/<level>/java`, and every helper in `src/test/fixtures/java`, both in the package of the code under test ([source roots](docs/testing/testing-strategy.md#source-roots)). Keep resource fixtures in the `resources` folder of the level that reads them, one per scenario, named after the case. Example: `src/test/integration/resources/config/null-minutes-per-tick.json`.
- Use parameterized tests for families of similar cases, and give every row a readable name (a leading `scenario` column, or a `name` pattern built from the arguments).
- Assert a rejection's exact type and its reason with `Rejections.assertRejected`, not its message text ([D-074](docs/decisions/README.md#d-074-typed-rejection-reasons)). Assert the exact message only when it is user-facing, such as a configuration error. Otherwise assert the exact resulting state. Do not assert only that something failed.
- Keep tests deterministic: fixed seeds, manual tick advancement, no sleeps and no dependence on the wall clock.
- Tests log to the console only (`src/test/fixtures/resources/logback-test.xml`) and write files only to temporary directories.

## Java coding standards

- Use the Java 25 language level. Code must compile cleanly under `-Xlint:all`.
- **No comments in Java main or test source code.** Express intent through names, types, small methods and tests. Record reasoning in commit messages and documentation. This is a project owner rule. XML build files may keep comments.
- Use records for immutable values and validate their invariants in compact constructors. `SimulationConfig` is the example.
- Prefer composition over inheritance (D-018).
- Use no global singletons and no static mutable state. Pass dependencies explicitly.
- Fail fast with clear messages.
- Log through SLF4J, with parameterized `{}` messages:
  `private static final Logger LOG = LoggerFactory.getLogger(Owner.class);`
  Do not use `System.out` or `System.err` outside CLI presentation code.
- Simulation logic must not read the wall clock or use unseeded randomness (NFR-DET-002).
- Keep configuration, simulation, persistence and presentation concerns separate (NFR-ARCH-007).
- Use the base package `com.theworld`, with subpackages by concern. Today there are `com.theworld.config`, `com.theworld.simulation.time` and `com.theworld.simulation.engine`.

## Commit conventions

Commits follow [Conventional Commits](https://www.conventionalcommits.org/), as used in the project history.

| Type | Use for |
|---|---|
| `feat` | A new capability or behaviour. |
| `fix` | A bug fix. |
| `test` | Adding or changing tests only. |
| `build` | Build configuration, dependencies and Maven Wrapper changes. |
| `ci` | CI workflow changes. |
| `chore` | Maintenance that fits no other type. |
| `docs` | Documentation changes. |

- Write the subject in the imperative mood, in lower case after the type, with no trailing period and at most about 72 characters. Example: `fix: reject a top-level JSON null simulation config`.
- Use the body to explain why, when the reason is not obvious.
- Make one logical change per commit. Every commit builds and passes its tests.

## Documentation maintenance

### Canonical locations

State each fact once, in its canonical file, and link to it from elsewhere.

| Content | Canonical file |
|---|---|
| Phase 1 requirements (FR-*, NFR-*), invariants (INV-*), acceptance criteria (AC-*), exclusions, open questions (OQ-001..OQ-033), provisional parameters | [docs/phase-1/scope.md](docs/phase-1/scope.md) |
| Testing strategy: levels, techniques, tooling, conventions, gates, commands | [docs/testing/testing-strategy.md](docs/testing/testing-strategy.md) |
| Decisions D-001..D-072 | [docs/decisions/README.md](docs/decisions/README.md) |
| Milestones, tasks, status | [docs/roadmap.md](docs/roadmap.md) |
| Architecture, architectural constraints | [docs/architecture.md](docs/architecture.md) |
| Vision | [docs/vision.md](docs/vision.md) |
| Development standards, status labels | [CONTRIBUTING.md](CONTRIBUTING.md) |
| Build, run, technology versions | [README.md](README.md) |

### Documentation status labels

| Label | Meaning |
|---|---|
| CONFIRMED | Explicitly approved requirement or decision. |
| IMPLEMENTED | Present in repository source code or build configuration. |
| VERIFIED | Supported by passing automated tests or a successful CI run. |
| PROPOSED | Recommendation awaiting approval; not binding. |
| DEFERRED | Intentionally excluded from the current phase. |
| OPEN | Unresolved question, tracked in docs/phase-1/scope.md#open-questions. |
| TBD | A value that has not been specified yet. |

Write labels in uppercase. Use bold (`**PROPOSED**`) when a label introduces a paragraph or section.

### Keeping documents current

- Record status changes in [docs/roadmap.md](docs/roadmap.md) and in the status line of [README.md](README.md).
- Record requirement changes in [docs/phase-1/scope.md](docs/phase-1/scope.md). Requirement IDs are stable and are never reused.
- Record decisions in the [decision register](docs/decisions/README.md), following its "Recording new decisions" section.
- Mark something VERIFIED only with test or CI evidence.
- Never describe planned features as operational.
- Record version changes in the technology stack in [README.md](README.md).

## Architectural constraints

The canonical list is in [docs/architecture.md](docs/architecture.md#architectural-constraints). Every change must respect it. Do not copy the list into other documents.

## Dependency management

- Give every dependency and plugin an explicit version. Pin lifecycle plugins in `pluginManagement`.
- Do not use version ranges, `LATEST`, `RELEASE` or `SNAPSHOT` dependencies.
- Keep transitive versions convergent. When they diverge, pin the agreed version. For example, `slf4j-api` 2.0.19 matches the version `logback-classic` 1.6.10 is built against.
- Add a dependency only for a concrete need. Phase 1 excludes frameworks beyond the current stack, databases and game engines (see the [architectural constraints](docs/architecture.md#architectural-constraints)). Record significant additions as decisions.
- Use the narrowest scope, such as `runtime` or `test`.
- For each new dependency group ID, add a `META-INF/MANIFEST.MF` exclusion filter in the `maven-shade-plugin` configuration, and check how the group's LICENSE and NOTICE files are handled.
- After a dependency change, run `./mvnw -B verify` and update the technology stack in [README.md](README.md).

## Incremental development methodology

The project uses incremental simulation development (D-031).

- Build one capability at a time, in [roadmap](docs/roadmap.md) order.
- Make each increment runnable or testable on its own, and keep earlier behaviour working.
- Start from the simplest model that meets the requirement. Calibrate parameters later (see the [provisional parameters](docs/phase-1/scope.md#provisional-parameters)).
- Add no speculative abstractions. Add extension points when a confirmed requirement needs them.
- Keep deferred work deferred until [docs/phase-1/scope.md](docs/phase-1/scope.md) changes.
