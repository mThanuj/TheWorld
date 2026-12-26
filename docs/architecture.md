# Architecture

This document describes the technical architecture of The World. It covers what is implemented today and the architecture planned for Phase 1. Requirements are referenced by identifier from the [Phase 1 scope](phase-1/scope.md), decisions from the [decision register](decisions/README.md), and open questions (OQ-xxx) from the [scope's open questions](phase-1/scope.md#open-questions). Status labels are defined in [CONTRIBUTING.md](../CONTRIBUTING.md#documentation-status-labels).

**Reading guide.** [Current implemented architecture](#current-implemented-architecture) describes only code and configuration that exist in the repository. Everything under [Planned Phase 1 architecture](#planned-phase-1-architecture) is not implemented. In that section, CONFIRMED marks the confirmed technical direction, and PROPOSED marks design recommendations that still need approval.

## Architectural constraints

**CONFIRMED.** These constraints apply to all Phase 1 work ([NFR-ARCH-008](phase-1/scope.md#non-functional-requirements)).

- No unnecessary frameworks.
- No premature distributed architecture.
- No database dependency during Phase 1.
- No external game engine during Phase 1.
- No extensive inheritance hierarchy.
- No direct CLI mutation of simulation state.
- No unnecessary global singletons.
- No premature parallelization.
- No premature multi-module decomposition.
- No speculative abstractions without meaningful architectural requirements.
- Keep configuration, simulation, persistence and presentation concerns separated.
- Preserve a migration path towards parallel execution and possibly ECS without implementing those systems prematurely.

## Current implemented architecture

**IMPLEMENTED.** The repository contains build, configuration, logging, test and CI infrastructure, and the first building blocks of the engine: the simulation clock and calendar, the engine lifecycle, the simulation context, the system abstraction, the system schedule, the synchronous tick executor, the monotonic time source, the fixed-rate pacing arithmetic, and the construction and synchronized startup transition of the `SimulationEngine` that owns them ([Simulation time, lifecycle and context](#simulation-time-lifecycle-and-context)), and typed rejection reasons for every rule the code enforces ([Rejections](#rejections)). It contains no operational simulation engine, and no world model, humans, CLI command processing or persistence.

### Runtime components

| Component | Responsibility |
|---|---|
| `com.theworld.Main` | Entry point. Loads the simulation configuration, logs it, and exits. |
| `com.theworld.config.ConfigLoader` | Reads a JSON resource from the classpath and binds it to `SimulationConfig` with a strict Jackson `JsonMapper`. |
| `com.theworld.config.SimulationConfig` | Immutable record (`minutesPerTick`, `ticksPerSecond`). Its compact constructor rejects non-positive values. |
| `src/main/resources/config/simulation.json` | Default configuration: `minutesPerTick` 10, `ticksPerSecond` 1. |
| `src/main/resources/logback.xml` | Logback configuration: a console appender and a rolling file appender. |

```mermaid
flowchart LR
    Main["com.theworld.Main"] --> Loader["ConfigLoader"]
    Loader -->|"classpath resource"| Json[("config/simulation.json")]
    Loader -->|"strict Jackson binding"| Config["SimulationConfig"]
    Main -->|"SLF4J API"| Logback["Logback"]
    Logback --> Console["Console"]
    Logback --> File[("logs/theworld.log")]
```

### Startup behaviour

1. `Main` creates a `ConfigLoader` and loads `config/simulation.json`.
2. If loading throws `JacksonException` or `IllegalArgumentException`, `Main` logs `Simulation config error: <message>` at ERROR and exits with status 1.
3. Otherwise `Main` logs `Simulation configuration loaded: minutesPerTick=10, ticksPerSecond=1` at INFO and returns. Nothing else runs.

`ApplicationStartupSystemIT` verifies the success path in-process. `PackagedApplicationE2EIT` runs the packaged jar and verifies both the success path and exit status 1 on invalid configuration.

### Configuration validation

**VERIFIED** by `ConfigLoaderIT` and `SimulationConfigTest`.

| Rule | Mechanism | Failure |
|---|---|---|
| Resource must exist | Explicit check | `IllegalArgumentException` |
| Document must not be a top-level `null` | Explicit check after binding | `IllegalArgumentException` |
| Unknown properties are rejected | `FAIL_ON_UNKNOWN_PROPERTIES` | `UnrecognizedPropertyException` |
| Every property is required | `FAIL_ON_MISSING_CREATOR_PROPERTIES` | `MismatchedInputException` |
| `null` values are rejected | `FAIL_ON_NULL_FOR_PRIMITIVES` | `MismatchedInputException` |
| Content after the root value is rejected | `FAIL_ON_TRAILING_TOKENS` | `MismatchedInputException` |
| Fractional numbers are rejected | `ACCEPT_FLOAT_AS_INT` disabled | `InvalidFormatException` |
| Non-numeric values are rejected | Jackson type binding | `InvalidFormatException` |
| Values must be positive | `SimulationConfig` compact constructor | `ValueInstantiationException` caused by `IllegalArgumentException` |

Known gaps ([OQ-027](phase-1/scope.md#open-questions)): numeric strings such as `"10"` are coerced to integers, and when a key appears twice the last value wins. Configuration loads only from the classpath ([OQ-026](phase-1/scope.md#open-questions)).

### Logging

SLF4J API 2.0.19 with Logback Classic 1.6.10. The application logs to the console and to `${LOG_DIR:-logs}/theworld.log`. The file rolls daily or at 10 MB, is gzipped, and is kept for 30 days up to 1 GB of archives. Log lines use a plain-text pattern. Structured logging ([FR-OBS-001](phase-1/scope.md#observability)) is not implemented yet. Tests use `src/test/fixtures/resources/logback-test.xml` and log to the console only.

### Simulation time, lifecycle and context

**IMPLEMENTED** in `com.theworld.simulation.time`, `com.theworld.simulation.engine` and `com.theworld.simulation.pacing` (Milestone 1.3, tasks 1.3.2 to 1.3.6 and increments 1.3.7.1 to 1.3.7.4 of task 1.3.7), and **VERIFIED** by the tests listed in the [implementation plan](phase-1/milestones/1.3-core-simulation-engine.md), in CI run 51904617833. These are the building blocks of the engine, and `SimulationEngine` creates and owns them. Nothing uses them at runtime yet: `Main` does not create an engine. An engine can be constructed, can register systems and can be started, and a single tick can be executed synchronously in tests. Startup only moves the engine to RUNNING and freezes its schedule, on the calling thread; there is no simulation thread, initialization handshake, tick loop, pacing wait, shutdown or command processing.

| Component | Responsibility |
|---|---|
| `SimulationClock` | The authoritative simulated time: a `long` count of completed ticks, starting at 0, and the positive minutes per tick taken from `SimulationConfig`. `advance()` adds one tick with checked arithmetic. An advance whose tick count or elapsed minutes would overflow a `long` throws `ArithmeticException` and leaves the clock unchanged. A package-private constructor starts the clock at a given tick count, for boundary tests; it rejects a negative count and a count whose elapsed minutes overflow. |
| `SimulationCalendar` | Stateless conversion of elapsed minutes into a `SimulationDateTime` on the 360-day calendar (D-035): 60-minute hours, 24-hour days, 30-day months and 12-month years, with no leap years. It holds the fundamental calendar constants and derives the minutes per day, month and year, and the days per year, from them. It rejects negative elapsed minutes with `IllegalArgumentException`, and converts every other value up to `Long.MAX_VALUE`. Elapsed minute 0 is Year 1, Month 1, Day 1, 00:00 (D-036). |
| `SimulationDateTime` | Immutable record of the year (`long`), month, day, hour and minute. Its compact constructor rejects out-of-range fields, using the calendar constants. |
| `EngineStatus` | The lifecycle states READY, RUNNING, PAUSED, STOPPED and FAILED, with STOPPED and FAILED terminal (D-032). `canTransitionTo` holds the whole transition matrix and rejects a null target with `IllegalArgumentException`. |
| `EngineLifecycle` | The lifecycle operations start, pause, resume, stop and fail, from an initial READY. Every change goes through one private transition method that consults `EngineStatus.canTransitionTo`. An invalid operation throws `IllegalStateException` and keeps the state. It has no thread coordination yet. |
| `SimulationContext` | Immutable record of the completed ticks, elapsed minutes, minutes per tick and calendar date-time that a system receives (D-037). Its compact constructor checks each field (non-negative ticks and elapsed minutes, positive minutes per tick, a non-null date-time). It then checks that the elapsed minutes equal the ticks times the minutes per tick, using division and remainder so that an overflowing product cannot pass, and that the date-time is the calendar conversion of the elapsed minutes. |
| `SimulationSystem` | The interface that the engine's future domain systems implement (D-037). `String id()` returns the system's identifier, and `void execute(SimulationContext)` runs the system against the immutable context and returns nothing. It has no default methods and no state, and it does not schedule systems, manage threads or advance time. It is in `com.theworld.simulation.engine` so that the engine and its system abstraction cannot form a package cycle. `SystemSchedule` enforces the [identifier contract](phase-1/systems/core-simulation-engine.md#system-identifiers) at registration. |
| `SystemSchedule` | The ordered registry of systems (D-038, D-062). It keeps the registered systems in a `LinkedHashMap` keyed by identifier, so they stay in registration order. `register` validates the system and its identifier and rejects a duplicate identifier; `freeze()` permanently stops further registration and can be called again without effect; `systems()` returns an unmodifiable snapshot in registration order. The checks, their order and their failure types are in the [engine specification](phase-1/systems/core-simulation-engine.md#system-registration). It does not execute systems, advance time or manage threads. `SimulationEngine.start()` freezes it. |
| `TickExecutor` | Executes one tick synchronously, on the calling thread (D-039, D-040). It receives an existing clock, lifecycle and schedule through its constructor (D-064). `executeTick()` requires a RUNNING lifecycle and a frozen schedule, and otherwise throws `IllegalStateException` without changing anything. It reads the clock, builds one `SimulationContext` with the calendar date-time, runs every scheduled system once in registration order with that context, and then advances the clock. A `RuntimeException` or `Error` raised while it prepares the context, runs the systems or advances the clock moves the lifecycle to FAILED and is rethrown; the tick counter does not advance and nothing is rolled back. It processes no commands, publishes no snapshot and does no pacing. The rules are in the [engine specification](phase-1/systems/core-simulation-engine.md#synchronous-tick-execution). |
| `MonotonicTimeSource` | A functional interface with one method, `long nanoTime()`: a reading of real elapsed time in nanoseconds, for pacing (D-033). A reading has no calendar meaning and may be negative, and consecutive readings may be equal. Only the difference between two readings is meaningful: it is the elapsed time, and it stays correct across ordinary `long` wraparound as long as the interval fits in a `long`. `TickPacer` receives it through its constructor (D-064), so tests can substitute a controlled source. `SimulationEngine` passes the source it receives to its `TickPacer` without reading it. |
| `SystemMonotonicTimeSource` | The production `MonotonicTimeSource`. It is stateless, and its `nanoTime()` returns `System.nanoTime()` directly. It is declared `public final` since `3eedc9a`; in `619b44d` it was `public` and not final. It does no pacing arithmetic, sleeping, thread management or simulation decision-making. It is the only simulation class allowed to read `System.nanoTime()`. |
| `TickPacer` | The fixed-rate pacing arithmetic (D-033). It receives its ticks per second and `MonotonicTimeSource` through its constructor (D-064) and does not read the time source there. The period is `Math.max(1L, 1_000_000_000L / ticksPerSecond)` nanoseconds. `beginTick()` sets the tick's deadline to its actual start plus the period, and is rejected while a tick is in progress or before the previous deadline; `endTick()` reports whether the tick ended after its deadline; `remainingNanos()` is the time until the deadline, never negative. Readings are compared only by subtraction, so they may be negative or wrap. It belongs to a single thread and is not thread-safe. It does not wait, sleep, create threads, run systems, process commands, publish snapshots, change the lifecycle or touch simulated time. `SimulationEngine` creates one, and nothing drives it yet. The rules are in the [engine specification](phase-1/systems/core-simulation-engine.md#fixed-rate-pacing-arithmetic). |
| `SimulationEngine` | Owns the engine's components (D-064). Its constructor receives the validated `SimulationConfig` and a `MonotonicTimeSource`, and creates one `EngineLifecycle`, `SimulationClock`, `SystemSchedule`, `TickExecutor` over those three, and `TickPacer` from the configured ticks per second. It exposes none of them. It does not check its arguments itself: `SimulationClock` rejects a missing configuration and `TickPacer` a missing time source. Construction does not read the time source, start the lifecycle, freeze the schedule, run a system or create a thread. `status()` returns the lifecycle status, READY after construction, and `registerSystem` registers a system with its schedule. `start()` moves the lifecycle from READY to RUNNING and permanently freezes the schedule, on the calling thread (increment 1.3.7.4). `start()`, `status()` and `registerSystem` share one `ReentrantLock`, which each holds for the whole operation and releases in a `finally` block. The engine makes no checks of its own: the lifecycle rejects a repeated start with `CANNOT_START`, and the schedule rejects a registration after startup with `FROZEN`. It has no simulation thread, initialization handshake, loop, pacing wait, shutdown, command or snapshot operation yet. The rules are in the [engine specification](phase-1/systems/core-simulation-engine.md#engine-construction) and under [Startup](phase-1/systems/core-simulation-engine.md#startup). |

The clock derives elapsed minutes from its tick count, and the calendar derives the date-time from the elapsed minutes, so changing the execution speed (`ticksPerSecond`) never changes simulated time. The lifecycle rules are in the [engine specification](phase-1/systems/core-simulation-engine.md#lifecycle-operation-rules). ArchUnit rules keep `com.theworld.simulation` free of wall-clock reads and unseeded randomness, and dependent only on itself, `com.theworld.config` and `com.theworld.validation`.

`com.theworld.simulation.time` holds the authoritative simulated time and its calendar conversion. `com.theworld.simulation.pacing` holds real-time execution timing, which must never influence simulation decisions (D-067, NFR-DET-002). Within `com.theworld.simulation`, only `SystemMonotonicTimeSource.nanoTime()` may read `System.nanoTime()`; this is a narrow infrastructure exception, and the calendar-based wall-clock APIs stay forbidden everywhere, the adapter included. `com.theworld.simulation.time`, `SimulationSystem` implementations and `SimulationContext` may not depend on `com.theworld.simulation.pacing`. These rules check direct dependencies and calls; they cannot rule out every indirect flow of a real-time value. The rules are listed in the [testing strategy](testing/testing-strategy.md#architecture-rules).

### Rejections

**IMPLEMENTED** in `com.theworld.validation` ([D-074](decisions/README.md#d-074-typed-rejection-reasons)), and **VERIFIED** in CI run 51896147830. Every rule the code enforces throws through a typed reason:

| Type | Responsibility |
|---|---|
| `RejectionKind` | `ARGUMENT` or `STATE`. |
| `RejectionReason` | The interface a reason implements: its `message()` and `kind()`, and the default methods `exception()` and `exception(String detail)`, which create the exception that matches the kind. |
| `RejectedArgumentException` | Extends `IllegalArgumentException`. Created for an `ARGUMENT` reason, and exposes it through `reason()`. |
| `RejectedStateException` | Extends `IllegalStateException`. Created for a `STATE` reason, and exposes it through `reason()`. |

- Each enforcing class has a public enum of its reasons in its own package: ten enums with 39 reasons, in `com.theworld.config` and the three simulation packages. Each reason declares its kind and stable message.
- A throw site writes `throw REASON.exception()` or `throw REASON.exception(detail)`. The message is the reason's message followed by the detail.
- Because the exceptions extend the JDK types, `Main` still catches configuration errors as `IllegalArgumentException`, and the documented exception types are unchanged.
- `com.theworld.validation` depends on no other application package. The exceptions' constructors are package-private, and no class outside the package may construct an `IllegalArgumentException` or `IllegalStateException`. Both rules are in [ArchitectureTest](testing/testing-strategy.md#architecture-rules).
- The reasons of each engine rejection are listed in the [engine specification](phase-1/systems/core-simulation-engine.md#rejections).

### Build and continuous integration

**VERIFIED** by CI. The build is a single Maven module run through the Maven Wrapper (Maven 3.9.11). `./mvnw -B verify` runs these stages:

```mermaid
flowchart LR
    V["validate: enforcer rules"] --> T["select JDK 25 toolchain"]
    T --> C["compile: -Xlint:all, warnings fail"]
    C --> U["test: Surefire unit, component, property and architecture tests"]
    U --> P["package: jar, then shaded fat jar"]
    P --> I["integration-test: Failsafe integration, system and end-to-end tests"]
    I --> G["verify: JaCoCo coverage gate"]
```

The GitHub Actions workflow (`.github/workflows/ci.yml`) runs this command on Temurin JDK 25 for pushes to `main`, pull requests and manual runs. A weekly workflow (`.github/workflows/mutation.yml`) runs PIT mutation testing. The test levels and gates are defined in the [testing strategy](testing/testing-strategy.md); the coverage gate, the level split and the mutation workflow were added on 2026-12-25. CI run 51763233423 on `8c6eb94` verified the level split, the coverage gate, the test summary and the report upload. The mutation workflow has not run yet. Exact plugin and dependency versions live in `pom.xml`; [CONTRIBUTING.md](../CONTRIBUTING.md#build-verification) explains what fails a build.

## Planned Phase 1 architecture

**Not implemented.** The structure follows the confirmed technical direction (D-001, D-017, D-018, D-021, D-028, D-029). Specific mechanisms are labelled PROPOSED. The engine mechanisms confirmed for Milestone 1.3 (D-032 to D-071) are detailed in the [core simulation engine specification](phase-1/systems/core-simulation-engine.md).

### System boundaries

**CONFIRMED** separation ([NFR-ARCH-001](phase-1/scope.md#non-functional-requirements), [NFR-ARCH-007](phase-1/scope.md#non-functional-requirements)). **PROPOSED** dependency rules.

| Area | Responsibility | May depend on |
|---|---|---|
| Configuration | Load and validate JSON configuration and data catalogues | Only the rejection types in `com.theworld.validation` (D-074) |
| Simulation engine | World state, tick loop, systems, commands, snapshots | Configuration types and the rejection types (D-074) |
| Persistence | Save and restore simulation state as versioned JSON | Engine state model, configuration |
| Presentation (CLI) | Read input through standard Java input and output (D-068), parse it with a dedicated parser (D-069), submit commands, render snapshots | Engine command and snapshot API |
| Observability | Logging, events, metrics, inspection data | Engine event and metric API |

The engine never depends on persistence or presentation. Components are wired by explicit constructor injection, without a dependency injection framework (D-064).

```mermaid
flowchart TB
    subgraph CLIThread["CLI thread"]
        CLI["CLI: input and rendering"]
    end
    subgraph SimThread["Simulation thread"]
        Loop["Tick loop and scheduler"]
        Systems["Simulation systems"]
        State[("World state: entities and components")]
    end
    Queue[["Bounded control and simulation command queues"]]
    Snap[["Latest read-only snapshot"]]
    Config["Configuration"]
    Persist["Persistence: JSON saves"]
    Obs["Observability: logs, events, metrics"]

    Config -->|"validated configuration"| Loop
    CLI -->|"submit commands"| Queue
    Queue -->|"processed between ticks, control first"| Loop
    Loop -->|"fixed order"| Systems
    Systems -->|"single writer"| State
    Loop -->|"publish after each tick"| Snap
    Snap -->|"read only"| CLI
    Loop -->|"save state at tick boundary"| Persist
    Persist -->|"restored state"| Loop
    Systems --> Obs
```

### Simulation execution model

**CONFIRMED.** Fixed ticks of 10 simulated minutes (D-006, D-023). Speed is configurable ([FR-TIME-003](phase-1/scope.md#simulation-time)). Simulated time is independent of real time ([FR-TIME-004](phase-1/scope.md#simulation-time)). The simulation supports start, pause, resume, stop and manual stepping ([FR-TIME-005](phase-1/scope.md#simulation-time), [FR-TIME-006](phase-1/scope.md#simulation-time)).

**CONFIRMED** lifecycle (D-032, D-040, D-050, D-051). STOPPED and FAILED are terminal, and a stopped or failed engine cannot restart ([FR-TIME-010](phase-1/scope.md#simulation-time), [FR-TIME-011](phase-1/scope.md#simulation-time)). The lifecycle operation rules, including stop and fail before start, are in the [engine specification](phase-1/systems/core-simulation-engine.md#lifecycle-operation-rules). Command acceptance in each state, and cases such as shutdown before start, are [OQ-031](phase-1/scope.md#open-questions).

```mermaid
stateDiagram-v2
    [*] --> READY
    READY --> RUNNING: start
    RUNNING --> PAUSED: pause
    PAUSED --> RUNNING: resume
    PAUSED --> PAUSED: step one tick
    READY --> STOPPED: stop
    RUNNING --> STOPPED: stop or shutdown
    PAUSED --> STOPPED: stop or shutdown
    READY --> FAILED: fail
    RUNNING --> FAILED: unexpected exception
    PAUSED --> FAILED: unexpected exception during a step
    STOPPED --> [*]
    FAILED --> [*]
```

**CONFIRMED** pacing (D-033, D-051, D-052):

- While running, the loop targets one tick every `1 / ticksPerSecond` seconds of real time.
- Ticks are never skipped or merged. A tick that overruns its budget slows the simulation down instead of changing simulated time, which keeps runs deterministic. Pacing is fixed-rate without catch-up or accumulated timing debt, and overruns are recorded.
- While paused, simulated time advances only through an explicit step command (INV-007). Each accepted step executes one complete tick through the normal tick sequence.
- Changing the speed at runtime affects real-time pacing only. Simulated minutes per tick stay constant for an engine instance.

**CONFIRMED** tick sequence (D-039): process commands, execute systems, advance the clock after successful execution, publish a snapshot and apply pacing. An unexpected exception moves the engine to FAILED without advancing the clock (D-040).

```mermaid
sequenceDiagram
    participant CLI as CLI thread
    participant Q as Command queues
    participant Sim as Simulation thread
    participant S as Snapshot reference
    CLI->>Q: submit command (rejected at once if the queue is full)
    loop Every tick
        Sim->>Q: take control commands, then simulation commands, within the per-boundary limits
        Sim->>Sim: validate and apply commands in FIFO order per queue
        Sim->>Sim: run systems in registration order
        Sim->>Sim: advance the tick counter after every system succeeds
        Sim->>S: publish immutable snapshot
        Sim->>Sim: wait for the next pacing deadline
    end
    CLI->>S: read latest snapshot
```

### Thread ownership

**CONFIRMED.** A dedicated simulation thread initially (D-017), which is a Java platform thread (D-049) and the single writer of mutable simulation state ([NFR-ARCH-002](phase-1/scope.md#non-functional-requirements), D-063). Startup is synchronized with its initialization, and after startup the simulation thread owns lifecycle transitions (D-050).

| Thread | Owns | Reads | Must not |
|---|---|---|---|
| Simulation thread | World state, simulated clock, random generators, scheduler, event buffer | Command queues | Block on console input or output |
| CLI thread | Console input and output, rendering | Published snapshots | Mutate world state or call simulation systems |

Persistence runs on the simulation thread at a tick boundary, or works from a published snapshot. Either way it never touches state while a tick is in progress (PROPOSED).

**CONFIRMED** coordination and shutdown (D-047, D-048, D-070). The simulation thread waits on a `ReentrantLock` `Condition` that covers both command queues, the pacing deadline and shutdown, without losing notifications or failing on spurious wake-ups. It does not hold the lock while executing systems or completing futures. Shutdown is an independent, thread-safe and idempotent signal: an active tick finishes, pending commands are resolved, and the thread terminates. The application waits for termination for a bounded time, provisionally 10 seconds, and never claims that an uncooperative system can be forcibly terminated safely ([NFR-ARCH-011](phase-1/scope.md#non-functional-requirements)).

### Command processing

**CONFIRMED.** The CLI submits commands through a thread-safe queue. The simulation processes them at tick boundaries ([NFR-ARCH-003](phase-1/scope.md#non-functional-requirements)).

**CONFIRMED** mechanisms (D-041 to D-046, D-057 to D-059):

- Commands are immutable typed records implementing a common `SimulationCommand` interface. Constructors perform structural validation, and the command processor performs contextual validation (D-041).
- There are two bounded `LinkedBlockingQueue`s, one for control commands and one for simulation commands. Each is FIFO, and control commands have priority (D-043 to D-045). Submission never blocks: a command whose queue is full is rejected immediately ([NFR-ARCH-009](phase-1/scope.md#non-functional-requirements)).
- At each execution boundary, the simulation thread processes at most a fixed number of commands from each queue. The capacities and limits are provisional defaults (D-046, [provisional parameters](phase-1/scope.md#provisional-parameters)).
- Every command receives an asynchronous structured result through a `CompletableFuture`. A rejection carries a machine-readable reason code, and completing results cannot block the simulation thread (D-042, D-057, D-058).
- Each applied command is recorded in order with the tick it was applied at, for future deterministic replay. Full replay is deferred (D-059).

**PROPOSED** design:

- Whether the command interface is sealed is decided in task 1.3.8. Commands cover control (start, pause, resume, stop, step, speed), player influence ([FR-PLAYER-003](phase-1/scope.md#player-interaction) to [FR-PLAYER-006](phase-1/scope.md#player-interaction)), save and restore. Whether `stop` is a queued command or uses the shutdown signal is [OQ-031](phase-1/scope.md#open-questions).
- The queues' only producers are on the CLI side, and their only consumer is the simulation thread.
- Rejected commands also produce an event explaining why.
- While paused, the simulation thread handles control commands immediately and advances time only for `step`.
- Inspection reads snapshots and does not use the queues, unless a query needs data that snapshots don't carry ([OQ-021](phase-1/scope.md#open-questions)).

### World-state ownership and snapshots

**CONFIRMED.** Single-writer ownership, with immutable or otherwise safely published read-only snapshots ([NFR-ARCH-004](phase-1/scope.md#non-functional-requirements)).

**CONFIRMED** (D-053 to D-056):

- Snapshots are immutable records, and nested data is also immutable or safely copied.
- The simulation thread publishes the latest snapshot through an `AtomicReference` after each successful tick and after relevant command-driven changes. Readers always see a complete tick, never a partial one. After a failure, a failure status is published without exposing partially modified state, and the last valid snapshot is preserved.
- Milestone 1.3 snapshots carry lightweight engine metadata, such as the tick number and simulated time, so readers can tell how fresh they are.

**PROPOSED:**

- Full-world snapshot granularity is [OQ-021](phase-1/scope.md#open-questions). A full copy per tick is simplest, but at Standard scale (16,384 tiles, 1,000 humans) and Stress scale it may be too expensive. The alternatives are incremental snapshots or on-demand inspection queries.

### Component-based entity architecture

**CONFIRMED.** Entities are composed of components, and systems are separate from entity data ([NFR-ARCH-005](phase-1/scope.md#non-functional-requirements), D-018). There are no deep inheritance hierarchies.

**PROPOSED:**

- An entity is a stable, unique identifier that is never reused (INV-002). Components are plain data. Behaviour lives in systems.
- Components are stored per type and keyed by entity identifier. Iteration runs in identifier order, so it stays deterministic.
- Keeping storage behind a small interface preserves a migration path to ECS-style storage (D-018). A full ECS is [deferred](phase-1/scope.md#explicit-exclusions).

Candidate human components (PROPOSED; names are illustrative):

| Component | Requirement |
|---|---|
| Identity | [FR-HUMAN-002](phase-1/scope.md#human-simulation) |
| Position | [FR-HUMAN-003](phase-1/scope.md#human-simulation) |
| Physical attributes | [FR-HUMAN-004](phase-1/scope.md#human-simulation) ([OQ-006](phase-1/scope.md#open-questions)) |
| Needs | [FR-HUMAN-005](phase-1/scope.md#human-simulation) |
| Health | [FR-HUMAN-006](phase-1/scope.md#human-simulation) |
| Inventory | [FR-HUMAN-007](phase-1/scope.md#human-simulation), [FR-ECON-001](phase-1/scope.md#economy) |
| Action state | [FR-HUMAN-008](phase-1/scope.md#human-simulation), [FR-ACT-001](phase-1/scope.md#actions-and-movement) |
| Lifecycle (age, life stage) | [FR-POP-001](phase-1/scope.md#population-lifecycle), [FR-POP-003](phase-1/scope.md#population-lifecycle) |
| Family relationships | [FR-POP-006](phase-1/scope.md#population-lifecycle) |

Tiles, resources, structures and settlements follow the same approach where that is useful.

### Simulation system scheduling

**CONFIRMED.** Systems have explicit responsibilities and run in a deterministic order ([FR-TIME-007](phase-1/scope.md#simulation-time)). Each system implements a context-based abstraction and receives a `SimulationContext` (D-037). Systems run sequentially in registration order, each has a unique, stable string identifier, and the schedule cannot change after startup (D-038, D-062).

**PROPOSED** initial order. The final order is part of the design of each milestone.

| Order | System | Responsibility | Requirements |
|---:|---|---|---|
| 1 | Command application | Apply validated control and player-influence commands. This is an engine step that runs before the registered systems, not a system (D-039). | FR-PLAYER, NFR-ARCH-003 |
| 2 | Environment | Time of day, season, temperature, precipitation | FR-WORLD-009 |
| 3 | Resource regeneration | Regenerate renewable resources up to their capacity | FR-RES-004, FR-RES-005, INV-006 |
| 4 | Needs and health | Update needs; derive health from needs and environment | FR-HUMAN-005, FR-HUMAN-006 |
| 5 | Decision | Utility AI chooses an action for each human that needs one | FR-AI |
| 6 | Action execution | Advance actions, including movement, and complete, cancel or fail them | FR-ACT |
| 7 | Production and construction | Apply the outcomes of recipes and construction | FR-PROD |
| 8 | Exchange | Settle barter exchanges | FR-ECON-004, INV-005 |
| 9 | Lifecycle | Aging, births and deaths | FR-POP |
| 10 | Settlement recognition | Recognize and update settlements | FR-SETTLE-003, FR-SETTLE-004 |
| 11 | Statistics and metrics | Update statistics, events and metrics | FR-OBS |

Each system should declare which components it reads and writes. That makes the schedule reviewable and prepares for [future parallelization](#future-parallelization).

### Utility AI

**CONFIRMED.** Utility AI scores the available actions ([FR-AI-001](phase-1/scope.md#human-intelligence), [FR-AI-002](phase-1/scope.md#human-intelligence)). Player priorities influence decisions without guaranteeing compliance ([FR-AI-004](phase-1/scope.md#human-intelligence)). Humans perceive the world through a perception interface that provides global knowledge in Phase 1 ([FR-AI-005](phase-1/scope.md#human-intelligence)).

```mermaid
flowchart LR
    Perception["Perception interface: global knowledge in Phase 1"] --> Candidates["Candidate actions"]
    Candidates --> Score["Score each candidate from needs, attributes, circumstances and environment"]
    Priorities["Player priorities and incentives"] -->|"bounded modifiers"| Score
    Score --> Select["Select an action"]
    Select --> Start["Start a duration-based action"]
    Score --> Trace["Decision trace for inspection"]
```

**PROPOSED:**

- Player priorities and incentives enter scoring as bounded modifiers. That way urgent needs can still outweigh them, which satisfies [FR-PLAYER-007](phase-1/scope.md#player-interaction).
- The AI reads the world only through the perception interface. Local perception can then replace global knowledge later without changing scoring code (D-025).
- Every decision can produce a trace of candidates, considerations and scores for AI decision inspection ([FR-OBS-008](phase-1/scope.md#observability)). Traces are recorded selectively to limit cost ([FR-OBS-011](phase-1/scope.md#observability)).
- Any randomness in selection comes from the seeded simulation generator. Selection policy and tie-breaking are [OQ-008](phase-1/scope.md#open-questions).

### Actions and movement

**CONFIRMED.** Each human performs one primary action at a time. Actions are duration-based, with tracked progress and completion, cancellation and failure conditions, and they can be interrupted ([FR-ACT-001](phase-1/scope.md#actions-and-movement) to [FR-ACT-005](phase-1/scope.md#actions-and-movement)). Navigation is destination-based, uses A*, and pays terrain-dependent movement costs ([FR-ACT-006](phase-1/scope.md#actions-and-movement) to [FR-ACT-008](phase-1/scope.md#actions-and-movement)).

**PROPOSED** action lifecycle:

```mermaid
stateDiagram-v2
    [*] --> InProgress: selected
    InProgress --> InProgress: progress each tick
    InProgress --> Completed: duration reached, effects applied
    InProgress --> Failed: preconditions no longer hold
    InProgress --> Cancelled: interrupted or abandoned
    Completed --> [*]
    Failed --> [*]
    Cancelled --> [*]
```

**PROPOSED:**

- Movement is itself an action that follows a path computed when the action starts. The path is recomputed if it becomes invalid.
- The A* heuristic is hex distance multiplied by the minimum movement cost of any terrain, which keeps it admissible.
- Dead humans never start or progress actions (INV-004).

### World representation

**CONFIRMED.** A grid of hexagonal tiles ([FR-WORLD-001](phase-1/scope.md#world-representation)) with configurable dimensions ([FR-WORLD-003](phase-1/scope.md#world-representation)). Axial coordinates are PROPOSED as the initial representation ([FR-WORLD-002](phase-1/scope.md#world-representation)).

**PROPOSED:**

- Tiles are stored densely, with an index derived from coordinates.
- Neighbour lookup and hex distance are pure functions with their own tests.
- Hex orientation, the mapping from `width × height` profiles to coordinates, and edge behaviour are [OQ-001](phase-1/scope.md#open-questions) and [OQ-002](phase-1/scope.md#open-questions).

### Randomness and determinism

**CONFIRMED.** Execution is deterministic where practical, and randomness is seeded ([NFR-DET-001](phase-1/scope.md#non-functional-requirements), [NFR-DET-002](phase-1/scope.md#non-functional-requirements)). Saves include the relevant generator state ([FR-PERSIST-005](phase-1/scope.md#persistence)). Determinism is required for the same implementation, configuration, seed and applied command sequence; guarantees across platforms and JDK builds are open (D-061, [OQ-020](phase-1/scope.md#open-questions)). Simulation randomness comes from a dedicated seeded random source abstraction (D-060), and real-time measurements never influence simulation decisions (D-067).

**PROPOSED** practices:

- Derive separate random streams for world generation, AI and lifecycle from one master seed. Adding a consumer then does not change the sequences the others receive.
- Iterate entities in identifier order. Never rely on hash-map iteration order.
- Simulation code never reads the wall clock, uses parallel streams, or uses other non-deterministic sources.
- Apply commands at recorded tick numbers, so a command log can replay a run. Recording the applied commands with their ticks is CONFIRMED (D-059); full replay is deferred.
- Capturing generator state is [OQ-019](phase-1/scope.md#open-questions), because the JDK's built-in generators do not expose their state. Options include a small generator with exportable state, or counter-based generation derived from (seed, tick, entity).

### Configuration

**IMPLEMENTED** for the simulation configuration ([current architecture](#configuration-validation)). **CONFIRMED** direction: data-driven JSON configuration, validated when loaded (D-028, [NFR-CFG-001](phase-1/scope.md#non-functional-requirements)).

**PROPOSED** additions, each loaded through the same strict loader pattern:

- World scale profiles ([NFR-SCALE-001](phase-1/scope.md#non-functional-requirements)) and the world seed.
- Catalogues for terrain, resources and recipes ([FR-PROD-001](phase-1/scope.md#production)).
- Settlement recognition criteria ([FR-SETTLE-004](phase-1/scope.md#settlements)).
- Event retention settings ([FR-OBS-010](phase-1/scope.md#observability)).

Each configuration type is an immutable record that validates its own invariants. Cross-references between catalogues, such as a recipe naming a resource, are validated after loading. Loading from the file system is [OQ-026](phase-1/scope.md#open-questions).

### Persistence

**CONFIRMED.** Active state lives in memory. Saves are local, versioned JSON files that preserve simulation time, entity state, resources, active actions, player priorities and generator state. Persistence is independent of the engine ([FR-PERSIST](phase-1/scope.md#persistence), [NFR-ARCH-006](phase-1/scope.md#non-functional-requirements)).

**PROPOSED:**

- Saving and restoring are commands, processed at a tick boundary.
- The engine exports its state into a save model made of plain records that is separate from its runtime classes. Persistence serializes that model with Jackson. Restoring reverses the process.
- Every save file carries a format version. Schema, migration policy and location are [OQ-018](phase-1/scope.md#open-questions). `.gitignore` already ignores a `saves/` directory.
- Round-trip tests compare state after a restore (INV-008) and check that the run continues deterministically ([AC-004](phase-1/scope.md#acceptance-criteria)).

### Observability

**IMPLEMENTED:** plain-text logging ([Logging](#logging)). **CONFIRMED** direction: structured logging, inspection, events and metrics (D-029, [FR-OBS](phase-1/scope.md#observability)). **CONFIRMED** for the engine: lightweight immutable events in a bounded in-memory history with a provisional capacity of 1,024 (D-065, D-066), and engine-level and per-system performance metrics that never influence simulation decisions (D-067).

**PROPOSED:**

| Concern | Approach |
|---|---|
| Structured logging | Use a structured Logback encoder, such as the JSON encoder that ships with Logback, so no new dependency is needed. The format and event taxonomy are [OQ-022](phase-1/scope.md#open-questions). |
| Events | Systems emit typed simulation events into a bounded buffer with configurable retention ([OQ-023](phase-1/scope.md#open-questions), [OQ-033](phase-1/scope.md#open-questions)). |
| Metrics | Per-tick and per-system duration, population, resource totals and economic counters. |
| Inspection | The CLI renders humans, tiles, settlements and economic activity from snapshots. |
| AI decision inspection | Selectively recorded decision traces ([Utility AI](#utility-ai)). |
| Selective debugging | Detailed output enabled per entity or per system ([FR-OBS-011](phase-1/scope.md#observability)). |

### Testing

The canonical testing strategy is [docs/testing/testing-strategy.md](testing/testing-strategy.md). The invariants and acceptance criteria are in the [scope](phase-1/scope.md#testing-strategy).

**CONFIRMED** (D-071): deterministic unit tests and controlled concurrency integration tests, which do not rely on arbitrary sleeps for correctness. **PROPOSED:** the engine can run headless and be advanced one tick at a time without the simulation thread. Scenario, determinism and invariant tests drive it directly with fixed seeds, without sleeps or real-time pacing. The threaded loop and the command queue get their own focused tests.

### Extensibility

**PROPOSED.** The architecture extends through these points:

- New content (terrain, resources, recipes) comes from data catalogues, not code ([FR-PROD-001](phase-1/scope.md#production)).
- New behaviour comes from new components and systems, registered at an explicit position in the schedule.
- New presentation layers use the same command and snapshot API as the CLI (D-001).
- Richer perception, such as local knowledge or memory, comes from new implementations of the perception interface (D-025).

Extension points are added only when a confirmed requirement needs them.

## Future parallelization

**DEFERRED.** Phase 1 runs the simulation on one thread (D-017). Parallel execution is not implemented, and per the constraints it should not be introduced before profiling shows it is needed. The design keeps these preconditions in place:

- Systems declare the components they read and write. Systems with disjoint access sets can then run concurrently.
- World state has a single owner and is published only as snapshots, so readers never depend on tick internals.
- Determinism depends on explicit ordering and seeded per-purpose random streams, not on single-threaded execution. Parallel stages must merge results in a deterministic order.
- Component storage sits behind an interface, so it can move to ECS-style or spatially partitioned storage if profiling at Standard or Stress scale requires it.
