# Roadmap

This document is the canonical place for Phase 1 milestone and task status. Other documents link here instead of restating status. Requirements are defined once in the [Phase 1 scope](phase-1/scope.md), decisions in the [decision register](decisions/README.md), and design in the [architecture](architecture.md).

Status labels (CONFIRMED, IMPLEMENTED, VERIFIED, PROPOSED, DEFERRED, OPEN, TBD) are defined in [CONTRIBUTING.md](../CONTRIBUTING.md#documentation-status-labels). The milestone list and its statuses (Complete, In progress, Pending) are **CONFIRMED** by the project owner. The mapping of milestones to requirements, the completion criteria and the dependency graph are **PROPOSED**: the owner did not supply them.

## Current position

| Item | Value |
|---|---|
| Phase | 1 |
| Last completed milestone | 1.2, Project initialization (Complete) |
| Current milestone | 1.3, Core simulation engine (In progress) |
| Current task | 1.3.7, Dedicated simulation thread and pacing (In progress) |

Milestone 1.2 is complete. In Milestone 1.3, tasks 1.3.1 to 1.3.6 are complete and task 1.3.7 is current. Its first four increments are done: 1.3.7.1, the monotonic time abstraction; 1.3.7.2, the fixed-rate pacing arithmetic; 1.3.7.3, `SimulationEngine` construction and dependency ownership; and 1.3.7.4, synchronized engine startup. The next increment is 1.3.7.5, the dedicated simulation platform thread. See [Milestone 1.3 tasks](#milestone-13-tasks) and the [implementation plan](phase-1/milestones/1.3-core-simulation-engine.md). The simulation clock, calendar, engine lifecycle, simulation context, system abstraction, system schedule, synchronous tick executor, monotonic time source and pacing arithmetic are implemented and tested, and so are the construction of the `SimulationEngine` that owns them and its startup transition. The simulation engine is not operational: a new engine is READY and accepts system registrations, `start()` only moves it to RUNNING and freezes its schedule, and single ticks can be executed synchronously by `TickExecutor`, but there is no simulation thread, initialization handshake, tick loop, pacing wait, shutdown or command processing yet. See [current capabilities](../README.md#current-capabilities).

## Phase 1 milestones

Statuses are **CONFIRMED**. The Scope column is **PROPOSED**. It links each milestone to the requirement groups it is expected to implement in [scope.md](phase-1/scope.md).

| Milestone | Deliverable | Status | Scope (PROPOSED) |
|---|---|---|---|
| 1.1 | Scope definition | Complete | Recorded in [scope.md](phase-1/scope.md) and the [decision register](decisions/README.md) |
| 1.2 | Project initialization | Complete | [NFR-TECH](phase-1/scope.md#non-functional-requirements), [NFR-CFG-001](phase-1/scope.md#non-functional-requirements), [NFR-TEST-001](phase-1/scope.md#non-functional-requirements); see [Milestone 1.2 tasks](#milestone-12-tasks) |
| 1.3 | Core simulation engine | In progress | [FR-TIME](phase-1/scope.md#simulation-time), [NFR-ARCH-002 to NFR-ARCH-004, NFR-ARCH-009 to NFR-ARCH-011](phase-1/scope.md#non-functional-requirements), [NFR-DET](phase-1/scope.md#non-functional-requirements), [FR-PLAYER-002, FR-PLAYER-008](phase-1/scope.md#player-interaction), and the engine-level parts of [FR-OBS-007, FR-OBS-009 and FR-OBS-010](phase-1/scope.md#observability); see [Milestone 1.3 tasks](#milestone-13-tasks) and the [implementation plan](phase-1/milestones/1.3-core-simulation-engine.md) |
| 1.4 | Hexagonal world foundation | Pending | [FR-WORLD-001 to FR-WORLD-003, FR-WORLD-008](phase-1/scope.md#world-representation) |
| 1.5 | Procedural world generation | Pending | [FR-WORLD-004 to FR-WORLD-007](phase-1/scope.md#world-representation) |
| 1.6 | Dynamic resource system | Pending | [FR-RES](phase-1/scope.md#resources) |
| 1.7 | Human entity foundation | Pending | [FR-HUMAN-001 to FR-HUMAN-004, FR-HUMAN-007, FR-HUMAN-008](phase-1/scope.md#human-simulation) |
| 1.8 | Biological needs and survival | Pending | [FR-HUMAN-005, FR-HUMAN-006](phase-1/scope.md#human-simulation), [FR-POP-005](phase-1/scope.md#population-lifecycle) |
| 1.9 | Movement and pathfinding | Pending | [FR-ACT-006 to FR-ACT-008](phase-1/scope.md#actions-and-movement) |
| 1.10 | Utility AI and action execution | Pending | [FR-AI](phase-1/scope.md#human-intelligence), [FR-ACT-001 to FR-ACT-005](phase-1/scope.md#actions-and-movement), [FR-HUMAN-009](phase-1/scope.md#human-simulation) |
| 1.11 | Dynamic environment | Pending | [FR-WORLD-009](phase-1/scope.md#world-representation) |
| 1.12 | Production and construction | Pending | [FR-PROD](phase-1/scope.md#production) |
| 1.13 | Emergent settlements | Pending | [FR-SETTLE](phase-1/scope.md#settlements) |
| 1.14 | Economy and occupations | Pending | [FR-ECON](phase-1/scope.md#economy) |
| 1.15 | Population lifecycle | Pending | [FR-POP](phase-1/scope.md#population-lifecycle) |
| 1.16 | Player influence | Pending | [FR-PLAYER-001, FR-PLAYER-003 to FR-PLAYER-007](phase-1/scope.md#player-interaction) |
| 1.17 | Persistence | Pending | [FR-PERSIST](phase-1/scope.md#persistence), [NFR-ARCH-006](phase-1/scope.md#non-functional-requirements) |
| 1.18 | Extended observability | Pending | [FR-OBS](phase-1/scope.md#observability) |
| 1.19 | Validation and benchmarking | Pending | [NFR-PERF](phase-1/scope.md#non-functional-requirements), [Testing strategy](testing/testing-strategy.md), [AC-001 to AC-009](phase-1/scope.md#acceptance-criteria) |
| 1.20 | Phase 1 release | Pending | Release of the completed phase |

Requirements not named in the table, such as [NFR-ARCH-001 and NFR-ARCH-005](phase-1/scope.md#non-functional-requirements), apply across milestones.

## Milestone 1.2 tasks

Milestone 1.2 is Complete. Tasks 1.2.1 to 1.2.7 are Complete. The commit mapping below is inferred from commit messages. Task 1.2.6 is **VERIFIED** by GitHub Actions run 51308886087, which succeeded on `5d9da28`.

| Task | Status | Evidence |
|---|---|---|
| 1.2.1 Initial project setup | Complete | Repository, JDK 25 toolchain and Maven project: `a92f64f`, `989b361`, `eed70ec`. Key files: `pom.xml`, `src/main/java/com/theworld/Main.java`. |
| 1.2.2 Maven infrastructure | Complete | Maven Wrapper, pinned compiler, jar, shade, failsafe, enforcer and lifecycle plugins, `-Xlint:all` with warnings as errors: `373baa1`, `aa794c4`, `1417dec`, `d80af71`, `4f46781`, `f7e5d73`, `3a082d3`, `87b0ea5`, `bd9507d`, `2a44421`. Key files: `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties`. |
| 1.2.3 Testing infrastructure | Complete | Maven Surefire with JUnit Jupiter: `44d3590`, `b19981b`, `c3f64eb`. Key files: `pom.xml`, `src/test/`. |
| 1.2.4 Logging infrastructure | Complete | SLF4J with Logback console and rolling file appenders: `bfebee3`. Key files: `src/main/resources/logback.xml`, `src/test/fixtures/resources/logback-test.xml`. |
| 1.2.5 JSON processing infrastructure | Complete | Jackson, configuration loading at startup and validation tests: `7f4b23a`, `0917ca4`, `4e3d178`, `9adf63c`, `fc3fb56`, `29ba95f`, `41dbd58`, `0ac3a72`, `fcdf03e`, `f57cb3c`. Key files: `src/main/java/com/theworld/config/ConfigLoader.java`, `src/main/java/com/theworld/config/SimulationConfig.java`, `src/main/resources/config/simulation.json`, `src/test/integration/resources/config/`. |
| 1.2.6 GitHub Actions CI | Complete, **VERIFIED** | `5d9da28` adds `.github/workflows/ci.yml`, which runs `./mvnw -B -V verify` on JDK 25. Run 51308886087 succeeded on that commit. |
| 1.2.7 Project documentation | Complete | Approved in owner review. `2897057` adds the documentation, and `4027847` adds the `/world-docs` maintenance skill and its `check_docs.py` checker, which reports 0 problems. CI runs 51313152989 and 51315941887 succeeded on those commits; they verify the build, not the documentation content. Covers [README.md](../README.md), [CONTRIBUTING.md](../CONTRIBUTING.md) and the files under `docs/`: this roadmap, the [architecture](architecture.md), the [vision](vision.md), the [decision register](decisions/README.md) and the [Phase 1 scope](phase-1/scope.md). |

## Milestone 1.3 tasks

Milestone 1.3 is In progress. The task breakdown is **CONFIRMED** by the owner (2026-12-23). Each task's objective, deliverables, tests and design points are in the [Milestone 1.3 implementation plan](phase-1/milestones/1.3-core-simulation-engine.md), and the engine behaviour is in the [core simulation engine specification](phase-1/systems/core-simulation-engine.md).

| Task | Status | Evidence |
|---|---|---|
| 1.3.1 Detailed requirements and architecture | Complete | Owner approved decisions D-032 to D-071 on 2026-12-23. Deliverables: the [core simulation engine specification](phase-1/systems/core-simulation-engine.md), the [implementation plan](phase-1/milestones/1.3-core-simulation-engine.md), the register entries, and the updates to the scope, architecture, this roadmap, the README and CONTRIBUTING. `check_docs.py` reports 0 problems. |
| 1.3.2 Simulation clock and calendar | Complete | `SimulationClock`: `b9460f8`, `812cb76`; `SimulationCalendar` and `SimulationDateTime`: `ce47a44`, `adab7a4`; the package-private clock constructor for boundary tests and the restructured tests: `8c6eb94`. Key files: `src/main/java/com/theworld/simulation/time/`. CI run 51763233423 succeeded on `8c6eb94`. The tests for each criterion are listed in the [implementation plan](phase-1/milestones/1.3-core-simulation-engine.md#132--simulation-clock-and-calendar). |
| 1.3.3 Engine lifecycle and state management | Complete | `EngineStatus`: `ed905cb`, `8058a92`, `74e820e`, `84d7609`, `36b6b15`; `EngineLifecycle`: `73635cd`, `0f63a94`; the restructured tests: `8c6eb94`. Key files: `src/main/java/com/theworld/simulation/engine/EngineStatus.java`, `EngineLifecycle.java`. CI run 51763233423 succeeded on `8c6eb94`. The tests for each criterion are listed in the [implementation plan](phase-1/milestones/1.3-core-simulation-engine.md#133--engine-lifecycle-and-state-management). Thread coordination is not part of this task. |
| 1.3.4 Simulation context and system abstraction | Complete | `SimulationContext`: `948d1d7`, with the tests restructured in `8c6eb94`. `SimulationSystem`, the `RecordingSimulationSystem` fixture and `SimulationSystemComponentTest`: `dcd137e`, which also moved the interface from `com.theworld.simulation.system`, where `acae4fe` first committed it, to `com.theworld.simulation.engine`. Key files: `src/main/java/com/theworld/simulation/engine/SimulationContext.java`, `SimulationSystem.java`. CI run 51776156017 succeeded on `dcd137e`. The tests for each part are listed in the [implementation plan](phase-1/milestones/1.3-core-simulation-engine.md#134--simulation-context-and-system-abstraction). |
| 1.3.5 System registration and scheduling | Complete | `SystemSchedule`, `SystemScheduleTest` and `SystemSchedulePropertyTest`: `e529558`. Key file: `src/main/java/com/theworld/simulation/engine/SystemSchedule.java`. CI run 51781189762 succeeded on `e529558`. The tests for each criterion are listed in the [implementation plan](phase-1/milestones/1.3-core-simulation-engine.md#135--system-registration-and-scheduling). AC-ENGINE-10 is verified at the schedule level, and through the engine since increment 1.3.7.4 of task 1.3.7, whose startup freezes the schedule. |
| 1.3.6 Synchronous fixed-tick execution | Complete | `TickExecutor`, its unit, component and property tests, the `SystemFailures` and `TickExecutorFixture` fixtures and a behaviour hook in `RecordingSimulationSystem`: `e065ec9`. The failure-boundary correction, which moved the clock reading and context construction inside the failure handling, and its regression tests: `e8d5048`; the `FaultySimulationClock` fixture those tests use: `377e6a7`. Key file: `src/main/java/com/theworld/simulation/engine/TickExecutor.java`. CI run 51792626082 succeeded on `e065ec9`, and CI run 51793661598 on `377e6a7`. The tests for each criterion are listed in the [implementation plan](phase-1/milestones/1.3-core-simulation-engine.md#136--synchronous-fixed-tick-execution). A local PIT run on `377e6a7` killed 116 of 116 mutants. Commands, snapshots and the simulation thread are not part of this task. |
| 1.3.7 Dedicated simulation thread and pacing | In progress | Set as the current task by the owner on 2026-12-25. Increment 1.3.7.1, the monotonic time abstraction, is done: `MonotonicTimeSource`, `SystemMonotonicTimeSource`, the `ManualMonotonicTimeSource` fixture and its tests, `SystemMonotonicTimeSourceIT` and the refined architecture rules, in `619b44d`, where CI run 51798949957 succeeded. `3eedc9a` then declares `SystemMonotonicTimeSource` final. It has no CI run of its own; CI run 51800611386 succeeded on the documentation-only commit `42be409`, whose source tree is that of `3eedc9a`. Increment 1.3.7.2, the fixed-rate pacing arithmetic, is done: `TickPacer`, the `FaultyMonotonicTimeSource` fixture, `TickPacerTest` and `TickPacerPropertyTest`, in `243d77d`, where CI run 51813301935 succeeded; a local mutation run on 2026-12-26 killed all 23 `TickPacer` mutants. Key files: `src/main/java/com/theworld/simulation/pacing/`. Increment 1.3.7.3, `SimulationEngine` construction and dependency ownership, is done: `SimulationEngine` and its unit, component and property tests, in `34108df`; the corrected messages, in `d21632a`; and the constructor validation delegated to `SimulationClock` and `TickPacer`, in `7e8bdc5`. CI run 51889198009 succeeded on `34108df` and CI run 51889352325 on `d21632a`. `7e8bdc5` has no CI run of its own; CI run 51891274944 succeeded on the documentation-only commit `0a068d9`, whose source tree is that of `7e8bdc5`. The typed rejection reasons of [D-074](decisions/README.md#d-074-typed-rejection-reasons), in `e6147b8`, then migrated every rejection, the engine's included; CI run 51896147830 succeeded on the documentation-only commit `c8d08c6`, whose source tree is that of `e6147b8`. Local mutation runs on 2026-12-26 killed 144 of 144 mutants on the source tree of `7e8bdc5` and 168 of 168 on that of `e6147b8`. Key files: `src/main/java/com/theworld/simulation/pacing/` and `src/main/java/com/theworld/simulation/engine/SimulationEngine.java`. Increment 1.3.7.4, synchronized engine startup, is done: the RED component tests and `SimulationEngineStartupIT`, in `130e10b`; `SimulationEngine.start()` and the `ReentrantLock` that `start()`, `status()` and `registerSystem` share, in `d412ab9`; and the removal of the redundant frozen-schedule check from `registerSystem`, in `dd74778`. CI run 51904477134 succeeded on `d412ab9`, and CI run 51904617833 on `dd74778`, with 671 Surefire and 28 Failsafe tests. A local mutation run on the source tree of `dd74778` on 2026-12-26 detected 176 of 176 mutants. Startup performs only the synchronized lifecycle transition and the schedule freeze. The tests are listed in the [implementation plan](phase-1/milestones/1.3-core-simulation-engine.md#137--dedicated-simulation-thread-and-pacing). The next increment is 1.3.7.5, the dedicated simulation platform thread. The simulation thread, the initialization handshake, the engine loop, the pacing wait, overrun counting and shutdown are not implemented. |
| 1.3.8 Command infrastructure | Pending | — |
| 1.3.9 Thread coordination and shutdown | Pending | — |
| 1.3.10 Manual stepping and runtime speed control | Pending | — |
| 1.3.11 Immutable snapshots | Pending | — |
| 1.3.12 Randomness, events and performance metrics | Pending | — |
| 1.3.13 CLI integration | Pending | — |
| 1.3.14 Integration and determinism testing | Pending | — |
| 1.3.15 Milestone validation and documentation | Pending | — |

## Milestone objectives and completion criteria

**PROPOSED.** The objectives derive from each milestone's deliverable and its mapped requirements. The owner has not approved the completion criteria.

Milestone 1.2 is complete when tasks 1.2.1 to 1.2.7 are complete.

Unless a row says otherwise, a milestone from 1.3 to 1.18 is complete when all of the following hold:

- Its mapped requirements are IMPLEMENTED.
- Their behaviour is VERIFIED by automated tests that pass in CI.
- The relevant state invariants ([INV-001 to INV-008](phase-1/scope.md#state-invariants)) are tested.
- The documentation is current: the status in this roadmap and the capabilities in the [README](../README.md#current-capabilities).

Each row below adds only what is specific to the milestone.

| Milestone | Objective | Additional criteria |
|---|---|---|
| 1.3 Core simulation engine | Advance the simulation in fixed ticks on a dedicated thread, controlled through bounded command queues, with deterministic system order. | Start, pause, resume, stop and manual step are tested. System execution order is deterministic. INV-007 is tested. The acceptance criteria in the [engine specification](phase-1/systems/core-simulation-engine.md#acceptance-criteria) are VERIFIED. Open: [OQ-017](phase-1/scope.md#open-questions), [OQ-023](phase-1/scope.md#open-questions), [OQ-030](phase-1/scope.md#open-questions) to [OQ-033](phase-1/scope.md#open-questions). |
| 1.4 Hexagonal world foundation | Represent a configurable hexagonal tile world in which terrain determines accessibility and movement cost. | Open: [OQ-001](phase-1/scope.md#open-questions) (coordinates), [OQ-002](phase-1/scope.md#open-questions) (edges), [OQ-003](phase-1/scope.md#open-questions) (terrain). |
| 1.5 Procedural world generation | Generate the world, its resources and its initial population reproducibly from a seed. | The same seed and configuration produce an identical world. |
| 1.6 Dynamic resource system | Model renewable and non-renewable resources that are extracted, regenerate and deplete. | INV-001 and INV-006 are tested. Open: [OQ-004](phase-1/scope.md#open-questions). |
| 1.7 Human entity foundation | Create individual humans with identity, location, physical attributes, inventory and action state. | INV-002 and INV-003 are tested. Open: [OQ-006](phase-1/scope.md#open-questions). |
| 1.8 Biological needs and survival | Give humans biological needs and health, and let adverse conditions kill them. | Open: [OQ-007](phase-1/scope.md#open-questions) and [OQ-029](phase-1/scope.md#open-questions). |
| 1.9 Movement and pathfinding | Let humans move to chosen destinations along A* paths. | A* respects terrain movement costs. INV-003 is tested. |
| 1.10 Utility AI and action execution | Let each human choose and carry out duration-based actions autonomously by Utility AI. | Humans act without player commands. Action progress, completion, cancellation, failure and interruption are tested. Open: [OQ-008](phase-1/scope.md#open-questions), [OQ-009](phase-1/scope.md#open-questions). |
| 1.11 Dynamic environment | Simulate temperature, precipitation, day/night cycles and seasons. | Open: [OQ-013](phase-1/scope.md#open-questions), [OQ-014](phase-1/scope.md#open-questions). |
| 1.12 Production and construction | Let humans produce goods, tools and basic shelters from data-driven recipes. | Recipes load from JSON configuration. INV-001 and INV-005 are tested. Open: [OQ-005](phase-1/scope.md#open-questions). |
| 1.13 Emergent settlements | Let settlements emerge from population concentration and infrastructure. | Settlements are recognized, not created directly. Open: [OQ-010](phase-1/scope.md#open-questions). |
| 1.14 Economy and occupations | Let humans barter surpluses and deficits and specialize into occupations. | INV-001 and INV-005 are tested. Open: [OQ-011](phase-1/scope.md#open-questions), [OQ-012](phase-1/scope.md#open-questions). |
| 1.15 Population lifecycle | Model aging, reproduction and mortality so the population grows and declines. | INV-004 is tested. Open: [OQ-013](phase-1/scope.md#open-questions). |
| 1.16 Player influence | Let the player influence humans through priorities and incentives, without overriding individual decisions. | Scenario tests show priorities change chosen actions without guaranteeing compliance ([AC-007](phase-1/scope.md#acceptance-criteria)). Open: [OQ-016](phase-1/scope.md#open-questions), [OQ-017](phase-1/scope.md#open-questions). |
| 1.17 Persistence | Save and restore simulations as versioned local JSON files, independent of the engine. | A save/load round trip is tested. INV-008 is tested. Open: [OQ-018](phase-1/scope.md#open-questions), [OQ-019](phase-1/scope.md#open-questions). |
| 1.18 Extended observability | Provide structured logs, inspection, events, statistics and metrics. | Open: [OQ-022](phase-1/scope.md#open-questions), [OQ-023](phase-1/scope.md#open-questions). |
| 1.19 Validation and benchmarking | Validate Phase 1 against the testing strategy and acceptance criteria, and measure performance. | Every test category in the [testing strategy](testing/testing-strategy.md) is covered. Benchmark results are recorded for the Standard profile against targets that are TBD ([OQ-024](phase-1/scope.md#open-questions)). Tooling is open ([OQ-025](phase-1/scope.md#open-questions)). AC-001 to AC-009 are assessed. |
| 1.20 Phase 1 release | Release the completed Phase 1 prototype. | [AC-009](phase-1/scope.md#acceptance-criteria): CI succeeds on the release commit. Release process is TBD. |

For 1.19 and 1.20, the general criteria above apply to the whole phase rather than to one requirement group.

## Milestone dependencies

Only the milestone order (1.1 to 1.20) is established. The owner has not specified dependencies between milestones.

**PROPOSED.** The graph below shows the dependencies implied by the mapped requirements. An arrow means "must be complete before". Milestones 1.1 and 1.2 precede all others and are omitted.

```mermaid
flowchart LR
    M1_3["1.3 Core simulation engine"]
    M1_4["1.4 Hexagonal world foundation"]
    M1_5["1.5 Procedural world generation"]
    M1_6["1.6 Dynamic resource system"]
    M1_7["1.7 Human entity foundation"]
    M1_8["1.8 Biological needs and survival"]
    M1_9["1.9 Movement and pathfinding"]
    M1_10["1.10 Utility AI and action execution"]
    M1_11["1.11 Dynamic environment"]
    M1_12["1.12 Production and construction"]
    M1_13["1.13 Emergent settlements"]
    M1_14["1.14 Economy and occupations"]
    M1_15["1.15 Population lifecycle"]
    M1_16["1.16 Player influence"]
    M1_17["1.17 Persistence"]
    M1_18["1.18 Extended observability"]
    M1_19["1.19 Validation and benchmarking"]
    M1_20["1.20 Phase 1 release"]

    M1_3 --> M1_4
    M1_4 --> M1_5
    M1_5 --> M1_6
    M1_3 --> M1_7
    M1_7 --> M1_8
    M1_4 --> M1_9
    M1_8 --> M1_10
    M1_9 --> M1_10
    M1_4 --> M1_11
    M1_6 --> M1_12
    M1_10 --> M1_12
    M1_12 --> M1_13
    M1_12 --> M1_14
    M1_8 --> M1_15
    M1_10 --> M1_16
    M1_3 --> M1_17
    M1_3 --> M1_18
    M1_13 --> M1_19
    M1_14 --> M1_19
    M1_15 --> M1_19
    M1_16 --> M1_19
    M1_17 --> M1_19
    M1_18 --> M1_19
    M1_19 --> M1_20
```

The graph omits one known conflict. The temperature and shelter needs in 1.8 depend on the dynamic environment (1.11) and on construction (1.12), which come later. [OQ-029](phase-1/scope.md#open-questions) asks whether 1.8 implements those needs in simplified form or whether they are completed in the later milestones.

## Work summary

### Implemented

- Milestone 1.1, scope definition, recorded in [scope.md](phase-1/scope.md) and the [decision register](decisions/README.md).
- Milestone 1.2, tasks 1.2.1 to 1.2.7: project setup, Maven infrastructure, testing infrastructure, logging infrastructure, JSON processing infrastructure, GitHub Actions CI and project documentation.
- Milestone 1.3, task 1.3.1: the engine requirements and architecture, recorded in the [core simulation engine specification](phase-1/systems/core-simulation-engine.md) and the [implementation plan](phase-1/milestones/1.3-core-simulation-engine.md).
- Milestone 1.3, tasks 1.3.2 to 1.3.6: the simulation clock and calendar, the engine lifecycle, the simulation context and system abstraction, the system schedule, and synchronous execution of single ticks.
- Milestone 1.3, task 1.3.7, increment 1.3.7.1: the monotonic time abstraction in `com.theworld.simulation.pacing`.
- Milestone 1.3, task 1.3.7, increment 1.3.7.2: the fixed-rate pacing arithmetic `TickPacer` in `com.theworld.simulation.pacing`.
- Milestone 1.3, task 1.3.7, increment 1.3.7.3: `SimulationEngine`, which creates and owns the lifecycle, clock, schedule, tick executor and pacer, starts READY and registers systems.
- Milestone 1.3, task 1.3.7, increment 1.3.7.4: synchronized engine startup. `SimulationEngine.start()` moves the engine from READY to RUNNING and freezes its schedule, under a lock that `status()` and `registerSystem` share.
- The resulting repository capabilities are listed in the [README](../README.md#current-capabilities). They do not include an operational simulation engine.

### Pending

- Milestone 1.3, core simulation engine (In progress), at task 1.3.7, dedicated simulation thread and pacing (In progress), whose next increment is 1.3.7.5, the dedicated simulation platform thread. Tasks 1.3.8 to 1.3.15 are Pending.
- Milestones 1.4 to 1.20, as listed in [Phase 1 milestones](#phase-1-milestones).

### Deferred

Work outside Phase 1 is listed under [explicit exclusions](phase-1/scope.md#explicit-exclusions).
