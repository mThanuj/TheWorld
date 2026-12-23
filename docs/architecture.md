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

**IMPLEMENTED.** The repository contains build, configuration, logging, test and CI infrastructure. It contains no simulation engine, world model, humans, CLI command processing or persistence.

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

`MainLoggingTest` verifies the success path.

### Configuration validation

**VERIFIED** by `ConfigLoaderTest` and `SimulationConfigTest`.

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

SLF4J API 2.0.19 with Logback Classic 1.6.10. The application logs to the console and to `${LOG_DIR:-logs}/theworld.log`. The file rolls daily or at 10 MB, is gzipped, and is kept for 30 days up to 1 GB of archives. Log lines use a plain-text pattern. Structured logging ([FR-OBS-001](phase-1/scope.md#observability)) is not implemented yet. Tests use `src/test/resources/logback-test.xml` and log to the console only.

### Build and continuous integration

**VERIFIED** by CI. The build is a single Maven module run through the Maven Wrapper (Maven 3.9.11). `./mvnw -B verify` runs these stages:

```mermaid
flowchart LR
    V["validate: enforcer rules"] --> T["select JDK 25 toolchain"]
    T --> C["compile: -Xlint:all, warnings fail"]
    C --> U["test: Surefire unit tests"]
    U --> P["package: jar, then shaded fat jar"]
    P --> I["integration-test and verify: Failsafe"]
```

The GitHub Actions workflow (`.github/workflows/ci.yml`) runs this command on Temurin JDK 25 for pushes to `main`, pull requests and manual runs. Exact plugin and dependency versions live in `pom.xml`; [CONTRIBUTING.md](../CONTRIBUTING.md#build-verification) explains what fails a build.

## Planned Phase 1 architecture

**Not implemented.** The structure follows the confirmed technical direction (D-001, D-017, D-018, D-021, D-028, D-029). Specific mechanisms are labelled PROPOSED.

### System boundaries

**CONFIRMED** separation ([NFR-ARCH-001](phase-1/scope.md#non-functional-requirements), [NFR-ARCH-007](phase-1/scope.md#non-functional-requirements)). **PROPOSED** dependency rules.

| Area | Responsibility | May depend on |
|---|---|---|
| Configuration | Load and validate JSON configuration and data catalogues | Nothing else in the application |
| Simulation engine | World state, tick loop, systems, commands, snapshots | Configuration types |
| Persistence | Save and restore simulation state as versioned JSON | Engine state model, configuration |
| Presentation (CLI) | Read input, submit commands, render snapshots | Engine command and snapshot API |
| Observability | Logging, events, metrics, inspection data | Engine event and metric API |

The engine never depends on persistence or presentation.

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
    Queue[["Thread-safe command queue"]]
    Snap[["Latest read-only snapshot"]]
    Config["Configuration"]
    Persist["Persistence: JSON saves"]
    Obs["Observability: logs, events, metrics"]

    Config -->|"validated configuration"| Loop
    CLI -->|"submit commands"| Queue
    Queue -->|"drained at tick boundary"| Loop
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

**PROPOSED** lifecycle. Whether a stopped simulation can restart is [OQ-028](phase-1/scope.md#open-questions).

```mermaid
stateDiagram-v2
    [*] --> Ready
    Ready --> Running: start
    Running --> Paused: pause
    Paused --> Running: resume
    Paused --> Paused: step one tick
    Running --> Stopped: stop
    Paused --> Stopped: stop
    Stopped --> [*]
```

**PROPOSED** pacing:

- While running, the loop targets one tick every `1 / ticksPerSecond` seconds of real time.
- Ticks are never skipped or merged. A tick that overruns its budget slows the simulation down instead of changing simulated time, which keeps runs deterministic. Overrun handling is [OQ-028](phase-1/scope.md#open-questions).
- While paused, simulated time advances only through an explicit step command (INV-007).

**PROPOSED** tick sequence:

```mermaid
sequenceDiagram
    participant CLI as CLI thread
    participant Q as Command queue
    participant Sim as Simulation thread
    participant S as Snapshot reference
    CLI->>Q: submit command
    loop Every tick
        Sim->>Q: drain pending commands
        Sim->>Sim: validate and apply commands in arrival order
        Sim->>Sim: run systems in fixed order
        Sim->>Sim: advance simulated clock
        Sim->>S: publish read-only snapshot
    end
    CLI->>S: read latest snapshot
```

### Thread ownership

**CONFIRMED.** A dedicated simulation thread initially (D-017), which is the single writer of world state ([NFR-ARCH-002](phase-1/scope.md#non-functional-requirements)).

| Thread | Owns | Reads | Must not |
|---|---|---|---|
| Simulation thread | World state, simulated clock, random generators, scheduler, event buffer | Command queue | Block on console input or output |
| CLI thread | Console input and output, rendering | Published snapshots | Mutate world state or call simulation systems |

Persistence runs on the simulation thread at a tick boundary, or works from a published snapshot. Either way it never touches state while a tick is in progress (PROPOSED).

### Command processing

**CONFIRMED.** The CLI submits commands through a thread-safe queue. The simulation processes them at tick boundaries ([NFR-ARCH-003](phase-1/scope.md#non-functional-requirements)).

**PROPOSED** design:

- Commands are immutable values, such as Java records implementing a sealed command interface. They cover control (start, pause, resume, stop, step, speed), player influence ([FR-PLAYER-003](phase-1/scope.md#player-interaction) to [FR-PLAYER-006](phase-1/scope.md#player-interaction)), save and restore.
- The queue is a `java.util.concurrent` queue. Its only producers are on the CLI side, and its only consumer is the simulation thread.
- At the start of each tick, the simulation thread drains the queue and validates each command before applying it. Rejected commands produce an event explaining why.
- While paused, the simulation thread blocks on the queue. It handles control commands immediately and advances time only for `step`.
- Each applied command is recorded with the tick it was applied at, so runs can be replayed for determinism tests ([OQ-020](phase-1/scope.md#open-questions)).
- Inspection reads snapshots and does not use the queue, unless a query needs data that snapshots don't carry ([OQ-021](phase-1/scope.md#open-questions)).

### World-state ownership and snapshots

**CONFIRMED.** Single-writer ownership, with immutable or otherwise safely published read-only snapshots ([NFR-ARCH-004](phase-1/scope.md#non-functional-requirements)).

**PROPOSED:**

- After each tick, the simulation thread publishes the latest snapshot through a single volatile or atomic reference. Readers always see a complete tick, never a partial one.
- Snapshots carry the tick number and simulated time, so readers can tell how fresh they are.
- Snapshot granularity is [OQ-021](phase-1/scope.md#open-questions). A full copy per tick is simplest, but at Standard scale (16,384 tiles, 1,000 humans) and Stress scale it may be too expensive. The alternatives are incremental snapshots or on-demand inspection queries.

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

**CONFIRMED.** Systems have explicit responsibilities and run in a deterministic order ([FR-TIME-007](phase-1/scope.md#simulation-time)).

**PROPOSED** initial order. The final order is part of the design of each milestone.

| Order | System | Responsibility | Requirements |
|---:|---|---|---|
| 1 | Command application | Apply validated control and player-influence commands | FR-PLAYER, NFR-ARCH-003 |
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

**CONFIRMED.** Execution is deterministic where practical, and randomness is seeded ([NFR-DET-001](phase-1/scope.md#non-functional-requirements), [NFR-DET-002](phase-1/scope.md#non-functional-requirements)). Saves include the relevant generator state ([FR-PERSIST-005](phase-1/scope.md#persistence)).

**PROPOSED** practices:

- Derive separate random streams for world generation, AI and lifecycle from one master seed. Adding a consumer then does not change the sequences the others receive.
- Iterate entities in identifier order. Never rely on hash-map iteration order.
- Simulation code never reads the wall clock, uses parallel streams, or uses other non-deterministic sources.
- Apply commands at recorded tick numbers, so a command log can replay a run.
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

**IMPLEMENTED:** plain-text logging ([Logging](#logging)). **CONFIRMED** direction: structured logging, inspection, events and metrics (D-029, [FR-OBS](phase-1/scope.md#observability)).

**PROPOSED:**

| Concern | Approach |
|---|---|
| Structured logging | Use a structured Logback encoder, such as the JSON encoder that ships with Logback, so no new dependency is needed. The format and event taxonomy are [OQ-022](phase-1/scope.md#open-questions). |
| Events | Systems emit typed simulation events into a bounded buffer with configurable retention ([OQ-023](phase-1/scope.md#open-questions)). |
| Metrics | Per-tick and per-system duration, population, resource totals and economic counters. |
| Inspection | The CLI renders humans, tiles, settlements and economic activity from snapshots. |
| AI decision inspection | Selectively recorded decision traces ([Utility AI](#utility-ai)). |
| Selective debugging | Detailed output enabled per entity or per system ([FR-OBS-011](phase-1/scope.md#observability)). |

### Testing

The canonical testing strategy, invariants and acceptance criteria are in the [scope](phase-1/scope.md#testing-strategy).

**PROPOSED:** the engine can run headless and be advanced one tick at a time without the simulation thread. Scenario, determinism and invariant tests drive it directly with fixed seeds, without sleeps or real-time pacing. The threaded loop and the command queue get their own focused tests.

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
