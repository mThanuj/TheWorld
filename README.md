# The World

[![CI](https://github.com/mThanuj/TheWorld/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/mThanuj/TheWorld/actions/workflows/ci.yml)

The World is a long-term civilization simulation and geopolitical strategy game. Humans, communities, economies, settlements and, eventually, nations develop through autonomous simulation. The player shapes civilization through strategic influence instead of controlling individual humans.

> **Current status:** Phase 1, Milestone 1.3 (Core simulation engine), Task 1.3.7 (Dedicated simulation thread and pacing). Milestone 1.2 (Project initialization) and tasks 1.3.1 to 1.3.6 are complete.
> The project supports synchronous execution of individual simulation ticks, but it does not yet have an operational threaded simulation engine. The clock, calendar, lifecycle, context, system abstraction, system schedule, tick executor, the monotonic time source and the fixed-rate pacing arithmetic exist as tested building blocks, and a `SimulationEngine` can be constructed that owns them, registers systems and can be started, where startup only moves it to RUNNING and freezes its schedule; there is no simulation thread, tick loop, pacing wait, shutdown or command processing. Running the application today loads and validates the simulation configuration, logs it, and exits.
> Progress is tracked in the [roadmap](docs/roadmap.md).

Status labels used in this repository (CONFIRMED, IMPLEMENTED, VERIFIED, PROPOSED, DEFERRED, OPEN, TBD) are defined in [CONTRIBUTING.md](CONTRIBUTING.md#documentation-status-labels).

## Vision summary

- Every human is an individual autonomous agent with their own needs, attributes and decisions.
- The player steers civilization indirectly, through priorities and incentives, without micromanaging individuals.
- Settlements, occupations and economies emerge from interactions between agents, resources, the environment and social structures.
- The long-term ambition is a world that progresses from primitive human civilization towards complex societies, national economies and geopolitical competition.
- The simulation engine stays independent of its presentation layer.

Read the full [vision](docs/vision.md).

## Current capabilities

### Implemented

| Capability | Details | Evidence |
|---|---|---|
| Build tooling | Maven through the Maven Wrapper. The JDK 25 toolchain is selected automatically. Every plugin version is pinned. Enforcer rules check the Maven version, plugin versions and dependency versions. Compiler warnings (`-Xlint:all`) fail the build. | VERIFIED by CI |
| Runnable jar | `./mvnw verify` produces a self-contained `target/theworld-1.0-SNAPSHOT.jar` whose entry point is `com.theworld.Main`. | IMPLEMENTED; packaging VERIFIED by CI |
| Simulation configuration | `config/simulation.json` is bound to a validated `SimulationConfig` (`minutesPerTick`, `ticksPerSecond`). Missing, unknown, null, non-numeric, fractional and non-positive values are rejected, as are trailing content and a top-level `null`. On invalid configuration the application logs the error and exits with status 1. | VERIFIED by `SimulationConfigTest`, `ConfigLoaderIT` and `PackagedApplicationE2EIT` (exit status 1) |
| Logging | SLF4J with Logback, writing to the console and to a rolling file at `logs/theworld.log`. The format is plain text. | VERIFIED by `ApplicationStartupSystemIT` and `PackagedApplicationE2EIT` (startup log line on the console and in the file) |
| Simulation time | `SimulationClock` counts completed ticks in a `long` with checked arithmetic, and `SimulationCalendar` converts elapsed minutes into an immutable `SimulationDateTime` on a 360-day calendar. No tick loop drives them yet. See the [architecture](docs/architecture.md#simulation-time-lifecycle-and-context). | VERIFIED by `SimulationClockTest`, `SimulationCalendarTest`, `SimulationDateTimeTest`, `SimulationTimeComponentTest`, `SimulationClockPropertyTest` and `SimulationCalendarPropertyTest` in CI |
| Engine lifecycle | `EngineStatus` and `EngineLifecycle` model READY, RUNNING, PAUSED, STOPPED and FAILED, and reject invalid operations without changing state. `SimulationEngine` owns a lifecycle and reports its status, and its `start()` moves it from READY to RUNNING; the engine exposes no other lifecycle operation yet. | VERIFIED by `EngineStatusTest`, `EngineLifecycleTest` and `EngineLifecyclePropertyTest` in CI |
| Simulation context and systems | `SimulationContext`, the validated immutable record that simulation systems receive; `SimulationSystem`, the interface they implement; and `SystemSchedule`, which registers systems in order, validates their identifiers, rejects duplicates and can be frozen against further registration. `SimulationEngine.start()` freezes the schedule. | `SimulationContext` VERIFIED by `SimulationContextTest` and `SimulationContextPropertyTest`, and `SystemSchedule` by `SystemScheduleTest` and `SystemSchedulePropertyTest`, in CI. `SimulationSystemComponentTest` shows a test system implementing the interface and receiving a context. |
| Synchronous tick execution | `TickExecutor` executes one tick on the calling thread: with the lifecycle RUNNING and the schedule frozen, it runs every system once in registration order with one shared `SimulationContext` from before the advance, then advances the clock by one tick. A `RuntimeException` or `Error` during the tick moves the lifecycle to FAILED and is rethrown, without advancing the clock. No tick loop, simulation thread, pacing wait, command processing or snapshot uses it yet. See the [engine specification](docs/phase-1/systems/core-simulation-engine.md#synchronous-tick-execution). | VERIFIED by `TickExecutorTest`, `TickExecutorComponentTest`, `TickExecutorPropertyTest` and `TickExecutorClockOverflowComponentTest` in CI |
| Monotonic time source | `MonotonicTimeSource` supplies real elapsed time in nanoseconds for tick pacing, separately from simulated time, and `SystemMonotonicTimeSource` returns `System.nanoTime()`. `TickPacer` reads a `MonotonicTimeSource`, and `SimulationEngine` passes its time source to its pacer without reading it. Architecture rules allow `System.nanoTime()` only in that adapter, and keep simulated time, systems and `SimulationContext` independent of the `pacing` package. See the [architecture](docs/architecture.md#simulation-time-lifecycle-and-context). | VERIFIED by `SystemMonotonicTimeSourceIT` and `ArchitectureTest` in CI |
| Fixed-rate pacing arithmetic | `TickPacer` computes the period from ticks per second, in whole nanoseconds with a 1 ns minimum, and tracks each tick's deadline, the remaining wait and overruns on a `MonotonicTimeSource`. Each deadline is one period after the tick's actual start, so overruns and late starts carry no timing debt. It does not wait, run ticks, create threads or touch simulated time, belongs to one thread and is not thread-safe. Nothing drives it yet. See the [engine specification](docs/phase-1/systems/core-simulation-engine.md#fixed-rate-pacing-arithmetic). | VERIFIED by `TickPacerTest` and `TickPacerPropertyTest` in CI. Mutation testing has a local result only. |
| Engine construction | `SimulationEngine` receives the validated configuration and a monotonic time source, and creates and owns its lifecycle, clock, schedule, tick executor and pacer. A new engine is READY and does not read the time source; `registerSystem` registers systems under the schedule's rules without running them. A missing configuration or time source is rejected by the clock or the pacer. The engine cannot be run, stopped or shut down yet, and `Main` does not create one. See the [engine specification](docs/phase-1/systems/core-simulation-engine.md#engine-construction). | VERIFIED by `SimulationEngineTest`, `SimulationEngineComponentTest` and `SimulationEnginePropertyTest` in CI. Mutation testing has a local result only. |
| Engine startup | `SimulationEngine.start()` moves a READY engine to RUNNING and permanently freezes its schedule, on the calling thread. A repeated start is rejected with `CANNOT_START`, and every later registration with `FROZEN`. `start()`, `status()` and `registerSystem` share one lock and release it in a `finally` block, so concurrent starts have exactly one success and startup never overlaps a registration. Startup performs only this transition and the freeze: there is no simulation thread or initialization handshake yet. See the [engine specification](docs/phase-1/systems/core-simulation-engine.md#startup). | VERIFIED by `SimulationEngineComponentTest` and `SimulationEngineStartupIT` in CI. Mutation testing has a local result only. |
| Typed rejection reasons | Every rule the code enforces throws a `RejectedArgumentException` or `RejectedStateException`, subtypes of `IllegalArgumentException` and `IllegalStateException`, carrying a reason from its class's enum, which holds the message once (D-074). Tests assert the type and the reason through the `Rejections` fixture, and one catalogue test per enum pins every message. See the [architecture](docs/architecture.md#rejections). | VERIFIED by `RejectionReasonTest`, the ten catalogue tests and `ArchitectureTest` in CI. Mutation testing has a local result only. |
| Automated tests | Seven test levels named by class suffix: unit, component, property and architecture tests on Maven Surefire; integration, system and end-to-end tests on Maven Failsafe. AssertJ assertions, seeded property tests, ArchUnit rules, a JaCoCo coverage gate on every build and PIT mutation testing in a profile. See the [testing strategy](docs/testing/testing-strategy.md). | VERIFIED by CI, including the coverage gate. Mutation testing has local results only. |
| Continuous integration | GitHub Actions runs `./mvnw -B -V verify` on Temurin JDK 25 for pushes to `main`, pull requests and manual runs, then summarizes the tests by category and uploads the test and coverage reports. A weekly workflow runs mutation testing. | `verify`, the summary and the report upload VERIFIED by a successful run; the mutation workflow is pending its first run |

### Planned for Phase 1

None of the following is operational yet. The authoritative requirements are in the [Phase 1 scope](docs/phase-1/scope.md).

- A fixed-tick simulation engine on a dedicated thread, with start, pause, resume, stop and manual stepping.
- Seeded procedural generation of a hexagonal world with terrain, resources and a dynamic environment.
- Individual humans with biological needs, health, inventories and Utility AI decision-making.
- Duration-based actions and A* pathfinding.
- Renewable and non-renewable resources, recipe-based production and shelter construction.
- Emergent settlements, a barter economy and occupational specialization.
- Aging, reproduction and mortality.
- Indirect player influence and inspection through a CLI.
- Save and restore as local JSON files.
- Structured logging, events, metrics and AI decision inspection.

## Technology stack

`pom.xml`, `.mvn/wrapper/maven-wrapper.properties` and `.github/workflows/` are the source of truth for versions.

| Area | Technology | Version |
|---|---|---|
| Language | Java | 25 (LTS) |
| Build | Apache Maven through the Maven Wrapper | Maven 3.9.11, wrapper 3.3.4 |
| JSON | Jackson Databind (`tools.jackson.core`) | 3.3.1 |
| Logging API | SLF4J | 2.0.19 |
| Logging backend | Logback Classic | 1.6.10 |
| Testing | JUnit Jupiter | 6.1.3 |
| Test runners | Maven Surefire and Maven Failsafe | 3.7.0 |
| Test assertions | AssertJ | 3.27.7 |
| Architecture tests | ArchUnit | 1.5.1 |
| Coverage | JaCoCo | 0.8.16 |
| Mutation testing | PIT (`pitest-maven`) with `pitest-junit5-plugin` | 1.31.1, 1.2.3 |
| CI | GitHub Actions with `actions/checkout`, `actions/setup-java` (Eclipse Temurin) and `actions/upload-artifact` | v7, v6, v7, JDK 25 |

## Prerequisites

- **JDK 25.** CI uses Eclipse Temurin 25. Maven compiles and tests on a JDK 25 selected by `maven-toolchains-plugin`. That is the JDK running Maven if it is version 25, or otherwise a JDK 25 the plugin discovers on the machine. Running the jar requires a Java 25 runtime.
- **Internet access for the first build.** The wrapper downloads Maven 3.9.11 and the project dependencies.
- No separate Maven installation is needed.

## Build, test and run

Run these commands from the repository root. On Windows, use `mvnw.cmd` instead of `./mvnw`.

Full build, identical to CI. It runs enforcer checks, compilation, the Surefire tests, packaging, the Failsafe tests and the coverage gate:

```sh
./mvnw -B verify
```

Surefire tests only, or a single test class:

```sh
./mvnw test
./mvnw test -Dtest=SimulationClockTest
```

Each test level also has its own profile, such as `./mvnw -B test -Punit` or `./mvnw -B verify -Pe2e`. Every command, including mutation testing, is listed in the [testing strategy](docs/testing/testing-strategy.md#commands).

Run the packaged application:

```sh
java -jar target/theworld-1.0-SNAPSHOT.jar
```

It logs one line and exits with status 0:

```text
HH:mm:ss.SSS INFO  [main] com.theworld.Main - Simulation configuration loaded: minutesPerTick=10, ticksPerSecond=1
```

Logs are written to `logs/theworld.log` under the working directory. To use another directory, pass `-DLOG_DIR`:

```sh
java -DLOG_DIR=/path/to/logs -jar target/theworld-1.0-SNAPSHOT.jar
```

The configuration file is packaged inside the jar. To change it, edit `src/main/resources/config/simulation.json` and rebuild. Loading configuration from outside the jar is an [open question](docs/phase-1/scope.md#open-questions) (OQ-026).

## Documentation

| Document | Contents |
|---|---|
| [Vision](docs/vision.md) | Long-term vision and non-goals |
| [Phase 1 scope](docs/phase-1/scope.md) | Authoritative Phase 1 requirements, invariants, acceptance criteria and open questions |
| [Testing strategy](docs/testing/testing-strategy.md) | Test levels, techniques, tooling, conventions, quality gates and commands |
| [Architecture](docs/architecture.md) | Implemented and planned technical architecture and architectural constraints |
| [Roadmap](docs/roadmap.md) | Milestones, current task and progress |
| [Decision register](docs/decisions/README.md) | Confirmed decisions D-001 to D-074 |
| [Contributing](CONTRIBUTING.md) | Development workflow, standards and conventions |

## Repository structure

```text
TheWorld/
├── .claude/                          Claude Code project knowledge
│   ├── rules/testing.md              Testing rules loaded for test and build files
│   └── skills/                       world-docs and world-testing skills
├── .github/
│   ├── workflows/ci.yml              Build and test workflow
│   ├── workflows/mutation.yml        Weekly mutation testing workflow
│   └── scripts/summarize_tests.py    Test summary by category for CI
├── .mvn/wrapper/                     Maven Wrapper configuration
├── docs/                             Project documentation
│   ├── vision.md
│   ├── architecture.md
│   ├── roadmap.md
│   ├── phase-1/scope.md
│   ├── phase-1/systems/core-simulation-engine.md
│   ├── phase-1/milestones/1.3-core-simulation-engine.md
│   ├── testing/testing-strategy.md
│   └── decisions/README.md
├── src/
│   ├── main/
│   │   ├── java/com/theworld/
│   │   │   ├── Main.java             Application entry point
│   │   │   ├── config/               Configuration loading and validation
│   │   │   ├── simulation/           Simulation time (time/); the engine, its lifecycle, context, system abstraction, schedule and tick executor (engine/); real-time pacing: monotonic time source and pacing arithmetic (pacing/)
│   │   │   └── validation/           Rejection kinds, reasons and exceptions (D-074)
│   │   └── resources/
│   │       ├── config/simulation.json  Default simulation configuration
│   │       └── logback.xml           Runtime logging configuration
│   └── test/                         One source root per test level (D-073), each with java/ and resources/
│       ├── unit/                     *Test
│       ├── component/                *ComponentTest
│       ├── property/                 *PropertyTest
│       ├── architecture/             *ArchitectureTest: ArchUnit rules
│       ├── integration/              *IT, with the configuration test files
│       ├── system/                   *SystemIT
│       ├── e2e/                      *E2EIT, with the class-path overlays
│       └── fixtures/                 Fakes, fixtures, PropertyCheck and test logging configuration
├── CLAUDE.md                         Mandatory rules for Claude Code sessions
├── CONTRIBUTING.md
├── README.md
├── mvnw, mvnw.cmd                    Maven Wrapper scripts
└── pom.xml                           Build definition
```
