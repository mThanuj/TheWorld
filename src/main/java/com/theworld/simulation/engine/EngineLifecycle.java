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
            throw new IllegalStateException("Cannot start from " + this.engineStatus);
        }

        this.transitionTo(EngineStatus.RUNNING);
    }

    public void pause() {
        if (this.engineStatus != EngineStatus.RUNNING) {
            throw new IllegalStateException("Cannot pause from " + this.engineStatus);
        }

        this.transitionTo(EngineStatus.PAUSED);
    }

    public void resume() {
        if (this.engineStatus != EngineStatus.PAUSED) {
            throw new IllegalStateException("Cannot resume from " + this.engineStatus);
        }

        this.transitionTo(EngineStatus.RUNNING);
    }

    public void stop() {
        if (this.engineStatus.isTerminal()) {
            return;
        }

        if (this.engineStatus != EngineStatus.PAUSED && this.engineStatus != EngineStatus.RUNNING && this.engineStatus != EngineStatus.READY) {
            throw new IllegalStateException("Cannot stop from " + this.engineStatus);
        }

        this.transitionTo(EngineStatus.STOPPED);
    }

    public void fail() {
        if (this.engineStatus != EngineStatus.READY && this.engineStatus != EngineStatus.PAUSED && this.engineStatus != EngineStatus.RUNNING) {
            throw new IllegalStateException("Cannot fail from " + this.engineStatus);
        }

        this.transitionTo(EngineStatus.FAILED);
    }

    private void transitionTo(EngineStatus target) {
        if (this.engineStatus.canTransitionTo(target)) {
            this.engineStatus = target;
        }
    }

}
