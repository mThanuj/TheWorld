package com.theworld.simulation.engine;

public class EngineLifecycle {

    private EngineStatus engineStatus;

    public EngineLifecycle() {
        this.engineStatus = EngineStatus.READY;
    }

    public EngineStatus status() {
        return this.engineStatus;
    }

    public boolean isTerminal() {
        return this.engineStatus.isTerminal();
    }

    public void start() {
        if (this.engineStatus != EngineStatus.READY) {
            throw EngineLifecycleRejection.CANNOT_START.exception(" " + this.engineStatus);
        }

        this.transitionTo(EngineStatus.RUNNING);
    }

    public void pause() {
        if (this.engineStatus != EngineStatus.RUNNING) {
            throw EngineLifecycleRejection.CANNOT_PAUSE.exception(" " + this.engineStatus);
        }

        this.transitionTo(EngineStatus.PAUSED);
    }

    public void resume() {
        if (this.engineStatus != EngineStatus.PAUSED) {
            throw EngineLifecycleRejection.CANNOT_RESUME.exception(" " + this.engineStatus);
        }

        this.transitionTo(EngineStatus.RUNNING);
    }

    public void stop() {
        if (this.engineStatus.isTerminal()) {
            return;
        }

        this.transitionTo(EngineStatus.STOPPED);
    }

    public void fail() {
        this.transitionTo(EngineStatus.FAILED);
    }

    private void transitionTo(EngineStatus target) {
        if (!this.engineStatus.canTransitionTo(target)) {
            throw EngineLifecycleRejection.INVALID_TRANSITION.exception(" " + this.engineStatus + " to " + target);
        }

        this.engineStatus = target;
    }

}
