package com.theworld.simulation.engine;

public interface SimulationSystem {

    String id();

    void execute(SimulationContext simulationContext);

}
