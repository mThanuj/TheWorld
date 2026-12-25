package com.theworld.simulation.engine;

import java.util.ArrayList;
import java.util.List;

final class RecordingSimulationSystem implements SimulationSystem {

    private final String id;
    private final List<SimulationContext> receivedContexts = new ArrayList<>();

    RecordingSimulationSystem(String id) {
        this.id = id;
    }

    @Override
    public String id() {
        return this.id;
    }

    @Override
    public void execute(SimulationContext context) {
        this.receivedContexts.add(context);
    }

    List<SimulationContext> receivedContexts() {
        return List.copyOf(this.receivedContexts);
    }

}
