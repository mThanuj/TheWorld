# Core simulation engine

## Metadata

| Field | Value |
|---|---|
| Requirement IDs | [FR-TIME-001 to FR-TIME-011](../scope.md#simulation-time); [FR-PLAYER-002, FR-PLAYER-008](../scope.md#player-interaction); the engine-level parts of [FR-OBS-007, FR-OBS-009 and FR-OBS-010](../scope.md#observability); [NFR-DET-001, NFR-DET-002, NFR-ARCH-001 to NFR-ARCH-004, NFR-ARCH-009 to NFR-ARCH-011 and NFR-TEST-001](../scope.md#non-functional-requirements); [INV-007](../scope.md#state-invariants) |
| Related decisions | D-001, D-006, D-017, D-023, D-032 to D-071 ([decision register](../../decisions/README.md); see [Decision traceability](#decision-traceability)), and [D-074](../../decisions/README.md#d-074-typed-rejection-reasons) for the [rejections](#rejections) |
| Phase | 1 |
| Milestone | 1.3 ([roadmap](../../roadmap.md#milestone-13-tasks), [implementation plan](../milestones/1.3-core-simulation-engine.md)) |
| Approval status | The decisions are CONFIRMED (D-032 to D-071, 2026-12-23). The acceptance criteria, and every class, field and reason-code name that no decision names, are PROPOSED until owner review or their implementation task. |
| Implementation status | In progress. The tick counter, calendar, lifecycle state, `SimulationContext`, the system abstraction `SimulationSystem`, the system schedule `SystemSchedule`, the synchronous tick executor `TickExecutor`, the monotonic time source `MonotonicTimeSource` with its adapter `SystemMonotonicTimeSource`, the fixed-rate pacing arithmetic `TickPacer`, the construction of `SimulationEngine`, which owns them, and its synchronized startup transition are IMPLEMENTED (tasks 1.3.2 to 1.3.6 and increments 1.3.7.1 to 1.3.7.4; see the [architecture](../../architecture.md#simulation-time-lifecycle-and-context), [Synchronous tick execution](#synchronous-tick-execution), [Fixed-rate pacing arithmetic](#fixed-rate-pacing-arithmetic), [Engine construction](#engine-construction) and [Startup](#startup)). Every documented rejection carries a typed reason ([Rejections](#rejections), D-074). Startup only moves the engine from READY to RUNNING and freezes its schedule, under a lock it shares with `status()` and `registerSystem`. The running engine is not implemented: there is no simulation thread, initialization handshake, tick loop, pacing wait, shutdown, command processing or snapshot, and nothing drives `TickPacer`. |

## Overview

The core simulation engine advances simulated time in fixed ticks on a dedicated simulation thread. It owns the tick counter and calendar, the lifecycle, the ordered schedule of simulation systems, the command queues and the published snapshots. Callers on other threads, such as the CLI, interact with it only through commands, the startup and shutdown operations, and published snapshots. Milestone 1.3 builds the engine without world content: the world, resource and human systems of later milestones register with it as simulation systems.

## Objectives

| Objective | Traces to |
|---|---|
| Advance simulated time in fixed ticks, independent of real time, at a real-time pace the player can change. | OBJ-02, FR-TIME-001 to FR-TIME-004 |
| Let the player start, pause, resume, stop, step and change the speed of the simulation through the CLI. | FR-TIME-005, FR-TIME-006, FR-PLAYER-002, FR-PLAYER-008 |
| Run simulation systems in a deterministic order with reproducible results. | FR-TIME-007, NFR-DET-001, NFR-DET-002 |
| Keep simulation state single-writer and expose it only through immutable snapshots. | NFR-ARCH-002 to NFR-ARCH-004 |
| Fail safely, and shut down gracefully within a bounded wait. | FR-TIME-010, FR-TIME-011, NFR-ARCH-011 |
| Provide the engine-level events and metrics that later milestones build on. | FR-OBS-007, FR-OBS-009 |

## Scope

- The authoritative tick counter and the simulation calendar.
- The engine lifecycle: READY, RUNNING, PAUSED, STOPPED and FAILED.
- The simulation system abstraction, `SimulationContext`, system registration and the fixed schedule.
- Synchronous execution of one tick, and the dedicated simulation thread with real-time pacing.
- Command infrastructure: typed commands, the control and simulation queues, structured results and rejections, and the applied-command record.
- Thread coordination, the shutdown signal and graceful application shutdown.
- Manual stepping and runtime speed control.
- Immutable engine metadata snapshots.
- The seeded random source abstraction, simulation events with a bounded history, and engine-level and per-system metrics.
- The CLI commands of [FR-PLAYER-008](../scope.md#player-interaction), through standard Java input and output.

## Out of scope

- World, resource, human and other gameplay systems (Milestones 1.4 onward). Milestone 1.3 registers no gameplay systems.
- Player-influence commands ([FR-PLAYER-003 to FR-PLAYER-006](../scope.md#player-interaction)) and inspection of humans, tiles, settlements and economic activity ([FR-PLAYER-001](../scope.md#player-interaction), [FR-OBS-003 to FR-OBS-006](../scope.md#observability)).
- Full-world snapshots and their strategy at scale (D-056, [OQ-021](../scope.md#open-questions)).
- Full deterministic replay (D-059).
- Persistence of engine state (Milestone 1.17, [FR-PERSIST-005](../scope.md#persistence)).
- The structured log format ([OQ-022](../scope.md#open-questions)) and the remaining observability work of Milestone 1.18.
- Transactional rollback of a failed tick, which D-040 excludes during Phase 1.
- Parallel system execution, which is [deferred](../scope.md#explicit-exclusions) (D-017).
- Forced termination of uncooperative systems (D-070).

## Functional requirements

| ID | Summary |
|---|---|
| [FR-TIME-001](../scope.md#simulation-time) | The simulation advances in fixed ticks. |
| [FR-TIME-002](../scope.md#simulation-time) | A tick represents 10 simulated minutes by default. |
| [FR-TIME-003](../scope.md#simulation-time) | Execution speed is configurable. |
| [FR-TIME-004](../scope.md#simulation-time) | Simulated time is separate from real time. |
| [FR-TIME-005](../scope.md#simulation-time) | Start, pause, resume and stop. |
| [FR-TIME-006](../scope.md#simulation-time) | Manual advancement one tick at a time. |
| [FR-TIME-007](../scope.md#simulation-time) | Deterministic system order within each tick. |
| [FR-TIME-008](../scope.md#simulation-time) | The tick count is authoritative, and a 360-day calendar is derived from it. |
| [FR-TIME-009](../scope.md#simulation-time) | Tick zero is Year 1, Month 1, Day 1, 00:00. |
| [FR-TIME-010](../scope.md#simulation-time) | Stopped and failed simulations cannot restart. |
| [FR-TIME-011](../scope.md#simulation-time) | An unexpected exception ends in the terminal FAILED state. |
| [FR-PLAYER-002](../scope.md#player-interaction) | The player controls execution and speed. |
| [FR-PLAYER-008](../scope.md#player-interaction) | The CLI command set. |
| [FR-OBS-007](../scope.md#observability) | Simulation events are tracked (engine-level part). |
| [FR-OBS-009](../scope.md#observability) | Basic performance metrics (engine-level part). |
| [FR-OBS-010](../scope.md#observability) | Event retention (the provisional history capacity only). |

## Non-functional requirements

| ID | Summary |
|---|---|
| [NFR-DET-001](../scope.md#non-functional-requirements) | Determinism, in the scope set by D-061. |
| [NFR-DET-002](../scope.md#non-functional-requirements) | Seeded randomness; no dependence on wall-clock time. |
| [NFR-ARCH-001](../scope.md#non-functional-requirements) | The engine is independent of its presentation layer. |
| [NFR-ARCH-002](../scope.md#non-functional-requirements) | A dedicated simulation thread is the single writer. |
| [NFR-ARCH-003](../scope.md#non-functional-requirements) | Commands reach the engine through thread-safe queues and are processed at tick boundaries. |
| [NFR-ARCH-004](../scope.md#non-functional-requirements) | Readers see only immutable, safely published snapshots. |
| [NFR-ARCH-009](../scope.md#non-functional-requirements) | Command submission never blocks; full queues reject immediately. |
| [NFR-ARCH-010](../scope.md#non-functional-requirements) | Every command receives an asynchronous structured result. |
| [NFR-ARCH-011](../scope.md#non-functional-requirements) | Shutdown is graceful, idempotent and bounded. |
| [NFR-TEST-001](../scope.md#non-functional-requirements) | Behaviour is covered by automated tests. |

## Domain model

Names in code font that appear in a decision are CONFIRMED: `SimulationContext`, `SimulationCommand`, and the JDK types `CompletableFuture`, `LinkedBlockingQueue`, `AtomicReference`, `ReentrantLock` and `Condition`. The other entries describe responsibilities. Their class names, fields and method signatures are PROPOSED until their implementation task.

```mermaid
flowchart TB
    subgraph Callers["Caller threads: CLI and tests"]
        Parser["CLI command parser (D-069)"]
    end
    subgraph Engine["Simulation engine"]
        Loop["Tick loop on the simulation thread (D-039, D-049)"]
        Processor["Command processor (D-041, D-046)"]
        Lifecycle["Lifecycle state (D-032, D-040)"]
        Record["Applied-command record (D-059)"]
        Schedule["System schedule (D-038, D-062)"]
        Context["SimulationContext (D-037)"]
        Clock["Tick counter (D-034)"]
        Calendar["Calendar (D-035, D-036)"]
        Metrics["Metrics (D-067)"]
    end
    ControlQ[["Control queue (D-045)"]]
    SimQ[["Simulation queue (D-045)"]]
    Signal(["Shutdown signal (D-047)"])
    Snapshot[["Snapshot reference (D-054)"]]

    Parser -->|"submit, never blocks"| ControlQ
    Parser -->|"submit, never blocks"| SimQ
    Parser -->|"request shutdown"| Signal
    ControlQ -->|"first, FIFO"| Processor
    SimQ -->|"second, FIFO"| Processor
    Signal --> Loop
    Loop --> Processor
    Processor --> Lifecycle
    Processor --> Record
    Loop -->|"registration order"| Schedule
    Schedule --> Context
    Loop -->|"advance after success"| Clock
    Clock --> Calendar
    Loop --> Metrics
    Loop -->|"publish"| Snapshot
    Snapshot -->|"read only"| Parser
```

| Component | Responsibility | Decisions |
|---|---|---|
| Tick counter | The authoritative simulated time: a Java `long` that is zero at the epoch and increases by one after each successful tick. IMPLEMENTED as `SimulationClock`. | D-034, D-036, D-039 |
| Calendar | Derives year, month, day, hour and minute from the tick counter and the minutes per tick. It stores no time of its own. IMPLEMENTED as `SimulationCalendar`, which converts elapsed minutes into a `SimulationDateTime`. | D-034, D-035, D-036 |
| Lifecycle state | One of READY, RUNNING, PAUSED, STOPPED and FAILED. IMPLEMENTED as `EngineStatus` and `EngineLifecycle`, without thread ownership. | D-032, D-040, D-050 |
| Simulation system | A unit of simulation behaviour with a unique, stable string identifier. It executes once per tick and receives a `SimulationContext`. IMPLEMENTED as the `SimulationSystem` interface; `SystemSchedule` registers systems, and `TickExecutor` executes them ([Synchronous tick execution](#synchronous-tick-execution)). See [System identifiers](#system-identifiers). | D-037, D-062 |
| `SimulationContext` | What a system receives when it executes: the completed ticks, elapsed minutes, minutes per tick and calendar date-time, validated for consistency. IMPLEMENTED as a record. | D-037 |
| System schedule | The registered systems, in registration order. It cannot change after startup. IMPLEMENTED as `SystemSchedule`, which an explicit `freeze()` makes unchangeable; `SimulationEngine.start()` calls it. See [System registration](#system-registration). | D-038 |
| Command | An immutable typed record implementing `SimulationCommand`. Its constructor performs structural validation. | D-041 |
| Command queues | A control queue and a simulation queue, each a bounded `LinkedBlockingQueue`. | D-043, D-044, D-045 |
| Command processor | Takes commands from the queues within the per-boundary limits, validates them in context, and applies or rejects them. | D-041, D-045, D-046 |
| Command result | The structured outcome of a command, delivered through a `CompletableFuture`: applied, or rejected with a reason code. | D-042, D-057, D-058 |
| Applied-command record | The order in which commands were applied, and the tick of each. | D-059 |
| Snapshot | An immutable record of engine metadata, published through an `AtomicReference`. | D-053, D-054, D-055, D-056 |
| Shutdown signal | A thread-safe, idempotent request to terminate, signalled independently of the command queues. | D-047 |
| Coordination lock | A `ReentrantLock` whose `Condition` waits cover both queues, the pacing deadline and shutdown. | D-048 |
| Random source | The dedicated, seeded source of all simulation randomness. | D-060 |
| Event | A lightweight immutable record of something that happened in the simulation. | D-065 |
| Event history | A bounded in-memory history of events. | D-066 |
| Metrics | Engine-level and per-system performance measurements. | D-067 |
| Monotonic time source | The real-time reading that pacing uses: nanoseconds from an arbitrary origin, compared only by subtraction. It is separate from simulated time and never feeds simulation decisions. IMPLEMENTED as the `MonotonicTimeSource` interface and the `SystemMonotonicTimeSource` adapter, which returns `System.nanoTime()`. `TickPacer` reads a `MonotonicTimeSource`. `SimulationEngine` receives one and passes it to its `TickPacer` without reading it; `Main` does not create an engine yet. | D-033, D-067 |
| Tick pacer | The fixed-rate pacing arithmetic: the period, each tick's deadline, the remaining wait and overrun detection, measured on a monotonic time source. It neither waits nor runs ticks. IMPLEMENTED as `TickPacer`; `SimulationEngine` creates one, and nothing drives it yet. See [Fixed-rate pacing arithmetic](#fixed-rate-pacing-arithmetic). | D-033, D-064 |
| Simulation engine | Creates and owns the lifecycle, tick counter, schedule, tick executor and pacer of one engine instance. Callers construct it, register systems through it and start it. IMPLEMENTED as `SimulationEngine`: construction, registration and the startup transition only. See [Engine construction](#engine-construction) and [Startup](#startup). | D-038, D-050, D-063, D-064 |

### System identifiers

**CONFIRMED** by the owner on 2026-12-25, settling the identifier format that D-062 left to task 1.3.4. The identifier a system returns from `SimulationSystem.id()` is:

- non-null and non-blank;
- stable;
- unique among the registered systems;
- in lowercase kebab-case: it matches `[a-z][a-z0-9]*(?:-[a-z0-9]+)*`.

The format means an identifier starts with an ASCII lowercase letter and contains only ASCII lowercase letters and digits, with single hyphens between non-empty segments, for example `environment`, `human-needs`, `system2` or `resource-2`. Uppercase letters, surrounding or embedded whitespace, underscores, leading, trailing or consecutive hyphens, a leading digit, other punctuation and non-ASCII letters are rejected. Identifiers are not trimmed or normalized.

**IMPLEMENTED** in `SystemSchedule.register` (task 1.3.5). `SimulationSystem` itself does not check identifiers. The schedule rejects null, blank and badly formatted identifiers and duplicates, as listed in [System registration](#system-registration), using the identifier that `id()` returns when the system is registered. It does not detect an identifier that changes after registration: keeping it stable is the responsibility of the `SimulationSystem` implementation.

### System registration

**IMPLEMENTED** in `SystemSchedule` (task 1.3.5). `SimulationEngine.registerSystem` passes each system to its own schedule ([Engine construction](#engine-construction)). `register(SimulationSystem)` makes these checks in this order and throws on the first that fails. A failed registration leaves the registered systems and their order unchanged. The reasons are `SystemScheduleRejection` constants ([Rejections](#rejections)).

| Check | Failure | Reason | Message starts with |
|---|---|---|---|
| The schedule is not frozen | `IllegalStateException` | `FROZEN` | `System schedule is frozen` |
| The system is not null | `IllegalArgumentException` | `MISSING_SYSTEM` | `System must not be null` |
| The identifier is not null | `IllegalArgumentException` | `MISSING_IDENTIFIER` | `System identifier must not be null` |
| The identifier is not blank | `IllegalArgumentException` | `BLANK_IDENTIFIER` | `System identifier must not be blank` |
| The identifier has the [identifier format](#system-identifiers) | `IllegalArgumentException` | `INVALID_IDENTIFIER` | `Invalid system identifier` |
| No registered system has the identifier | `IllegalArgumentException` | `DUPLICATE_IDENTIFIER` | `Duplicate system identifier` |

- Because the frozen check comes first, a frozen schedule rejects every registration with `IllegalStateException`, even a null system or an invalid identifier.
- A new schedule is empty and not frozen. `freeze()` is permanent and idempotent, an empty schedule can be frozen, and `isFrozen()` reports the state.
- `systems()` returns an unmodifiable snapshot in registration order. A snapshot returned earlier does not change when more systems are registered.
- Registering and freezing never execute a system. The schedule does not advance time, manage threads or execute systems.
- `SimulationEngine.start()` calls `freeze()` ([Startup](#startup)), so every registration through an engine after its startup is rejected with `FROZEN` (AC-ENGINE-10).

### Commands in Milestone 1.3

| Command | Queue | Source |
|---|---|---|
| pause, resume | Control | FR-TIME-005 |
| step | Control | FR-TIME-006, D-051 |
| speed | Control | FR-TIME-003, FR-PLAYER-002, D-052 |
| stop | Control command or the shutdown signal ([OQ-031](../scope.md#open-questions)) | FR-TIME-005, D-047 |

Inferred from D-050: `start` is the synchronized startup operation, not a queued command. Inferred: Milestone 1.3 defines no simulation-queue commands. Player-influence commands arrive with Milestone 1.16, so tests exercise the simulation queue with test-only commands.

A rejection needs a reason code for each of these causes. The code names and the final set are PROPOSED in task 1.3.8.

- The command's queue is full (D-044).
- The command is not valid in the current lifecycle state (D-041).
- A contextual argument check fails (D-041). The speed values that are allowed are [OQ-032](../scope.md#open-questions).
- The engine is shutting down or has terminated (D-032, D-047).

## System behaviour

### Tick execution

Each tick runs these steps in order (D-039):

1. **Process commands.** Take up to the control limit from the control queue, then up to the simulation limit from the simulation queue, each in FIFO order (D-045, D-046). Validate each command in the current context, then apply it or reject it with a reason code (D-041, D-057). Record each applied command with its order and tick (D-059). Complete each result so that caller code cannot block the simulation thread (D-058).
2. **Execute systems.** Run every registered system once, in registration order, each with a `SimulationContext` (D-037, D-038). Every system in the tick observes the tick counter's value from before the advance.
3. **Advance the clock.** After every system has succeeded, increase the tick counter by one (D-039).
4. **Publish a snapshot** of the new tick (D-055).
5. **Apply pacing.** Wait for the next real-time deadline, while staying responsive to commands and shutdown (D-033, D-048).

Inferred from [INV-007](../scope.md#state-invariants): when command processing leaves the engine in a state other than RUNNING, for example after an applied pause, steps 2 to 4 do not run for that tick.

The first tick executes at tick 0, which is Year 1, Month 1, Day 1, 00:00 (D-036). When it completes, the counter is 1, which is 00:10 at the default of 10 minutes per tick.

### Synchronous tick execution

**IMPLEMENTED** in `TickExecutor` (task 1.3.6). It runs steps 2 and 3 of [Tick execution](#tick-execution) for one tick, on the calling thread and without the simulation thread. Command processing (step 1, task 1.3.8), snapshot publication (step 4, task 1.3.11) and pacing (step 5, task 1.3.7) are not implemented; the pacing arithmetic exists separately in `TickPacer` ([Fixed-rate pacing arithmetic](#fixed-rate-pacing-arithmetic)), and nothing connects it to `TickExecutor`. `SystemSchedule` decides which systems run and in what order; `TickExecutor` only coordinates their execution.

`TickExecutor(SimulationClock, EngineLifecycle, SystemSchedule)` receives existing instances through its constructor (D-064) and creates none of its own. All three are required: a null one is rejected with `IllegalArgumentException`, whose reason is `TickExecutorRejection.MISSING_CLOCK`, `MISSING_LIFECYCLE` or `MISSING_SCHEDULE` and whose message starts with `Simulation clock must not be null`, `Engine lifecycle must not be null` or `System schedule must not be null`. Constructing an executor does not advance time, execute a system, start the lifecycle or freeze the schedule.

`executeTick()` first checks its preconditions, in this order, outside the failure handling. The reasons are `TickExecutorRejection` constants.

| Check | Failure | Reason | Message starts with |
|---|---|---|---|
| The lifecycle is RUNNING | `IllegalStateException` | `NOT_RUNNING` | `Cannot execute tick from` |
| The schedule is frozen | `IllegalStateException` | `SCHEDULE_NOT_FROZEN` | `System schedule must be frozen` |

A failed precondition changes nothing: the engine does not move to FAILED, no system runs, and the clock and schedule are unchanged. A FAILED or STOPPED engine therefore runs no further ticks. A tick while PAUSED is rejected as well; stepping while PAUSED arrives with task 1.3.10 (D-051).

A successful tick then:

1. Reads the completed ticks, elapsed minutes and minutes per tick from the clock.
2. Converts the elapsed minutes into a calendar date-time with `SimulationCalendar`.
3. Builds one immutable `SimulationContext` from them.
4. Runs every system of the schedule once, sequentially and in registration order, giving each the same context instance.
5. Advances the clock by one tick, after the last system has returned.

The lifecycle stays RUNNING. Every system sees the time from before the advance, and each later tick builds its own context. A frozen empty schedule is valid, and its tick still advances the clock.

Failure handling covers steps 1 to 5 (D-040):

- A `RuntimeException` or `Error` thrown in any of them ends the tick at once. No later system runs, the lifecycle is moved to FAILED, and the original throwable is rethrown unchanged.
- The tick count stays at its value before the tick. A failure before the advance never reaches it, and an advance that would overflow leaves the clock unchanged, because `SimulationClock.advance()` is failure-atomic.
- Ticks completed earlier are kept, and nothing that a system changed is rolled back.
- For an `Error`, moving to FAILED is attempted before the error propagates. There is no claim of recovery from fatal JVM failures.
- No failure cause is stored. Structured failure reporting is not implemented; the failure information in snapshots belongs to task 1.3.11.

A system succeeds when `execute` returns normally. An exception it throws is a technical failure. An unsuccessful domain outcome, such as a human failing to find food, a depleted resource or a rejected trade, is a normal result of the simulation and not a system failure. `SimulationSystem` returns no result value.

### Running and pacing

- At a speed of S ticks per second, the pacing period is 1/S seconds, in whole nanoseconds (FR-TIME-003, D-033; see [Fixed-rate pacing arithmetic](#fixed-rate-pacing-arithmetic)).
- Pacing is fixed-rate. It never skips or merges ticks, never catches up, and accumulates no timing debt. Overruns are recorded in the metrics (D-033, D-067).
- **CONFIRMED** formalization of D-033, approved by the owner on 2026-12-25 with increment 1.3.7.2: each tick's deadline is one period after that tick's actual start. After an overrun, or a late start, the schedule restarts from the actual start, so no debt carries forward. This replaces the earlier PROPOSED formalization, in which each deadline was one period after the previous deadline. The rules are in [Fixed-rate pacing arithmetic](#fixed-rate-pacing-arithmetic).
- Pacing reads real time. Real-time measurements never feed simulation decisions (D-067, NFR-DET-002).
- Real time comes from a `MonotonicTimeSource`, IMPLEMENTED in increment 1.3.7.1 ([architecture](../../architecture.md#simulation-time-lifecycle-and-context)). `TickPacer` reads it (increment 1.3.7.2). The engine loop that waits for the deadline and drives `TickPacer` is not implemented.
- A speed change alters the pacing period only. Minutes per tick stay constant for the engine instance (D-052).

### Fixed-rate pacing arithmetic

**IMPLEMENTED** in `TickPacer` in `com.theworld.simulation.pacing` (increment 1.3.7.2). Its tests passed in CI run 51813301935, and a local mutation run on 2026-12-26 killed all 23 of its mutants. The rules below are **CONFIRMED** by the owner (2026-12-25).

`TickPacer` is the deterministic arithmetic behind step 5 of [Tick execution](#tick-execution), and nothing more. It does not own or advance simulated time. It does not execute systems, create threads, sleep, block, process commands, publish snapshots or change the lifecycle. Waiting for the deadline while staying responsive to commands and shutdown (D-048) belongs to the engine loop, which is not implemented.

A `TickPacer` belongs to a single thread, the simulation thread once the engine exists. It is not thread-safe. Pacers that share one time source keep separate state.

**Construction.** `TickPacer(int ticksPerSecond, MonotonicTimeSource monotonicTimeSource)` receives its time source through its constructor (D-064) and does not read it. The checks run in this order, and their reasons are `TickPacerRejection` constants:

| Check | Failure | Reason | Message starts with |
|---|---|---|---|
| `ticksPerSecond` is positive | `IllegalArgumentException` | `TICKS_PER_SECOND_NOT_POSITIVE` | `Ticks per second must be positive` |
| The time source is not null | `IllegalArgumentException` | `MISSING_TIME_SOURCE` | `Monotonic time source must not be null` |

**Period.** `periodNanos()` returns `Math.max(1L, 1_000_000_000L / ticksPerSecond)`: the whole nanoseconds per tick, truncated, with a minimum of 1 ns. Every positive `int` speed is accepted. Every speed from 1,000,000,000 ticks per second up has the 1 ns period; that is a limit of the representation, not a guarantee that the engine can run that fast. A pacer's period never changes. Runtime speed changes are deferred to task 1.3.10 (D-052). The period is real time only: `TickPacer` has no access to minutes per tick, which stay separate (D-034).

**States.**

| State | `isTickInProgress()` | `remainingNanos()` |
|---|---|---|
| Initial: no tick has begun | `false` | 0, without reading the time source. No deadline exists. |
| Active: a tick has begun and not ended | `true` | The time until the tick's deadline, or 0 once the deadline is reached |
| Between ticks: the last tick has ended | `false` | The time until the ended tick's deadline, or 0 once the deadline is reached |

**Operations.**

- `beginTick()` is rejected with `IllegalStateException`, with the reason `TICK_IN_PROGRESS` and a message starting `Tick already in progress`, while a tick is in progress; it does not read the time source in that case. Otherwise it reads the time source once. After the first tick, it is rejected with `IllegalStateException`, reason `TICK_NOT_DUE`, starting `Next tick is not due`, while the previous tick's deadline is still ahead. A tick may begin exactly at the deadline or later, and the first tick may begin at once. It then sets the deadline to that reading plus the period, and the tick is in progress.
- `endTick()` is rejected with `IllegalStateException`, reason `NO_TICK_IN_PROGRESS`, starting `No tick in progress`, when no tick is in progress, without reading the time source. Otherwise it reads the time source once, ends the tick and keeps the tick's deadline. It returns `true` when the tick ended after its deadline, an overrun. A tick that ends exactly at its deadline is not an overrun.
- `remainingNanos()` returns the time until the current deadline, never less than 0. It changes no state, and calling it before the first tick establishes no deadline.
- `isTickInProgress()` reports whether a tick is in progress.
- A rejected operation changes nothing: not the tick in progress, the deadline or the period.
- A failure of the time source, whether a `RuntimeException` or an `Error`, propagates unchanged from `beginTick()`, `endTick()` or `remainingNanos()`, and leaves the pacer as it was, with no partial transition.
- `TickPacer` does not handle engine failure. How the engine reacts to a failure while pacing is part of the engine integration, which is future work.

**Fixed-rate rule.**

- A tick's deadline is its actual start plus one period. Ticks that begin at their deadlines begin one period apart, whatever their execution times: the execution time comes out of the waiting budget, and after a timely tick ends, `remainingNanos()` is the unused part of the period.
- After an overrun, the next tick may begin immediately, and its deadline is one period after its own actual start.
- A tick that begins later than its predecessor's deadline, for any reason, is rebased the same way: its deadline is one period after its actual start. The late start does not change the previous tick's result, and is not itself an overrun.
- No timing debt carries forward. There are no catch-up ticks, and no tick is skipped or merged.
- For example, at a period of 500 ns, a tick that begins at 0 and ends at 700 overruns. The next tick may begin at 700, with a deadline of 1,200; if it ends at 800, 400 ns of waiting remain.
- `endTick()` reports each overrun individually. Persistent overrun counts and metrics are deferred to task 1.3.12 (D-067).
- These rules are arithmetic on the time source's readings. When the threaded engine actually begins each tick depends on operating-system scheduling: a late wake-up moves every later deadline by the delay. Scheduling behaviour is verified only once the engine thread exists.

**Timestamps.** Readings are signed `long` nanoseconds from an arbitrary origin, and `TickPacer` treats them as opaque. A reading may be negative, and adding the period to it may wrap past `Long.MAX_VALUE`. `TickPacer` compares readings only by subtraction, so its results depend only on the differences between readings, as long as every interval it compares fits in a non-negative `long` (about 292 years). This wraparound concerns real-time readings, not simulated time: `SimulationClock` keeps its checked arithmetic and fails on overflow, while `TickPacer` uses ordinary `long` arithmetic.

### Pausing and stepping

- While PAUSED, no tick runs, and the tick counter advances only through accepted step commands ([INV-007](../scope.md#state-invariants), D-051).
- Each accepted step runs one complete tick through the same steps as a running tick (D-051).
- The simulation thread waits on the coordination condition and wakes for commands or shutdown (D-048).

### Engine construction

**IMPLEMENTED** in `SimulationEngine` in `com.theworld.simulation.engine` (increment 1.3.7.3). It covers construction and registration only. The engine does not run yet.

`SimulationEngine(SimulationConfig, MonotonicTimeSource)` receives the validated configuration and a real-time source through its constructor (D-064). It creates and owns one instance of each of these, in this order:

1. `EngineLifecycle`, which starts READY;
2. `SimulationClock`, from the configuration, at zero completed ticks;
3. `SystemSchedule`, empty and not frozen;
4. `TickExecutor`, over that clock, lifecycle and schedule;
5. `TickPacer`, from the configured ticks per second and the time source.

The engine exposes none of them, and separate engines share none of them.

**Validation.** The engine does not check its arguments itself; the owner settled this on 2026-12-26 (`7e8bdc5`). The components it creates reject what they cannot use:

| Argument | Rejected by | Failure | Reason | Message starts with |
|---|---|---|---|---|
| A null configuration | `SimulationClock` | `IllegalArgumentException` | `SimulationClockRejection.MISSING_CONFIG` | `Simulation config must not be null` |
| A null time source | `TickPacer` | `IllegalArgumentException` | `TickPacerRejection.MISSING_TIME_SOURCE` | `Monotonic time source must not be null` |

`SimulationConfig` guarantees positive values, and `TickPacer` checks the ticks per second again. A rejected construction creates no engine and does not read the time source.

**Construction effects.** Constructing an engine does not read the time source, start the lifecycle, freeze the schedule, execute a system, advance the clock or create a thread.

**Operations.**

- `status()` returns the lifecycle's current status, READY after construction and RUNNING after startup, and changes nothing.
- `registerSystem(SimulationSystem)` registers a system with the engine's schedule under the [System registration](#system-registration) rules, and throws what `SystemSchedule.register` throws. Registration neither executes the system nor changes the status, and a rejected registration keeps the earlier ones.
- `start()` moves the engine from READY to RUNNING and freezes its schedule ([Startup](#startup)).
- The three operations share one lock ([Startup](#startup)). The engine has no other public operation yet: no pause, resume, stop, step, shutdown or snapshot.

### Startup

- A new engine is READY. Systems are registered before startup, and the schedule cannot change after it (D-038). A new `SimulationEngine` is READY and accepts registrations ([Engine construction](#engine-construction)).
- Startup and initialization are synchronized (D-050). Inferred: the start operation returns once the simulation thread has finished initializing, and the engine is then RUNNING.
- After startup, only the simulation thread changes the lifecycle state (D-050).

**IMPLEMENTED** in `SimulationEngine.start()` (increment 1.3.7.4): the synchronized lifecycle transition and the freezing of the schedule, and nothing else. There is no simulation thread yet, so startup has no thread to start or initialize and no initialization handshake, and no thread owns the lifecycle after startup. Those parts of D-050 are not implemented. The simulation platform thread is the next increment, 1.3.7.5.

`start()` runs on the calling thread:

1. It acquires the engine's lock.
2. It calls `EngineLifecycle.start()`, which moves READY to RUNNING.
3. It calls `SystemSchedule.freeze()`.
4. It releases the lock in a `finally` block, so the lock is released whether the operation returns or throws.

**Shared lock.** The engine creates one `ReentrantLock` in its constructor. `start()`, `status()` and `registerSystem` each acquire it for the whole operation and release it in a `finally` block. A start therefore never overlaps a registration or a status read: a registration in progress finishes before startup proceeds, and a registration that acquires the lock after startup sees a frozen schedule. A rejected operation releases the lock as well, so callers on other threads can proceed. The lock has no `Condition`, and it is not the coordination of D-048 (task 1.3.9), which is not implemented.

**Delegated validation.** The engine makes no checks of its own. The lifecycle and the schedule reject what they do not accept, with their own reasons ([Rejections](#rejections)):

| Operation | Rejected when | Rejected by | Failure | Reason | Message starts with |
|---|---|---|---|---|---|
| `start()` | The engine is not READY | `EngineLifecycle.start()` | `IllegalStateException` | `EngineLifecycleRejection.CANNOT_START` | `Cannot start from`, followed by the status |
| `registerSystem` | The engine has started | `SystemSchedule.register` | `IllegalStateException` | `SystemScheduleRejection.FROZEN` | `System schedule is frozen` |

`d412ab9` also checked for a frozen schedule in `registerSystem`, before acquiring the lock. `dd74778` removed that check, because `SystemSchedule.register` makes the same check first, under the lock.

**Effects.**

- A successful start leaves the engine RUNNING with its schedule frozen. The freeze is permanent: no operation unfreezes the schedule, and every later registration is rejected with `FROZEN` before any other check, even a null system or an invalid identifier.
- A rejected start changes nothing. The engine stays RUNNING, and registration stays closed.
- A rejected registration before startup does not prevent startup.
- Startup does not read the time source, execute a system, advance the clock, run a tick, drive the pacer or create a thread.
- Separate engines start independently. Starting one engine leaves another READY and open to registration.

### Shutdown

- Shutdown is a thread-safe, idempotent signal that does not go through the command queues (D-047).
- An active tick finishes, including its snapshot publication. Pending commands are then resolved, each future completing with a rejection reason. The thread terminates, and the engine is STOPPED unless it has already FAILED (D-047, D-057).
- Inferred: commands submitted after shutdown are rejected at once, because no future may stay incomplete.
- The application waits for engine termination for a bounded time, provisionally 10 seconds (D-070). If the wait expires, the application reports that termination did not complete. It never claims that an uncooperative system was terminated safely.

## State transitions

```mermaid
stateDiagram-v2
    [*] --> READY
    READY --> RUNNING: start (synchronized startup)
    RUNNING --> PAUSED: pause
    PAUSED --> RUNNING: resume
    PAUSED --> PAUSED: step (one complete tick)
    READY --> STOPPED: stop
    RUNNING --> STOPPED: stop or shutdown
    PAUSED --> STOPPED: stop or shutdown
    READY --> FAILED: fail
    RUNNING --> FAILED: unexpected exception
    PAUSED --> FAILED: unexpected exception during a step
    STOPPED --> [*]
    FAILED --> [*]
```

| From | Event | To | Source |
|---|---|---|---|
| READY | start | RUNNING | FR-TIME-005, D-050 |
| RUNNING | pause | PAUSED | FR-TIME-005 |
| PAUSED | resume | RUNNING | FR-TIME-005 |
| PAUSED | step | PAUSED, one tick later | FR-TIME-006, D-051 |
| READY | stop | STOPPED | [Lifecycle operation rules](#lifecycle-operation-rules) |
| RUNNING or PAUSED | stop or shutdown | STOPPED | FR-TIME-005, D-047 |
| READY | fail | FAILED | [Lifecycle operation rules](#lifecycle-operation-rules) |
| RUNNING or PAUSED | unexpected exception | FAILED | FR-TIME-011, D-040 |
| STOPPED or FAILED | stop | Unchanged; the stop does nothing | [Lifecycle operation rules](#lifecycle-operation-rules) |
| STOPPED or FAILED | anything else | Unchanged; the other lifecycle operations are rejected, and so are commands | FR-TIME-010, D-032 |

### Lifecycle operation rules

**CONFIRMED** by the owner on 2026-12-25, and IMPLEMENTED in `EngineStatus` and `EngineLifecycle` (task 1.3.3). They settle the lifecycle parts of [OQ-031](../scope.md#open-questions).

- Start is accepted only from READY, pause only from RUNNING, and resume only from PAUSED.
- Stop is accepted from every non-terminal state, READY included. Stopping a STOPPED or FAILED engine does nothing, so a repeated stop is idempotent and a failed engine stays FAILED.
- Fail is accepted from every non-terminal state.
- Every other operation, including a redundant one such as pause while PAUSED, throws `IllegalStateException` and leaves the state unchanged. The reason is the `EngineLifecycleRejection` `CANNOT_START`, `CANNOT_PAUSE` or `CANNOT_RESUME` for a rejected start, pause or resume, and `INVALID_TRANSITION` for a fail from a terminal state.
- Transition validity is decided in one place, `EngineStatus.canTransitionTo`. It rejects a null target with `IllegalArgumentException`, reason `EngineLifecycleRejection.MISSING_TARGET_STATUS`.
- The lifecycle has no thread coordination yet. Ownership by the simulation thread (D-050) arrives with task 1.3.7.

These rules govern the lifecycle operations, not commands. Which commands the engine accepts in each state, and the reason codes for rejected ones, belong to command processing (task 1.3.8).

These cases are still open ([OQ-031](../scope.md#open-questions)): step while READY or RUNNING; shutdown before start; speed in each state; command acceptance and rejection in each state, including redundant commands; whether a failure during startup initialization ends in FAILED; and whether `stop` uses the shutdown signal.

## Configuration

The values are recorded in the [provisional parameters](../scope.md#provisional-parameters). Which provisional defaults become JSON configuration is [OQ-033](../scope.md#open-questions).

| Parameter | Value | Status | Notes |
|---|---|---|---|
| Minutes per tick (`minutesPerTick`) | 10 | CONFIRMED (D-023); IMPLEMENTED in `SimulationConfig` | Constant for an engine instance (D-052). Supported values: [OQ-030](../scope.md#open-questions). |
| Initial speed (`ticksPerSecond`) | 1 | IMPLEMENTED default | Changeable at runtime (D-052). Allowed values: [OQ-032](../scope.md#open-questions). |
| Simulation queue capacity | 1,024 | CONFIRMED provisional default (D-046) | |
| Control queue capacity | 64 | CONFIRMED provisional default (D-046) | |
| Simulation commands per execution boundary | 128 | CONFIRMED provisional default (D-046) | |
| Control commands per execution boundary | 64 | CONFIRMED provisional default (D-046) | |
| Event history capacity | 1,024 events | CONFIRMED provisional default (D-066) | |
| Engine termination wait | 10 seconds | CONFIRMED provisional default (D-070) | |
| Random seed | TBD | OPEN | Source: [OQ-033](../scope.md#open-questions) |

At the default configuration, a day is 144 ticks, a month 4,320 ticks and a year 51,840 ticks (D-035).

## System interactions

| Interacts with | Direction | Detail |
|---|---|---|
| Configuration | Engine reads | The validated `SimulationConfig` (`minutesPerTick`, `ticksPerSecond`) is passed in through the constructor (D-064, [NFR-CFG-001](../scope.md#non-functional-requirements)). |
| CLI | CLI calls the engine | A dedicated parser turns text into engine operations (D-069). The CLI reads snapshots and uses standard Java input and output (D-068). The engine has no dependency on the CLI ([NFR-ARCH-001](../scope.md#non-functional-requirements)). |
| Later simulation systems | Register with the engine | Systems from Milestone 1.4 onward register at explicit positions in the schedule. See the [architecture](../../architecture.md#simulation-system-scheduling). |
| Persistence (Milestone 1.17) | Reads engine state | A save must preserve simulation time and the generator state ([FR-PERSIST-005](../scope.md#persistence), [OQ-019](../scope.md#open-questions)). |
| Observability | Engine writes | Events, metrics and SLF4J logging. |

## Error handling

| Failure | Behaviour | Source |
|---|---|---|
| Invalid configuration | Startup stops with a clear error before the engine is created, as today. | NFR-CFG-001 |
| Structurally invalid command arguments | The command's constructor throws, so nothing is submitted. | D-041 |
| A command that is invalid in the current context | Rejected with a reason code; the state is unchanged. | D-041, D-057 |
| A full queue | Rejected immediately; the caller is not blocked. | D-044, D-057 |
| A duplicate system identifier, or registration after startup | Registration fails: `SystemSchedule.register` throws `IllegalArgumentException` for a duplicate and `IllegalStateException` once the schedule is frozen ([System registration](#system-registration)). `SimulationEngine.start()` freezes the schedule ([Startup](#startup)). | D-038, D-062 |
| An unexpected exception during execution | The engine moves to FAILED. The remaining systems in the tick do not run and the counter does not advance. A failure status is published without exposing partially modified state, and the last valid snapshot is preserved. There is no rollback. IMPLEMENTED in `TickExecutor` except the snapshot parts, which need task 1.3.11 ([Synchronous tick execution](#synchronous-tick-execution)). | D-040, D-055 |
| A result callback that blocks or throws | It does not block or fail the simulation thread. | D-058 |
| The termination wait expires | The application reports it and does not claim a forced termination. | D-070 |

### Rejections

**IMPLEMENTED** in `com.theworld.validation` and the reason enums ([D-074](../../decisions/README.md#d-074-typed-rejection-reasons), `e6147b8`). Every rejection this specification documents is thrown as one of two exception types:

| Kind | Exception | Extends |
|---|---|---|
| `ARGUMENT` | `RejectedArgumentException` | `IllegalArgumentException` |
| `STATE` | `RejectedStateException` | `IllegalStateException` |

- Each enforcing class has a public enum of its reasons in its own package, implementing `RejectionReason`. In the simulation packages these are `SystemScheduleRejection`, `TickExecutorRejection`, `EngineLifecycleRejection` (also used by `EngineStatus`), `SimulationContextRejection`, `SimulationClockRejection`, `SimulationCalendarRejection`, `SimulationDateTimeRejection` and `TickPacerRejection`. In configuration they are `SimulationConfigRejection` and `ConfigLoaderRejection`.
- Each reason declares its kind and its stable message. The reason creates its own exception, so the kind decides the type and a throw site cannot pair a reason with the wrong type.
- The exception's message is the reason's message followed by an optional detail, such as the status in `Cannot start from RUNNING`. `reason()` returns the reason, so callers can branch on it instead of parsing the message.
- The exceptions' constructors are package-private. An architecture rule forbids any class outside `com.theworld.validation` from constructing an `IllegalArgumentException` or `IllegalStateException`.
- Exceptions the JDK raises, such as the `ArithmeticException` of a clock overflow, keep their JDK types.
- Command rejection results (D-057) are a separate mechanism. Whether they reuse `RejectionReason` is decided in task 1.3.8.

## Concurrency and determinism

| Thread | Does | Must not |
|---|---|---|
| Simulation thread: one dedicated platform thread (D-049) | Writes all mutable simulation state (D-063): the tick counter, the lifecycle after startup (D-050), the applied-command record, the random source, the event history and the metrics. Processes commands, runs systems and publishes snapshots. | Hold the coordination lock while systems execute or while futures complete (D-048). Be blocked by caller callbacks (D-058). Use real-time measurements in simulation decisions (D-067). |
| Caller threads: the CLI and tests | Submit commands without blocking, start the engine, signal shutdown and read snapshots. | Mutate simulation state ([NFR-ARCH-003](../scope.md#non-functional-requirements)). |

Coordination (D-048):

- The simulation thread waits on a `Condition` of one `ReentrantLock` for a command in either queue, the pacing deadline, or shutdown.
- No notification is lost. A submission or shutdown signal that arrives between the thread checking its conditions and starting to wait still wakes it.
- Every wake-up re-checks the conditions, so spurious wake-ups cause no errors.

Determinism (D-061):

- The same implementation, configuration, seed and applied command sequence produce the same results.
- Order comes from registration order (D-038), FIFO queues with control priority and fixed per-boundary limits (D-045, D-046), and the applied-command record (D-059). Randomness comes only from the seeded random source (D-060), and real-time measurements never influence the simulation (D-067).
- The tick at which a command arrives depends on real time. That is why determinism is defined over the applied command sequence, which D-059 records together with each command's tick.
- Guarantees across platforms and JDK builds are [OQ-020](../scope.md#open-questions).

## Performance considerations

- The engine has no numeric performance targets. Phase 1 targets are [OQ-024](../scope.md#open-questions).
- The per-boundary limits bound the command-processing work in each tick (D-046), and Milestone 1.3 snapshots carry metadata only (D-056).
- An overrun is recorded, not compensated (D-033).
- The cost of full-world snapshots at Standard and Stress scale is [OQ-021](../scope.md#open-questions).

## Persistence

Milestone 1.3 adds nothing to saves. Later, [FR-PERSIST-005](../scope.md#persistence) requires a save to preserve simulation time, for which the tick counter is the authoritative value (D-034), and the random source state ([OQ-019](../scope.md#open-questions)).

## Observability

| Concern | Milestone 1.3 behaviour | Source |
|---|---|---|
| Events | Lightweight immutable events, kept in a bounded in-memory history with a provisional capacity of 1,024. The engine event types are PROPOSED in task 1.3.12. | D-065, D-066 |
| Metrics | Engine-level measurements, including the overrun count, and per-system measurements keyed by system identifier. The full metric set is [OQ-023](../scope.md#open-questions). The CLI `metrics` command displays them. | D-033, D-062, D-067 |
| Logging | SLF4J and Logback, as today. The structured format is [OQ-022](../scope.md#open-questions). | D-029 |
| Inspection | The CLI `status`, `time` and `tick` commands read the latest snapshot. | NFR-ARCH-004, FR-PLAYER-008 |

## Edge cases

| Situation | Expected behaviour | Source |
|---|---|---|
| A pause arrives while a tick executes | The tick completes. The pause applies at the next boundary, and no further tick runs. | D-039, NFR-ARCH-003 |
| Control and simulation commands are pending together | Control commands are processed first, then simulation commands, each queue in FIFO order and within its limit. | D-045, D-046 |
| More commands are pending than the limit | The excess stays queued, in order, for the next boundary. | D-046 |
| A queue is full | The command is rejected immediately with a reason code. | D-044, D-057 |
| A tick overruns its period | The next tick starts without waiting. There is no catch-up burst, and the overrun is recorded. | D-033 |
| The speed changes during a pacing wait | The period changes and minutes per tick do not. When the change affects the current wait is settled in task 1.3.10. | D-052 |
| Several step commands are queued while paused | Each accepted step runs one complete tick. How many run per boundary is settled in task 1.3.10. | D-051 |
| A system throws during a step | The engine moves to FAILED, as for a running tick. | D-040, D-051 |
| Shutdown is signalled during a tick | The tick finishes and publishes. Pending commands are resolved, and the engine is STOPPED. | D-047 |
| Shutdown is signalled twice, or from two threads | Same effect as signalling it once. | D-047 |
| A command is submitted to a STOPPED or FAILED engine | Inferred: rejected at once with a reason code. | D-032, D-044, D-057 |
| Commands are pending when the engine fails | Inferred: resolved with a rejection, as at shutdown. | D-040, D-047 |
| A result callback blocks | The simulation thread is unaffected. | D-058 |
| Stop before start | The lifecycle moves from READY to STOPPED. | [Lifecycle operation rules](#lifecycle-operation-rules) |
| Shutdown before start, or step while RUNNING | Open: [OQ-031](../scope.md#open-questions). | |
| Minutes per tick that do not divide a day evenly | Open: [OQ-030](../scope.md#open-questions). The implemented calendar accepts them and derives dates from the total elapsed minutes. | |
| A very large tick counter | `SimulationClock` uses checked arithmetic. An advance whose tick count or elapsed minutes would overflow a `long` throws `ArithmeticException` and leaves the clock unchanged. The calendar converts every elapsed-minute value up to `Long.MAX_VALUE`. | D-034, task 1.3.2 |

## Testing strategy

Test levels, naming and conventions are defined in the [testing strategy](../../testing/testing-strategy.md). This section lists what the engine's tests cover.

| Category | Engine coverage |
|---|---|
| Unit tests (`*Test`) | Calendar conversion, lifecycle transitions, schedule registration, synchronous tick execution without the simulation thread, the pacing arithmetic against a controlled time source, command validation and processing order, snapshot immutability, random source reproducibility, event history bounds, and the CLI parser. |
| Concurrency integration tests (`*IT`) | The threaded engine: pacing, coordination, shutdown and result-delivery isolation. Tests wait on observable conditions such as latches and published snapshots, never on fixed sleeps (D-071). `SimulationEngineStartupIT` (increment 1.3.7.4) covers startup and registration called from several caller threads; the threaded engine itself is not implemented yet. **PROPOSED:** pacing tests use a controllable time source. The `ManualMonotonicTimeSource` test fixture provides one (increment 1.3.7.1); the pacing arithmetic tests of increment 1.3.7.2 use it and `FaultyMonotonicTimeSource`, without threads. |
| Determinism tests | Repeated runs with the same configuration, seed and applied command sequence (AC-ENGINE-37, AC-ENGINE-38). |
| State invariant tests | [INV-007](../scope.md#state-invariants) after every tick of the pause and step scenarios. |
| CLI tests | The parser on its own, and the CLI driven through in-memory input and output streams. |

## Acceptance criteria

**PROPOSED.** These criteria were derived from the CONFIRMED decisions at the owner's request and await owner review. "Provisional" values come from the [provisional parameters](../scope.md#provisional-parameters). Tasks refer to the [implementation plan](../milestones/1.3-core-simulation-engine.md), which lists the tests that verify each criterion of a completed task.

### Clock and calendar criteria

| ID | Criterion | Covers | Task |
|---|---|---|---|
| AC-ENGINE-01 | At tick 0 the calendar reads Year 1, Month 1, Day 1, 00:00. | FR-TIME-009; D-036 | 1.3.2 |
| AC-ENGINE-02 | At 10 minutes per tick: tick 1 is Year 1, Month 1, Day 1, 00:10; tick 143 is Day 1, 23:50; tick 144 is Day 2, 00:00; tick 4,320 is Month 2, Day 1, 00:00; and tick 51,840 is Year 2, Month 1, Day 1, 00:00. | FR-TIME-008; D-035 | 1.3.2 |
| AC-ENGINE-03 | Every year has 360 days and there are no leap years. At the default configuration, the first tick of each year is exactly 51,840 ticks after the first tick of the previous year. | FR-TIME-008; D-035 | 1.3.2 |
| AC-ENGINE-04 | The tick counter is a `long` and is the only time value the engine advances. Converting the same tick at the same minutes per tick always gives the same date. | FR-TIME-001, FR-TIME-004; D-034 | 1.3.2 |

### Lifecycle criteria

| ID | Criterion | Covers | Task |
|---|---|---|---|
| AC-ENGINE-05 | A new engine is READY. Start moves it to RUNNING, pause moves RUNNING to PAUSED, resume moves PAUSED to RUNNING, and stop moves RUNNING or PAUSED to STOPPED. | FR-TIME-005; D-032 | 1.3.3 |
| AC-ENGINE-06 | After a successful start returns, the simulation thread has finished initialization and the engine reports RUNNING. After startup, every lifecycle change is made on the simulation thread. | FR-TIME-005; D-050 | 1.3.3, 1.3.7 |
| AC-ENGINE-07 | In STOPPED or FAILED, a start attempt fails and every submitted command is rejected with a reason code. The state does not change. | FR-TIME-010; D-032, D-057 | 1.3.3, 1.3.8 |
| AC-ENGINE-08 | When a system throws an unexpected exception, the remaining systems in that tick do not run, the tick counter does not advance, and the engine moves to FAILED. The published snapshot reports FAILED with the tick and calendar time of the last successful tick. | FR-TIME-011; D-039, D-040, D-055 | 1.3.6, 1.3.11 |

### Tick execution criteria

| ID | Criterion | Covers | Task |
|---|---|---|---|
| AC-ENGINE-09 | Every tick runs each registered system exactly once, in registration order. | FR-TIME-007; D-038 | 1.3.5, 1.3.6 |
| AC-ENGINE-10 | Registering a system whose identifier is already registered fails, and so does any registration after startup. | FR-TIME-007; D-038, D-062 | 1.3.5 |
| AC-ENGINE-11 | Within a tick, commands are processed before any system runs, and every system observes the same tick value from before the advance. The counter increases by exactly one, only after the last system succeeds, and the snapshot is published after the increase. | FR-TIME-001; D-037, D-039 | 1.3.6 |
| AC-ENGINE-12 | A tick can be executed synchronously, without the simulation thread, with the same result as on the thread. | NFR-TEST-001; D-071 | 1.3.6 |

### Pacing and speed criteria

| ID | Criterion | Covers | Task |
|---|---|---|---|
| AC-ENGINE-13 | While RUNNING at S ticks per second, with every tick finishing inside its budget, consecutive tick starts are 1/S seconds apart. | FR-TIME-003; D-033 | 1.3.7 |
| AC-ENGINE-14 | When a tick overruns its period, the next tick starts without waiting, no tick is skipped or merged, later ticks do not run early to catch up, and the overrun count increases by one. | FR-TIME-003; D-033, D-067 | 1.3.7, 1.3.12 |
| AC-ENGINE-15 | The same number of ticks gives the same calendar time at any speed and with any tick duration. | FR-TIME-004; D-033, D-034 | 1.3.7 |
| AC-ENGINE-16 | A speed change alters only the real-time period between ticks. Minutes per tick and the calendar are unchanged. | FR-TIME-002, FR-TIME-003, FR-PLAYER-002; D-052 | 1.3.10 |
| AC-ENGINE-17 | While PAUSED, the tick counter changes only through accepted steps. Each accepted step increases it by exactly one and runs every system once through the normal tick path. | FR-TIME-006, INV-007; D-051 | 1.3.10 |

### Command criteria

| ID | Criterion | Covers | Task |
|---|---|---|---|
| AC-ENGINE-18 | Submitting a command never blocks the caller. When the command's queue is full, the returned future is already completed with a rejection whose reason code identifies the full queue. | NFR-ARCH-009; D-044, D-057 | 1.3.8 |
| AC-ENGINE-19 | Every submitted command's future completes with a structured result: applied, or rejected with a machine-readable reason code. | NFR-ARCH-010; D-042, D-057 | 1.3.8 |
| AC-ENGINE-20 | Commands from the same queue are processed in submission order. At each execution boundary, pending control commands are processed before simulation commands. | NFR-ARCH-003; D-045 | 1.3.8 |
| AC-ENGINE-21 | At one execution boundary, at most the control limit (provisional 64) and the simulation limit (provisional 128) are processed. The remaining commands stay queued, in order, for the next boundary. | NFR-ARCH-003; D-046 | 1.3.8 |
| AC-ENGINE-22 | A command with structurally invalid arguments cannot be constructed. A structurally valid command that is invalid in the current context is rejected with a reason code and changes nothing. | NFR-ARCH-010; D-041, D-057 | 1.3.8 |
| AC-ENGINE-23 | Each applied command is recorded once, in application order, with the tick at which it was applied. Rejected commands are not recorded as applied. | NFR-DET-001; D-059 | 1.3.8 |
| AC-ENGINE-24 | A callback on a command result that blocks or throws does not delay or fail the simulation thread, and ticks continue on schedule. | NFR-ARCH-010; D-058 | 1.3.8 |

### Concurrency criteria

| ID | Criterion | Covers | Task |
|---|---|---|---|
| AC-ENGINE-25 | The engine runs on one dedicated platform thread, not a virtual thread, and only that thread writes simulation state. | NFR-ARCH-002; D-049, D-063 | 1.3.7 |
| AC-ENGINE-26 | A command submitted while the engine is PAUSED is processed without waiting for a timeout, and repeated runs of the test never miss a submission. | NFR-ARCH-002; D-048 | 1.3.9 |
| AC-ENGINE-27 | A system or a result callback that submits a command does not deadlock, because the coordination lock is not held while systems run or results complete. | NFR-ARCH-002; D-048, D-058 | 1.3.9 |
| AC-ENGINE-28 | Under concurrent submission from several threads, every command is either queued or rejected, and every future completes. | NFR-ARCH-009, NFR-ARCH-010; D-042, D-044 | 1.3.8, 1.3.9 |

### Shutdown criteria

| ID | Criterion | Covers | Task |
|---|---|---|---|
| AC-ENGINE-29 | A shutdown signalled during a tick lets that tick finish and publish its snapshot before the thread terminates. The engine then reports STOPPED. | NFR-ARCH-011; D-047 | 1.3.9 |
| AC-ENGINE-30 | After shutdown, every pending command and every later submission completes with a rejection reason. No future stays incomplete. | NFR-ARCH-011; D-047, D-057 | 1.3.9 |
| AC-ENGINE-31 | Signalling shutdown more than once, or from several threads at once, has the same effect as signalling it once. | NFR-ARCH-011; D-047 | 1.3.9 |
| AC-ENGINE-32 | The application's wait for engine termination ends within the provisional timeout of 10 seconds. If the engine has not terminated by then, the application reports it and does not claim a forced termination. | NFR-ARCH-011; D-070 | 1.3.9, 1.3.13 |

### Snapshot criteria

| ID | Criterion | Covers | Task |
|---|---|---|---|
| AC-ENGINE-33 | After each successful tick, the published snapshot carries the tick counter after the advance, its calendar time and the lifecycle state. | NFR-ARCH-004; D-055, D-056 | 1.3.11 |
| AC-ENGINE-34 | A command that changes the lifecycle state or the speed causes a snapshot showing the change to be published without a tick running. | NFR-ARCH-004; D-055 | 1.3.11 |
| AC-ENGINE-35 | A published snapshot never changes, and a reader can modify neither the snapshot nor any data reachable from it. | NFR-ARCH-004; D-053 | 1.3.11 |
| AC-ENGINE-36 | A reader on another thread always obtains a whole snapshot from a single publication, never fields from two different publications. | NFR-ARCH-004; D-054 | 1.3.11 |

### Determinism criteria

| ID | Criterion | Covers | Task |
|---|---|---|---|
| AC-ENGINE-37 | Two runs with the same implementation, configuration, seed and applied command sequence produce identical snapshots, apart from real-time measurements, and identical applied-command records at every tick compared. | NFR-DET-001, AC-003; D-061 | 1.3.14 |
| AC-ENGINE-38 | Running at different speeds, or with different tick durations, does not change the simulation results at a given tick. | NFR-DET-002; D-033, D-067 | 1.3.14 |
| AC-ENGINE-39 | Two random sources created with the same seed produce the same sequence. | NFR-DET-002; D-060 | 1.3.12 |

### Events and metrics criteria

| ID | Criterion | Covers | Task |
|---|---|---|---|
| AC-ENGINE-40 | The event history never holds more than its capacity (provisional 1,024 events) and keeps the most recent events. | FR-OBS-007, FR-OBS-010; D-065, D-066 | 1.3.12 |
| AC-ENGINE-41 | The metrics report engine-level measurements, including tick durations and the overrun count, and each system's execution time by system identifier. | FR-OBS-009; D-062, D-067 | 1.3.12 |

### CLI criteria

| ID | Criterion | Covers | Task |
|---|---|---|---|
| AC-ENGINE-42 | The CLI accepts start, pause, resume, stop, step, speed, status, time, tick, metrics, help and exit, and answers any other input with an error message. | FR-PLAYER-008 | 1.3.13 |
| AC-ENGINE-43 | The parser is tested without an engine. Malformed or unknown input produces an error and submits nothing. | NFR-ARCH-001; D-069 | 1.3.13 |
| AC-ENGINE-44 | pause, resume, step and speed reach the engine only as submitted commands. The CLI shows each command's result, including the reason code of a rejection. | NFR-ARCH-003, NFR-ARCH-010; D-042, D-057 | 1.3.13 |
| AC-ENGINE-45 | status, time and tick are answered from the latest published snapshot, and metrics from the published metrics, without submitting commands or waiting for the simulation thread. | NFR-ARCH-004, FR-PLAYER-008 | 1.3.13 |
| AC-ENGINE-46 | exit performs the graceful application shutdown and then ends the process. | NFR-ARCH-011; D-070 | 1.3.13 |
| AC-ENGINE-47 | The CLI uses only standard Java input and output, and the simulation keeps ticking while the CLI waits for input. | NFR-ARCH-001; D-068 | 1.3.13 |

### Test approach criteria

| ID | Criterion | Covers | Task |
|---|---|---|---|
| AC-ENGINE-48 | No correctness test depends on a fixed sleep. Tests wait on observable conditions or a controllable time source. | NFR-TEST-001; D-071 | All |

## Future extensibility

These directions come from the decisions:

- The simulation thread is a platform thread initially (D-049).
- Full-world snapshot strategies stay open until the relevant systems exist (D-056, [OQ-021](../scope.md#open-questions)).
- Full replay is deferred; Milestone 1.3 only records the applied commands (D-059).
- The persistence-compatible generator algorithm is open (D-060, [OQ-019](../scope.md#open-questions)).
- Guarantees across platforms and JDK builds are open (D-061, [OQ-020](../scope.md#open-questions)).
- There is no transactional rollback during Phase 1 (D-040).
- Parallel execution is a future direction (D-017; [architecture](../../architecture.md#future-parallelization)).

## Open questions

| ID | Topic | Affects |
|---|---|---|
| [OQ-030](../scope.md#open-questions) | Supported minutes-per-tick values for the calendar | Task 1.3.2, completed without it; the implemented calendar accepts any positive value |
| [OQ-031](../scope.md#open-questions) | Command acceptance in each lifecycle state, and lifecycle edge cases | Tasks 1.3.8, 1.3.9, 1.3.10; the lifecycle parts were settled in task 1.3.3 |
| [OQ-032](../scope.md#open-questions) | Allowed runtime speed values | Tasks 1.3.10, 1.3.13 |
| [OQ-033](../scope.md#open-questions) | Which provisional defaults become configuration, and the seed source | Tasks 1.3.8, 1.3.12 |
| [OQ-017](../scope.md#open-questions) | CLI argument syntax, output format, and behaviour after stop or failure | Task 1.3.13 |
| [OQ-023](../scope.md#open-questions) | The metric set and the remaining retention settings | Task 1.3.12 |
| [OQ-019](../scope.md#open-questions) | The persistence-compatible generator algorithm | Task 1.3.12 (abstraction only); needed by Milestone 1.17 |
| [OQ-020](../scope.md#open-questions) | Determinism across platforms and JDK builds | Not needed for Milestone 1.3 |
| [OQ-021](../scope.md#open-questions) | Full-world snapshot strategy at scale | Not needed for Milestone 1.3 |

Implementation-level design points, such as the exact pacing rule and the result-delivery mechanism, are listed with their tasks in the [implementation plan](../milestones/1.3-core-simulation-engine.md).

## Decision traceability

The owner approved these decisions on 2026-12-23. The discussion identifiers are kept as aliases.

| Alias | Decision | Topic |
|---|---|---|
| ED-001 | D-032 | Engine lifecycle |
| ED-002 | D-033 | Tick pacing |
| ED-003 | D-034 | Tick counter and calendar separation |
| ED-004 | D-035 | Simulation calendar |
| ED-005 | D-036 | Calendar epoch |
| ED-006 | D-037 | Simulation system abstraction |
| ED-007 | D-038 | System execution order |
| ED-008 | D-039 | Tick execution sequence |
| ED-009 | D-040 | Tick failure handling |
| ED-010 | D-041 | Command representation |
| ED-011 | D-042 | Command acknowledgement |
| ED-012 | D-043 | Command queue implementation |
| ED-013 | D-044 | Command queue bounds |
| ED-014 | D-045 | Control and simulation queues |
| ED-015 | D-046 | Command processing limits |
| ED-016 | D-047 | Shutdown signal |
| ED-017 | D-048 | Thread coordination |
| ED-018 | D-049 | Simulation thread type |
| ED-019 | D-050 | Startup and lifecycle ownership |
| ED-020 | D-051 | Manual stepping |
| ED-021 | D-052 | Runtime speed control |
| ED-022 | D-053 | Snapshot representation |
| ED-023 | D-054 | Snapshot publication |
| ED-024 | D-055 | Snapshot publication points |
| ED-025 | D-056 | Initial snapshot content |
| ED-026 | D-057 | Command rejection results |
| ED-027 | D-058 | Command result delivery |
| ED-028 | D-059 | Applied command record |
| ED-029 | D-060 | Random source |
| ED-030 | D-061 | Determinism scope |
| ED-031 | D-062 | System identifiers |
| ED-032 | D-063 | Simulation state ownership |
| ED-033 | D-064 | Dependency wiring |
| ED-034 | D-065 | Simulation events |
| ED-035 | D-066 | Event history |
| ED-036 | D-067 | Performance metrics |
| ED-037 | D-068 | CLI input and output |
| ED-038 | D-069 | CLI command parsing |
| ED-039 | D-070 | Application shutdown |
| ED-040 | D-071 | Engine testing approach |

## Related documentation

- [Phase 1 scope: simulation time](../scope.md#simulation-time), [non-functional requirements](../scope.md#non-functional-requirements), [open questions](../scope.md#open-questions) and [provisional parameters](../scope.md#provisional-parameters).
- [Decision register](../../decisions/README.md), D-032 to D-071.
- [Architecture: simulation execution model](../../architecture.md#simulation-execution-model), [command processing](../../architecture.md#command-processing) and [world-state ownership and snapshots](../../architecture.md#world-state-ownership-and-snapshots).
- [Milestone 1.3 implementation plan](../milestones/1.3-core-simulation-engine.md) and the [roadmap](../../roadmap.md#milestone-13-tasks).
