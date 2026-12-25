package com.theworld.simulation.engine;

import java.util.function.Consumer;

enum LifecycleOperation {
    START(EngineLifecycle::start),
    PAUSE(EngineLifecycle::pause),
    RESUME(EngineLifecycle::resume),
    STOP(EngineLifecycle::stop),
    FAIL(EngineLifecycle::fail);

    private final Consumer<EngineLifecycle> action;

    LifecycleOperation(Consumer<EngineLifecycle> action) {
        this.action = action;
    }

    void applyTo(EngineLifecycle lifecycle) {
        this.action.accept(lifecycle);
    }
}
