# Roadmap

This document is the canonical place for Phase 1 milestone and task status. Other documents link here instead of restating status. Requirements are defined once in the [Phase 1 scope](phase-1/scope.md), decisions in the [decision register](decisions/README.md), and design in the [architecture](architecture.md).

Status labels (CONFIRMED, IMPLEMENTED, VERIFIED, PROPOSED, DEFERRED, OPEN, TBD) are defined in [CONTRIBUTING.md](../CONTRIBUTING.md#documentation-status-labels). The milestone list and its statuses (Complete, In progress, Pending) are **CONFIRMED** by the project owner. The mapping of milestones to requirements, the completion criteria and the dependency graph are **PROPOSED**: the owner did not supply them.

## Current position

| Item | Value |
|---|---|
| Phase | 1 |
| Last completed milestone | 1.2, Project initialization (Complete) |
| Current milestone | 1.3, Core simulation engine (In progress) |
| Current task | 1.3.1, Detailed engine requirements and architecture (In progress) |

Milestone 1.2 is complete. Milestone 1.3 has started with task 1.3.1; see [Milestone 1.3 tasks](#milestone-13-tasks). The simulation engine has not been implemented yet. The repository contains only build, configuration loading, logging, test and CI infrastructure. See [current capabilities](../README.md#current-capabilities).

## Phase 1 milestones

Statuses are **CONFIRMED**. The Scope column is **PROPOSED**. It links each milestone to the requirement groups it is expected to implement in [scope.md](phase-1/scope.md).

| Milestone | Deliverable | Status | Scope (PROPOSED) |
|---|---|---|---|
| 1.1 | Scope definition | Complete | Recorded in [scope.md](phase-1/scope.md) and the [decision register](decisions/README.md) |
| 1.2 | Project initialization | Complete | [NFR-TECH](phase-1/scope.md#non-functional-requirements), [NFR-CFG-001](phase-1/scope.md#non-functional-requirements), [NFR-TEST-001](phase-1/scope.md#non-functional-requirements); see [Milestone 1.2 tasks](#milestone-12-tasks) |
| 1.3 | Core simulation engine | In progress | [FR-TIME](phase-1/scope.md#simulation-time), [NFR-ARCH-002 to NFR-ARCH-004](phase-1/scope.md#non-functional-requirements), [NFR-DET](phase-1/scope.md#non-functional-requirements); see [Milestone 1.3 tasks](#milestone-13-tasks) |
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
| 1.16 | Player influence | Pending | [FR-PLAYER](phase-1/scope.md#player-interaction) |
| 1.17 | Persistence | Pending | [FR-PERSIST](phase-1/scope.md#persistence), [NFR-ARCH-006](phase-1/scope.md#non-functional-requirements) |
| 1.18 | Extended observability | Pending | [FR-OBS](phase-1/scope.md#observability) |
| 1.19 | Validation and benchmarking | Pending | [NFR-PERF](phase-1/scope.md#non-functional-requirements), [Testing strategy](phase-1/scope.md#testing-strategy), [AC-001 to AC-009](phase-1/scope.md#acceptance-criteria) |
| 1.20 | Phase 1 release | Pending | Release of the completed phase |

Requirements not named in the table, such as [NFR-ARCH-001 and NFR-ARCH-005](phase-1/scope.md#non-functional-requirements), apply across milestones.

## Milestone 1.2 tasks

Milestone 1.2 is Complete. Tasks 1.2.1 to 1.2.7 are Complete. The commit mapping below is inferred from commit messages. Task 1.2.6 is **VERIFIED** by GitHub Actions run 51308886087, which succeeded on `5d9da28`.

| Task | Status | Evidence |
|---|---|---|
| 1.2.1 Initial project setup | Complete | Repository, JDK 25 toolchain and Maven project: `a92f64f`, `989b361`, `eed70ec`. Key files: `pom.xml`, `src/main/java/com/theworld/Main.java`. |
| 1.2.2 Maven infrastructure | Complete | Maven Wrapper, pinned compiler, jar, shade, failsafe, enforcer and lifecycle plugins, `-Xlint:all` with warnings as errors: `373baa1`, `aa794c4`, `1417dec`, `d80af71`, `4f46781`, `f7e5d73`, `3a082d3`, `87b0ea5`, `bd9507d`, `2a44421`. Key files: `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties`. |
| 1.2.3 Testing infrastructure | Complete | Maven Surefire with JUnit Jupiter: `44d3590`, `b19981b`, `c3f64eb`. Key files: `pom.xml`, `src/test/java/com/theworld/`. |
| 1.2.4 Logging infrastructure | Complete | SLF4J with Logback console and rolling file appenders: `bfebee3`. Key files: `src/main/resources/logback.xml`, `src/test/resources/logback-test.xml`. |
| 1.2.5 JSON processing infrastructure | Complete | Jackson, configuration loading at startup and validation tests: `7f4b23a`, `0917ca4`, `4e3d178`, `9adf63c`, `fc3fb56`, `29ba95f`, `41dbd58`, `0ac3a72`, `fcdf03e`, `f57cb3c`. Key files: `src/main/java/com/theworld/config/ConfigLoader.java`, `src/main/java/com/theworld/config/SimulationConfig.java`, `src/main/resources/config/simulation.json`, `src/test/resources/config/`. |
| 1.2.6 GitHub Actions CI | Complete, **VERIFIED** | `5d9da28` adds `.github/workflows/ci.yml`, which runs `./mvnw -B -V verify` on JDK 25. Run 51308886087 succeeded on that commit. |
| 1.2.7 Project documentation | Complete | Approved in owner review. `2897057` adds the documentation, and `4027847` adds the `/world-docs` maintenance skill and its `check_docs.py` checker, which reports 0 problems. CI runs 51313152989 and 51315941887 succeeded on those commits; they verify the build, not the documentation content. Covers [README.md](../README.md), [CONTRIBUTING.md](../CONTRIBUTING.md) and the files under `docs/`: this roadmap, the [architecture](architecture.md), the [vision](vision.md), the [decision register](decisions/README.md) and the [Phase 1 scope](phase-1/scope.md). |

## Milestone 1.3 tasks

Milestone 1.3 is In progress. Tasks after 1.3.1 are not defined yet (TBD).

| Task | Status | Evidence |
|---|---|---|
| 1.3.1 Detailed engine requirements and architecture | In progress | Set as the current task by the owner. No deliverables yet. |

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
| 1.3 Core simulation engine | Advance the simulation in fixed ticks on a dedicated thread, controlled through a command queue, with deterministic system order. | Start, pause, resume, stop and manual step are tested. System execution order is deterministic. INV-007 is tested. Lifecycle details are open ([OQ-028](phase-1/scope.md#open-questions)). |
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
| 1.19 Validation and benchmarking | Validate Phase 1 against the testing strategy and acceptance criteria, and measure performance. | Every test category in the [testing strategy](phase-1/scope.md#testing-strategy) is covered. Benchmark results are recorded for the Standard profile against targets that are TBD ([OQ-024](phase-1/scope.md#open-questions)). Tooling is open ([OQ-025](phase-1/scope.md#open-questions)). AC-001 to AC-009 are assessed. |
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
- The resulting repository capabilities are listed in the [README](../README.md#current-capabilities). They do not include a simulation engine.

### Pending

- Milestone 1.3, core simulation engine (In progress), at task 1.3.1, detailed engine requirements and architecture (In progress).
- Milestones 1.4 to 1.20, as listed in [Phase 1 milestones](#phase-1-milestones).

### Deferred

Work outside Phase 1 is listed under [explicit exclusions](phase-1/scope.md#explicit-exclusions).
