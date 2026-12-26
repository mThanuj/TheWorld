package com.theworld.simulation.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

final class RecordingSimulationSystem implements SimulationSystem {

    private final String id;
    private final Consumer<SimulationContext> behaviour;
    private final List<SimulationContext> receivedContexts = new ArrayList<>();

    RecordingSimulationSystem(String id) {
        this(id, context -> {
        });
    }

    RecordingSimulationSystem(String id, Consumer<SimulationContext> behaviour) {
        this.id = id;
        this.behaviour = behaviour;
    }

    @Override
    public String id() {
        return this.id;
    }

    @Override
    public void execute(SimulationContext context) {
        this.receivedContexts.add(context);
        this.behaviour.accept(context);
    }

    List<SimulationContext> receivedContexts() {
        return List.copyOf(this.receivedContexts);
    }

}
