package com.theworld.simulation.system;

import com.theworld.simulation.engine.SimulationContext;

public interface SimulationSystem {

    String id();

    void execute(SimulationContext simulationContext);

}
