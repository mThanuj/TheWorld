# Decision register

This register is the canonical record of the architectural and product decisions for The World. All 31 decisions (D-001 to D-031) were confirmed before this register was written. Milestone 1.1, scope definition, is complete. No decision dates are recorded.

Status labels are defined in [CONTRIBUTING.md](../../CONTRIBUTING.md#documentation-status-labels). Requirements that implement each decision are in the [Phase 1 scope](../phase-1/scope.md), which this register links to instead of restating. Open questions (OQ-xxx) are tracked in the [scope's open questions](../phase-1/scope.md#open-questions).

Rationale was not recorded when the decisions were confirmed. Every rationale below begins with "Inferred:" and is a reconstruction from the [vision](../vision.md) and the other decisions, not a historical record. Implementation status reflects the repository at the time of writing. The simulation engine does not exist yet; see the [architecture](../architecture.md#current-implemented-architecture).

## Summary

All decisions are **CONFIRMED**.

| ID | Topic | Selected approach | Status | Implementation |
|---|---|---|---|---|
| [D-001](#d-001-prototype-format) | Prototype format | CLI with independent simulation engine | CONFIRMED | Not implemented |
| [D-002](#d-002-simulation-scope) | Simulation scope | Small autonomous civilization | CONFIRMED | Not implemented |
| [D-003](#d-003-world-representation) | World representation | Grid-based | CONFIRMED | Not implemented |
| [D-004](#d-004-tile-geometry) | Tile geometry | Hexagonal | CONFIRMED | Not implemented |
| [D-005](#d-005-world-generation) | World generation | Seeded procedural generation | CONFIRMED | Not implemented |
| [D-006](#d-006-simulation-time) | Simulation time | Fixed-tick simulation | CONFIRMED | Not implemented |
| [D-007](#d-007-human-representation) | Human representation | Individual autonomous agents | CONFIRMED | Not implemented |
| [D-008](#d-008-human-decision-making) | Human decision-making | Utility AI | CONFIRMED | Not implemented |
| [D-009](#d-009-human-needs) | Human needs | Biological needs | CONFIRMED | Not implemented |
| [D-010](#d-010-resources) | Resources | Dynamic renewable and non-renewable resources | CONFIRMED | Not implemented |
| [D-011](#d-011-navigation) | Navigation | Destination-based A* pathfinding | CONFIRMED | Not implemented |
| [D-012](#d-012-action-execution) | Action execution | Duration-based actions | CONFIRMED | Not implemented |
| [D-013](#d-013-settlement-formation) | Settlement formation | Emergent settlements | CONFIRMED | Not implemented |
| [D-014](#d-014-economy) | Economy | Barter economy, evolving towards monetary economy in future phases | CONFIRMED | Not implemented |
| [D-015](#d-015-population-lifecycle) | Population lifecycle | Aging, reproduction and mortality | CONFIRMED | Not implemented |
| [D-016](#d-016-player-interaction) | Player interaction | Indirect influence through priorities and incentives | CONFIRMED | Not implemented |
| [D-017](#d-017-execution-architecture) | Execution architecture | Dedicated simulation thread initially, with future parallelization | CONFIRMED | Not implemented |
| [D-018](#d-018-entity-architecture) | Entity architecture | Component-based composition | CONFIRMED | Not implemented |
| [D-019](#d-019-programming-language) | Programming language | Java | CONFIRMED | IMPLEMENTED and VERIFIED by CI |
| [D-020](#d-020-build-system) | Build system | Maven | CONFIRMED | IMPLEMENTED and VERIFIED by CI |
| [D-021](#d-021-persistence) | Persistence | Local JSON files | CONFIRMED | Jackson is present; persistence is not implemented |
| [D-022](#d-022-world-scale) | World scale | Configurable medium-scale simulation | CONFIRMED | Not implemented |
| [D-023](#d-023-simulation-time-scale) | Simulation time scale | 10 simulated minutes per tick | CONFIRMED | IMPLEMENTED only as the `minutesPerTick: 10` configuration default, validated and VERIFIED by tests; no tick engine exists |
| [D-024](#d-024-environment) | Environment | Dynamic environmental simulation | CONFIRMED | Not implemented |
| [D-025](#d-025-human-perception) | Human perception | Global knowledge through a perception interface | CONFIRMED | Not implemented |
| [D-026](#d-026-production) | Production | Data-driven recipe-based production | CONFIRMED | Not implemented |
| [D-027](#d-027-occupations) | Occupations | Emergent occupational specialization | CONFIRMED | Not implemented |
| [D-028](#d-028-configuration) | Configuration | Data-driven JSON configuration | CONFIRMED | IMPLEMENTED for the simulation configuration; VERIFIED by `ConfigLoaderTest` and `SimulationConfigTest` |
| [D-029](#d-029-observability) | Observability | Structured logging, inspection, events and metrics | CONFIRMED | Partially IMPLEMENTED: plain-text SLF4J and Logback logging only |
| [D-030](#d-030-testing) | Testing | Comprehensive automated testing | CONFIRMED | Test infrastructure IMPLEMENTED and VERIFIED by CI; comprehensive coverage is pending |
| [D-031](#d-031-development-methodology) | Development methodology | Incremental simulation development | CONFIRMED | Process decision, applied through the [roadmap](../roadmap.md) |

## Decisions

### D-001 Prototype format

**Status:** CONFIRMED

**Selected approach:** CLI with independent simulation engine

**Rationale:** Inferred: A command-line prototype keeps presentation effort small while the simulation is the focus. The [vision](../vision.md) requires the engine to stay independent of its presentation layer.

**Consequences:**

- The simulation engine has no dependency on the CLI.
- The CLI does not mutate simulation state directly. It submits commands that the engine processes at tick boundaries (see D-017).
- All Phase 1 player interaction goes through the CLI.
- The engine can be tested without a CLI.

**Future considerations:** Presentation layers other than the CLI are excluded from Phase 1 and no later layer has been recorded. The CLI command set and output format are open ([OQ-017](../phase-1/scope.md#open-questions)).

**Related requirements:** [NFR-ARCH-001, NFR-ARCH-003](../phase-1/scope.md#non-functional-requirements); [Player interaction](../phase-1/scope.md#player-interaction); [Explicit exclusions](../phase-1/scope.md#explicit-exclusions).

**Implementation:** Not implemented. `src/main/java/com/theworld/Main.java` loads and logs the configuration and returns. No CLI command processing exists.

### D-002 Simulation scope

**Status:** CONFIRMED

**Selected approach:** Small autonomous civilization

**Rationale:** Inferred: The long-term ambition in the [vision](../vision.md) reaches nations and geopolitics. A small civilization is the smallest scope that still exercises needs, behaviour, resources, settlements and economy.

**Consequences:**

- Phase 1 targets one small, autonomous civilization, not nations or geopolitical competition.
- Systems are limited to those the [Phase 1 objectives](../phase-1/scope.md#objectives) require.
- Nations and geopolitical competition are excluded from Phase 1.

**Future considerations:** None have been recorded beyond the long-term [vision](../vision.md). Later-phase scope is not committed here.

**Related requirements:** [Objectives](../phase-1/scope.md#objectives); [Explicit exclusions](../phase-1/scope.md#explicit-exclusions).

**Implementation:** Not implemented.

### D-003 World representation

**Status:** CONFIRMED

**Selected approach:** Grid-based

**Rationale:** Inferred: A grid gives every location a discrete address. That suits per-tile terrain and resources, tile-based pathfinding (D-011) and stable snapshots.

**Consequences:**

- The world is a set of discrete tiles that carry terrain, geographical properties and resources.
- Humans occupy tiles.
- Dimensions come from configuration (D-022).

**Future considerations:** The boundary behaviour (bounded or wrapping) is open ([OQ-002](../phase-1/scope.md#open-questions)). The terrain catalogue is open ([OQ-003](../phase-1/scope.md#open-questions)).

**Related requirements:** [World representation](../phase-1/scope.md#world-representation) (FR-WORLD-001, FR-WORLD-005); [FR-HUMAN-003](../phase-1/scope.md#human-simulation).

**Implementation:** Not implemented.

### D-004 Tile geometry

**Status:** CONFIRMED

**Selected approach:** Hexagonal

**Rationale:** Inferred: Hexagonal tiles have six equidistant neighbours, which gives uniform movement cost and distance in all directions. That helps A* pathfinding (D-011) and avoids the diagonal-distance problem of square grids.

**Consequences:**

- Each tile has six neighbours.
- Pathfinding, distance and movement cost use hexagonal geometry.
- Axial coordinates are proposed as the initial coordinate representation, but are not confirmed.

**Future considerations:** Hex orientation (pointy-topped or flat-topped), the mapping of `width × height` profile dimensions to hex coordinates, and the coordinate representation are open ([OQ-001](../phase-1/scope.md#open-questions)).

**Related requirements:** [FR-WORLD-001, FR-WORLD-002](../phase-1/scope.md#world-representation); [OQ-001](../phase-1/scope.md#open-questions).

**Implementation:** Not implemented.

### D-005 World generation

**Status:** CONFIRMED

**Selected approach:** Seeded procedural generation

**Rationale:** Inferred: Procedural generation avoids hand-authoring a world of the configured size. Seeding makes worlds reproducible, which supports the deterministic execution goal and repeatable tests.

**Consequences:**

- The same seed and configuration always produce the same world.
- Generation distributes natural resources and places the initial population.
- All randomness uses seeded generators, and simulation logic does not depend on wall-clock time.
- Saves preserve the relevant random generator state.

**Future considerations:** The generator algorithm and how its state is captured in saves are open ([OQ-019](../phase-1/scope.md#open-questions)). The initial population placement rules are open ([OQ-015](../phase-1/scope.md#open-questions)).

**Related requirements:** [FR-WORLD-004, FR-WORLD-006, FR-WORLD-007](../phase-1/scope.md#world-representation); [NFR-DET-001, NFR-DET-002](../phase-1/scope.md#non-functional-requirements); [FR-PERSIST-005](../phase-1/scope.md#persistence).

**Implementation:** Not implemented.

### D-006 Simulation time

**Status:** CONFIRMED

**Selected approach:** Fixed-tick simulation

**Rationale:** Inferred: A fixed tick makes simulated time independent of real time. It permits manual single-stepping, deterministic system ordering and reproducible tests.

**Consequences:**

- The simulation advances in discrete ticks of equal simulated duration.
- Simulated time is separate from real-world time.
- Execution speed is configurable.
- The player can start, pause, resume and stop the simulation, and can advance ticks manually.
- Systems run in a deterministic order within each tick.

**Future considerations:** The semantics of stopping, and the behaviour when a tick exceeds its real-time budget, are open ([OQ-028](../phase-1/scope.md#open-questions)).

**Related requirements:** [Simulation time](../phase-1/scope.md#simulation-time) (FR-TIME-001 to FR-TIME-007); [INV-007](../phase-1/scope.md#state-invariants); [FR-PLAYER-002](../phase-1/scope.md#player-interaction).

**Implementation:** Not implemented. Only the `ticksPerSecond` configuration value (default 1) exists, and nothing uses it yet. See D-023 for the tick length.

### D-007 Human representation

**Status:** CONFIRMED

**Selected approach:** Individual autonomous agents

**Rationale:** Inferred: The [vision](../vision.md) requires humans with independent needs, attributes and decision-making, and emergent behaviour from their interactions. That requires modelling each human individually instead of as an aggregate.

**Consequences:**

- Every human has a unique identity, a location, physical attributes, an inventory and an action state.
- Every human selects their own actions.
- Cost scales with the number of humans (see the [performance targets](../phase-1/scope.md#performance-targets)).

**Future considerations:** The set of physical attributes is open ([OQ-006](../phase-1/scope.md#open-questions)).

**Related requirements:** [Human simulation](../phase-1/scope.md#human-simulation) (FR-HUMAN-001 to FR-HUMAN-009); [FR-AI-003](../phase-1/scope.md#human-intelligence); [INV-002](../phase-1/scope.md#state-invariants).

**Implementation:** Not implemented.

### D-008 Human decision-making

**Status:** CONFIRMED

**Selected approach:** Utility AI

**Rationale:** Inferred: Utility scoring lets competing needs, attributes and environmental conditions shape each choice. This supports emergent behaviour without scripted behaviour trees, and lets player priorities act as weights (D-016).

**Consequences:**

- Each available action receives a utility score from the human's needs, attributes, circumstances and the environment.
- Player priorities can influence scores but never guarantee compliance.
- AI decisions must be inspectable (D-029).

**Future considerations:** Considerations, response curves, weights, selection rule, tie-breaking and re-evaluation frequency are open ([OQ-008](../phase-1/scope.md#open-questions)).

**Related requirements:** [Human intelligence](../phase-1/scope.md#human-intelligence) (FR-AI-001 to FR-AI-004); [FR-OBS-008](../phase-1/scope.md#observability).

**Implementation:** Not implemented.

### D-009 Human needs

**Status:** CONFIRMED

**Selected approach:** Biological needs

**Rationale:** Inferred: Biological needs give humans concrete reasons to act and compete for resources, which drives resource use and settlement without requiring psychological or social models in Phase 1.

**Consequences:**

- Humans have hunger, thirst, energy, shelter, temperature, hygiene and safety needs.
- Health is a condition influenced by needs and environmental factors, not a need itself.
- Adverse survival conditions can cause death (D-015).
- Psychological needs and advanced social behaviour are excluded from Phase 1.

**Future considerations:** Need decay rates, thresholds, interactions and health effects are open ([OQ-007](../phase-1/scope.md#open-questions)). The ordering of milestones 1.8, 1.11 and 1.12 relative to the temperature and shelter needs is open ([OQ-029](../phase-1/scope.md#open-questions)).

**Related requirements:** [FR-HUMAN-005, FR-HUMAN-006](../phase-1/scope.md#human-simulation); [FR-POP-005](../phase-1/scope.md#population-lifecycle); [Explicit exclusions](../phase-1/scope.md#explicit-exclusions).

**Implementation:** Not implemented.

### D-010 Resources

**Status:** CONFIRMED

**Selected approach:** Dynamic renewable and non-renewable resources

**Rationale:** Inferred: Scarcity and depletion create pressure that drives movement, barter and settlement. Distinguishing renewable from non-renewable resources makes sustainable and unsustainable use differ.

**Consequences:**

- Resources are located on tiles, have quantities and can be extracted.
- Every resource is renewable or non-renewable, with maximum capacities where applicable.
- Regeneration rates are configurable.
- Resources can become scarce or depleted and depend on the environment.
- The resource invariants INV-001, INV-005 and INV-006 must hold.

**Future considerations:** The resource catalogue, capacities, regeneration models and environmental dependencies are open ([OQ-004](../phase-1/scope.md#open-questions)).

**Related requirements:** [Resources](../phase-1/scope.md#resources) (FR-RES-001 to FR-RES-007); [FR-WORLD-006](../phase-1/scope.md#world-representation); [State invariants](../phase-1/scope.md#state-invariants).

**Implementation:** Not implemented.

### D-011 Navigation

**Status:** CONFIRMED

**Selected approach:** Destination-based A* pathfinding

**Rationale:** Inferred: A human choosing a destination and letting pathfinding produce the route separates decision-making from movement. A* is a standard fit for weighted grids such as terrain-cost hexagons.

**Consequences:**

- A human chooses a destination, and A* produces the route across the hexagonal world.
- Terrain determines accessibility and movement cost.
- Pathfinding is a cost to budget at the Standard profile scale.

**Future considerations:** The terrain catalogue and movement costs are open ([OQ-003](../phase-1/scope.md#open-questions)). The world edge behaviour is open ([OQ-002](../phase-1/scope.md#open-questions)).

**Related requirements:** [Actions and movement](../phase-1/scope.md#actions-and-movement) (FR-ACT-006 to FR-ACT-008); [FR-WORLD-008](../phase-1/scope.md#world-representation).

**Implementation:** Not implemented.

### D-012 Action execution

**Status:** CONFIRMED

**Selected approach:** Duration-based actions

**Rationale:** Inferred: Actions that take simulated time let a human be busy, make progress, be interrupted and compete for time. This also connects production and construction to labour and time.

**Consequences:**

- A human performs at most one primary action at a time.
- Actions take simulated time, and progress is tracked.
- Every action has completion, cancellation and failure conditions, and can be interrupted.
- Dead humans cannot execute actions (INV-004).
- Saves preserve active actions.

**Future considerations:** Interruption rules are open ([OQ-009](../phase-1/scope.md#open-questions)). Action durations are TBD ([OQ-005, OQ-009](../phase-1/scope.md#provisional-parameters)).

**Related requirements:** [FR-ACT-001 to FR-ACT-005](../phase-1/scope.md#actions-and-movement); [FR-HUMAN-008](../phase-1/scope.md#human-simulation); [FR-PROD-003](../phase-1/scope.md#production).

**Implementation:** Not implemented.

### D-013 Settlement formation

**Status:** CONFIRMED

**Selected approach:** Emergent settlements

**Rationale:** Inferred: The [vision](../vision.md) favours emergent behaviour from individual agents. Settlements that arise from where people build and gather, instead of being placed by the engine or the player, follow the same principle.

**Consequences:**

- Humans identify suitable locations and construct shelters autonomously.
- Settlements are recognized from population concentration and infrastructure, and expand organically. They are not created directly.
- Recognition criteria are configurable.
- Formal government and political administration are excluded from Phase 1.

**Future considerations:** Site suitability, recognition and expansion defaults are open ([OQ-010](../phase-1/scope.md#open-questions)).

**Related requirements:** [Settlements](../phase-1/scope.md#settlements) (FR-SETTLE-001 to FR-SETTLE-005); [FR-PROD-005](../phase-1/scope.md#production); [Explicit exclusions](../phase-1/scope.md#explicit-exclusions).

**Implementation:** Not implemented.

### D-014 Economy

**Status:** CONFIRMED

**Selected approach:** Barter economy, evolving towards monetary economy in future phases

**Rationale:** Inferred: Barter needs no currency, banking or institutions, so it fits a small civilization and Phase 1 scope. It leaves room for the long-term ambition of national economies described in the [vision](../vision.md).

**Consequences:**

- Humans own resources in individual inventories, identify surpluses and deficits, and exchange goods through autonomous barter.
- The value a human places on a resource depends on its scarcity and on that human's needs.
- Resource exchanges preserve total quantities, except for explicitly modelled production and consumption (INV-005).
- Currency, banking, taxation and formal financial institutions are excluded from Phase 1.
- The simulation produces basic economic statistics.

**Future considerations:** A monetary economy is stated as the direction for future phases. No design or schedule has been recorded. Ownership rules, partner discovery, exchange agreement and valuation are open ([OQ-011](../phase-1/scope.md#open-questions)).

**Related requirements:** [Economy](../phase-1/scope.md#economy) (FR-ECON-001 to FR-ECON-007); [FR-HUMAN-007](../phase-1/scope.md#human-simulation); [INV-005](../phase-1/scope.md#state-invariants); [Explicit exclusions](../phase-1/scope.md#explicit-exclusions).

**Implementation:** Not implemented.

### D-015 Population lifecycle

**Status:** CONFIRMED

**Selected approach:** Aging, reproduction and mortality

**Rationale:** Inferred: A civilization that develops over time needs population turnover. Births and deaths let the population grow, decline and respond to survival conditions (D-009).

**Consequences:**

- Humans age, pass through childhood and adulthood, reproduce and die of natural causes or adverse survival conditions.
- The simulation tracks basic family relationships.
- Population changes result from births and deaths.
- Advanced genetic inheritance, education and cultural inheritance are excluded from Phase 1.

**Future considerations:** Day, season and year lengths, age stages, lifespan, reproduction conditions and family representation are open ([OQ-013](../phase-1/scope.md#open-questions)).

**Related requirements:** [Population lifecycle](../phase-1/scope.md#population-lifecycle) (FR-POP-001 to FR-POP-007); [INV-004](../phase-1/scope.md#state-invariants); [Explicit exclusions](../phase-1/scope.md#explicit-exclusions).

**Implementation:** Not implemented.

### D-016 Player interaction

**Status:** CONFIRMED

**Selected approach:** Indirect influence through priorities and incentives

**Rationale:** Inferred: The [vision](../vision.md) requires meaningful strategic influence without direct control of individual humans. Priorities and incentives that feed into Utility AI (D-008) provide that.

**Consequences:**

- The player can inspect the world, control simulation execution and speed, set resource-gathering priorities, encourage occupations and designate preferred development locations.
- Priorities influence human decisions but never guarantee compliance.
- During normal gameplay the player cannot directly override an individual human's decisions.
- Scenario tests must show that priorities change chosen actions without overriding individual decisions (AC-007).

**Future considerations:** The representation and strength of priorities and incentives, and whether debug tools may override decisions outside normal gameplay, are open ([OQ-016](../phase-1/scope.md#open-questions)). How player encouragement affects occupations is open ([OQ-012](../phase-1/scope.md#open-questions)).

**Related requirements:** [Player interaction](../phase-1/scope.md#player-interaction) (FR-PLAYER-001 to FR-PLAYER-007); [FR-AI-004](../phase-1/scope.md#human-intelligence); [Acceptance criteria](../phase-1/scope.md#acceptance-criteria).

**Implementation:** Not implemented.

### D-017 Execution architecture

**Status:** CONFIRMED

**Selected approach:** Dedicated simulation thread initially, with future parallelization

**Rationale:** Inferred: A single simulation thread that is the only writer of world state avoids locking and supports deterministic ordering. It also keeps the CLI responsive and avoids premature parallelization, while leaving a migration path.

**Consequences:**

- The simulation runs on a dedicated thread that is the single writer of world state.
- The CLI submits commands through a thread-safe queue, and the simulation processes them at tick boundaries.
- Readers outside the simulation thread see only immutable or safely published read-only snapshots.
- Systems run in a deterministic order within each tick.
- Parallel execution is not implemented in Phase 1, but the design must not block it.

**Future considerations:** Future parallelization is the stated direction. See the [architecture](../architecture.md#future-parallelization). Snapshot production strategy at scale is open ([OQ-021](../phase-1/scope.md#open-questions)). Stop and restart semantics are open ([OQ-028](../phase-1/scope.md#open-questions)).

**Related requirements:** [NFR-ARCH-002 to NFR-ARCH-004](../phase-1/scope.md#non-functional-requirements); [NFR-DET-001](../phase-1/scope.md#non-functional-requirements); [FR-TIME-005, FR-TIME-007](../phase-1/scope.md#simulation-time); [Explicit exclusions](../phase-1/scope.md#explicit-exclusions).

**Implementation:** Not implemented.

### D-018 Entity architecture

**Status:** CONFIRMED

**Selected approach:** Component-based composition

**Rationale:** Inferred: Composing entities from components avoids deep inheritance hierarchies and keeps simulation systems separate from entity data. That also eases later parallel execution (D-017).

**Consequences:**

- Entities are composed of components, and simulation systems are separate from entity data.
- No extensive inheritance hierarchy is used.
- Full ECS storage is not adopted in Phase 1.

**Future considerations:** A possible migration to ECS is a stated direction. The design must preserve a migration path without implementing ECS prematurely. See the [architecture](../architecture.md#component-based-entity-architecture).

**Related requirements:** [NFR-ARCH-005](../phase-1/scope.md#non-functional-requirements); [Explicit exclusions](../phase-1/scope.md#explicit-exclusions).

**Implementation:** Not implemented.

### D-019 Programming language

**Status:** CONFIRMED

**Selected approach:** Java

**Rationale:** Inferred: Java provides a mature, statically typed platform with strong tooling and concurrency support, which suits a long-lived simulation with a dedicated simulation thread.

**Consequences:**

- The application targets Java 25, and the build uses a JDK toolchain matching `[25,26)`.
- The compiler runs with `-Xlint:all` and treats warnings as errors.

**Future considerations:** None have been recorded.

**Related requirements:** [NFR-TECH-001](../phase-1/scope.md#non-functional-requirements).

**Implementation:** IMPLEMENTED and VERIFIED by CI. `pom.xml` sets `maven.compiler.release` to 25 and configures `maven-toolchains-plugin`. The GitHub Actions workflow `.github/workflows/ci.yml` runs on Temurin Java 25, and run 51308886087 succeeded on commit `5d9da28`.

### D-020 Build system

**Status:** CONFIRMED

**Selected approach:** Maven

**Rationale:** Inferred: Maven provides conventional lifecycle, dependency management and plugin support. The Maven Wrapper pins the build tool version for every contributor and for CI.

**Consequences:**

- The project is a single Maven module built through the Maven Wrapper.
- `maven-enforcer-plugin` enforces Maven 3.9 or later, dependency convergence, no duplicate or dynamic versions, and pinned plugin versions.
- Multi-module decomposition is not used in Phase 1.

**Future considerations:** None have been recorded.

**Related requirements:** [NFR-TECH-001](../phase-1/scope.md#non-functional-requirements); [Explicit exclusions](../phase-1/scope.md#explicit-exclusions).

**Implementation:** IMPLEMENTED and VERIFIED by CI. Evidence: `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties` (Maven 3.9.11). CI runs `./mvnw -B -V verify`, and run 51308886087 succeeded on commit `5d9da28`.

### D-021 Persistence

**Status:** CONFIRMED

**Selected approach:** Local JSON files

**Rationale:** Inferred: Local JSON files are human-readable, need no database (Phase 1 uses none), and reuse the JSON tooling chosen for configuration (D-028).

**Consequences:**

- Active simulation state is held in memory.
- Simulations are saved to and restored from local JSON files, with versioned formats.
- A save preserves simulation time, entity state, resources, active actions, player priorities and the relevant random generator state.
- Persistence is independent of the simulation engine.
- Phase 1 uses no database.
- `saves/` is ignored by `.gitignore`.

**Future considerations:** The save schema, versioning and migration policy, location and naming are open ([OQ-018](../phase-1/scope.md#open-questions)). Capturing generator state is open ([OQ-019](../phase-1/scope.md#open-questions)).

**Related requirements:** [Persistence](../phase-1/scope.md#persistence) (FR-PERSIST-001 to FR-PERSIST-005); [NFR-ARCH-006, NFR-TECH-002](../phase-1/scope.md#non-functional-requirements); [INV-008](../phase-1/scope.md#state-invariants).

**Implementation:** Not implemented. Jackson Databind 3.3.1 is a dependency in `pom.xml`, but no persistence code, save format or save location exists.

### D-022 World scale

**Status:** CONFIRMED

**Selected approach:** Configurable medium-scale simulation

**Rationale:** Inferred: A configurable size lets small worlds serve debugging and tests while a medium world serves evaluation. Medium scale is large enough for emergent behaviour yet bounded for Phase 1.

**Consequences:**

- World dimensions are configurable through four profiles: Debug 16×16, Development 32×32, Standard 128×128 and Stress 512×512.
- The Standard profile (16,384 tiles, 1,000 humans) is the Phase 1 evaluation target. The Stress profile is exploratory and not required for Phase 1 completion.
- The profiles are development targets, not verified performance guarantees.

**Future considerations:** Numeric performance targets and reference hardware are TBD ([OQ-024](../phase-1/scope.md#open-questions)). Snapshot cost at scale is open ([OQ-021](../phase-1/scope.md#open-questions)).

**Related requirements:** [FR-WORLD-003](../phase-1/scope.md#world-representation); [NFR-SCALE-001, NFR-PERF-001, NFR-PERF-002](../phase-1/scope.md#non-functional-requirements); [Performance targets](../phase-1/scope.md#performance-targets).

**Implementation:** Not implemented. No world configuration exists yet.

### D-023 Simulation time scale

**Status:** CONFIRMED

**Selected approach:** 10 simulated minutes per tick

**Rationale:** Inferred: Ten minutes divides a day into 144 ticks. That gives fine enough granularity for short actions while keeping long-run simulation tractable.

**Consequences:**

- A tick represents 10 simulated minutes by default, and the value is configurable.
- A simulated day has 144 ticks (provisional).
- The configuration rejects non-positive values.

**Future considerations:** Day, season and year lengths are open ([OQ-013](../phase-1/scope.md#open-questions)).

**Related requirements:** [FR-TIME-002](../phase-1/scope.md#simulation-time); [Provisional parameters](../phase-1/scope.md#provisional-parameters).

**Implementation:** IMPLEMENTED only as the `minutesPerTick: 10` configuration default in `src/main/resources/config/simulation.json`, validated by `SimulationConfig` and VERIFIED by `SimulationConfigTest` and `ConfigLoaderTest`. No tick engine exists.

### D-024 Environment

**Status:** CONFIRMED

**Selected approach:** Dynamic environmental simulation

**Rationale:** Inferred: A changing environment affects resources, health and decisions, so humans must adapt. This feeds the emergent behaviour described in the [vision](../vision.md).

**Consequences:**

- The environment includes simplified temperature, precipitation, day/night cycles and seasons.
- The environment affects health, resources and utility scores.
- Environmental dependencies of resources are modelled at a basic level.

**Future considerations:** The environment model is open ([OQ-014](../phase-1/scope.md#open-questions)). Resource environmental dependencies are open ([OQ-004](../phase-1/scope.md#open-questions)).

**Related requirements:** [FR-WORLD-009](../phase-1/scope.md#world-representation); [FR-HUMAN-006](../phase-1/scope.md#human-simulation); [FR-RES-007](../phase-1/scope.md#resources).

**Implementation:** Not implemented.

### D-025 Human perception

**Status:** CONFIRMED

**Selected approach:** Global knowledge through a perception interface

**Rationale:** Inferred: Global knowledge avoids modelling vision, memory and information spread in Phase 1. A dedicated perception interface keeps decision-making independent of how knowledge is obtained.

**Consequences:**

- Humans perceive the world only through a dedicated perception interface.
- In Phase 1 the interface provides global knowledge.
- Human decision-making reads the world through the interface, not through direct world access.
- Local perception, memory and individual learning are excluded from Phase 1.

**Future considerations:** Local perception, memory and individual learning may be introduced later. No design or schedule has been recorded.

**Related requirements:** [FR-AI-005](../phase-1/scope.md#human-intelligence); [Explicit exclusions](../phase-1/scope.md#explicit-exclusions).

**Implementation:** Not implemented.

### D-026 Production

**Status:** CONFIRMED

**Selected approach:** Data-driven recipe-based production

**Rationale:** Inferred: Defining recipes as data lets production rules change without code changes. It is consistent with data-driven configuration (D-028).

**Consequences:**

- Recipes transform raw materials into usable goods and require resources, labour and time.
- Humans can produce tools and construct basic shelters.
- Basic production facilities exist where recipes require them.
- Recipes are loaded from data, not hard-coded.

**Future considerations:** Recipes, durations, tools, facilities and agricultural mechanics are not specified yet ([OQ-005](../phase-1/scope.md#open-questions)).

**Related requirements:** [Production](../phase-1/scope.md#production) (FR-PROD-001 to FR-PROD-006); [FR-ECON-002](../phase-1/scope.md#economy).

**Implementation:** Not implemented.

### D-027 Occupations

**Status:** CONFIRMED

**Selected approach:** Emergent occupational specialization

**Rationale:** Inferred: Assigned occupations would contradict autonomous agents (D-007). Letting specialization arise from behaviour matches the vision of emergent behaviour.

**Consequences:**

- Occupations are not assigned. Specialization emerges from what humans do.
- The player can only encourage occupations (D-016).

**Future considerations:** The specialization mechanism and the effect of player encouragement are open ([OQ-012](../phase-1/scope.md#open-questions)).

**Related requirements:** [FR-ECON-006](../phase-1/scope.md#economy); [FR-PLAYER-004](../phase-1/scope.md#player-interaction); [AC-006](../phase-1/scope.md#acceptance-criteria).

**Implementation:** Not implemented.

### D-028 Configuration

**Status:** CONFIRMED

**Selected approach:** Data-driven JSON configuration

**Rationale:** Inferred: JSON configuration lets parameters change without code changes. It uses the same format as persistence (D-021) and is easy to validate and test.

**Consequences:**

- Configuration is JSON, validated when loaded, and invalid configuration stops startup with a clear error.
- Resource regeneration rates, settlement criteria and recipes are to be data-driven.
- `ConfigLoader` rejects unknown properties, missing creator properties, null for primitives, trailing tokens, a missing resource and a top-level JSON null. `SimulationConfig` rejects non-positive values.
- Known gaps: numeric strings such as `"10"` are accepted, and duplicate keys are accepted with the last value winning ([OQ-027](../phase-1/scope.md#open-questions)).

**Future considerations:** Loading from the file system is open ([OQ-026](../phase-1/scope.md#open-questions)). Stricter parsing is open ([OQ-027](../phase-1/scope.md#open-questions)).

**Related requirements:** [NFR-CFG-001, NFR-ARCH-007](../phase-1/scope.md#non-functional-requirements); [FR-RES-005](../phase-1/scope.md#resources); [FR-SETTLE-004](../phase-1/scope.md#settlements); [FR-PROD-001](../phase-1/scope.md#production).

**Implementation:** IMPLEMENTED for the simulation configuration (`minutesPerTick`, `ticksPerSecond`). VERIFIED by `ConfigLoaderTest` and `SimulationConfigTest`, and by CI. Evidence: `src/main/java/com/theworld/config/ConfigLoader.java`, `src/main/java/com/theworld/config/SimulationConfig.java`, `src/main/resources/config/simulation.json`. Configuration for other systems does not exist.

### D-029 Observability

**Status:** CONFIRMED

**Selected approach:** Structured logging, inspection, events and metrics

**Rationale:** Inferred: An emergent simulation is hard to understand and debug without visibility into its state and decisions. The player also needs inspection to exercise indirect control (D-016).

**Consequences:**

- The application produces structured logs, world statistics and basic performance metrics.
- Humans, tiles, settlements, economic activity and AI decisions can be inspected.
- Simulation events are tracked, with configurable retention.
- Detailed debugging can be enabled selectively.

**Future considerations:** The structured log format and events are open ([OQ-022](../phase-1/scope.md#open-questions)). Default event retention and collected metrics are open ([OQ-023](../phase-1/scope.md#open-questions)).

**Related requirements:** [Observability](../phase-1/scope.md#observability) (FR-OBS-001 to FR-OBS-011); [FR-PLAYER-001](../phase-1/scope.md#player-interaction); [FR-ECON-007](../phase-1/scope.md#economy).

**Implementation:** Partially IMPLEMENTED. SLF4J 2.0.19 with Logback Classic 1.6.10 provides plain-text console and rolling-file logging (`src/main/resources/logback.xml`), and `MainLoggingTest` checks the startup log line. Structured logging, events, metrics and inspection are not implemented.

### D-030 Testing

**Status:** CONFIRMED

**Selected approach:** Comprehensive automated testing

**Rationale:** Inferred: A deterministic simulation with many interacting systems needs automated tests to catch regressions. Seeded, fixed-tick execution (D-005, D-006) makes scenario and determinism tests possible.

**Consequences:**

- The strategy covers unit, integration, simulation scenario, determinism, state invariant and basic performance benchmark tests.
- Invariants INV-001 to INV-008 are enforced by automated tests.
- The build must pass `./mvnw verify`, and CI runs it.

**Future considerations:** The benchmarking tool is open ([OQ-025](../phase-1/scope.md#open-questions)). Numeric performance targets are TBD ([OQ-024](../phase-1/scope.md#open-questions)).

**Related requirements:** [NFR-TEST-001](../phase-1/scope.md#non-functional-requirements); [Testing strategy](../phase-1/scope.md#testing-strategy); [Acceptance criteria](../phase-1/scope.md#acceptance-criteria).

**Implementation:** Test infrastructure IMPLEMENTED and VERIFIED by CI: JUnit Jupiter 6.1.3, `maven-surefire-plugin` and `maven-failsafe-plugin` in `pom.xml`, with tests under `src/test/java/com/theworld/`. No `*IT` integration tests exist. Comprehensive coverage is pending, because the systems to test do not exist yet.

### D-031 Development methodology

**Status:** CONFIRMED

**Selected approach:** Incremental simulation development

**Rationale:** Inferred: A simulation with many interacting systems is easier to validate when each system is added in small, tested steps. It also avoids speculative abstractions and premature architecture.

**Consequences:**

- Phase 1 is delivered as ordered milestones that each add one capability (see the [roadmap](../roadmap.md#phase-1-milestones)).
- Speculative abstractions and premature parallelization, ECS, multi-module or distributed designs are avoided.
- Decisions that affect later milestones are tracked as open questions (for example [OQ-029](../phase-1/scope.md#open-questions)).

**Future considerations:** None beyond the milestone plan in the [roadmap](../roadmap.md).

**Related requirements:** [NFR-ARCH-008](../phase-1/scope.md#non-functional-requirements); [architectural constraints](../architecture.md#architectural-constraints); [OQ-029](../phase-1/scope.md#open-questions).

**Implementation:** A process decision, applied through the [roadmap](../roadmap.md). It has no source code artifact.

## Recording new decisions

**PROPOSED.** This process is a recommendation awaiting approval.

- **Next ID:** A new decision takes the next unused ID, starting at D-032. IDs are never reused.
- **Entry:** Add a summary row and a `### D-0NN Topic` section with the same fields as above: status, selected approach, rationale, consequences, future considerations, related requirements and implementation.
- **Rationale:** Record the rationale when the decision is made, not afterwards. Do not label it "Inferred:" unless it really is a reconstruction.
- **Changing a decision:** Do not rewrite the old entry. Add a new entry that supersedes it, and mark the old entry as superseded with a link to the new one. Keep the old entry's text.
- **Same change:** Update the [Phase 1 scope](../phase-1/scope.md) and any other affected documents in the same change, including requirements, open questions and the [roadmap](../roadmap.md).
- **Statuses:** A decision starts as CONFIRMED once approved. Record an implementation status only when the repository evidence supports it.
