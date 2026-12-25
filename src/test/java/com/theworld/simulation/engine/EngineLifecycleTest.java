package com.theworld.simulation.engine;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class EngineLifecycleTest {

    @Test
    void startsInReadyStatus() {
        assertEquals(EngineStatus.READY, new EngineLifecycle().status());
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "start ready engine,    READY,   START,  RUNNING",
            "pause running engine,  RUNNING, PAUSE,  PAUSED",
            "resume paused engine,  PAUSED,  RESUME, RUNNING",
            "stop ready engine,     READY,   STOP,   STOPPED",
            "stop running engine,   RUNNING, STOP,   STOPPED",
            "stop paused engine,    PAUSED,  STOP,   STOPPED",
            "fail ready engine,     READY,   FAIL,   FAILED",
            "fail running engine,   RUNNING, FAIL,   FAILED",
            "fail paused engine,    PAUSED,  FAIL,   FAILED"
    })
    void appliesValidOperation(String scenario, EngineStatus initial, Operation operation, EngineStatus expected) {
        EngineLifecycle lifecycle = lifecycleIn(initial);

        operation.applyTo(lifecycle);

        assertEquals(expected, lifecycle.status());
    }

    @Test
    void repeatedStopRemainsStopped() {
        EngineLifecycle lifecycle = lifecycleIn(EngineStatus.STOPPED);

        assertDoesNotThrow(lifecycle::stop);
        assertEquals(EngineStatus.STOPPED, lifecycle.status());
    }

    @Test
    void stoppingFailedEngineRemainsFailed() {
        EngineLifecycle lifecycle = lifecycleIn(EngineStatus.FAILED);

        assertDoesNotThrow(lifecycle::stop);
        assertEquals(EngineStatus.FAILED, lifecycle.status());
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "redundant start,         RUNNING, START",
            "start paused engine,     PAUSED,  START",
            "restart stopped engine,  STOPPED, START",
            "restart failed engine,   FAILED,  START",
            "pause ready engine,      READY,   PAUSE",
            "redundant pause,         PAUSED,  PAUSE",
            "pause stopped engine,    STOPPED, PAUSE",
            "pause failed engine,     FAILED,  PAUSE",
            "resume ready engine,     READY,   RESUME",
            "redundant resume,        RUNNING, RESUME",
            "resume stopped engine,   STOPPED, RESUME",
            "resume failed engine,    FAILED,  RESUME",
            "fail stopped engine,     STOPPED, FAIL",
            "fail failed engine,      FAILED,  FAIL"
    })
    void rejectsInvalidOperationAndPreservesStatus(String scenario, EngineStatus initial, Operation operation) {
        EngineLifecycle lifecycle = lifecycleIn(initial);

        assertThrows(IllegalStateException.class, () -> operation.applyTo(lifecycle));
        assertEquals(initial, lifecycle.status());
    }

    @ParameterizedTest(name = "{0} terminal: {1}")
    @CsvSource({
            "READY,   false",
            "RUNNING, false",
            "PAUSED,  false",
            "STOPPED, true",
            "FAILED,  true"
    })
    void reportsWhetherStatusIsTerminal(EngineStatus status, boolean terminal) {
        assertEquals(terminal, lifecycleIn(status).isTerminal());
    }

    private static EngineLifecycle lifecycleIn(EngineStatus status) {
        EngineLifecycle lifecycle = new EngineLifecycle();

        switch (status) {
            case READY -> {
            }
            case RUNNING -> lifecycle.start();
            case PAUSED -> {
                lifecycle.start();
                lifecycle.pause();
            }
            case STOPPED -> lifecycle.stop();
            case FAILED -> lifecycle.fail();
        }

        assertEquals(status, lifecycle.status(), "setup did not reach " + status);

        return lifecycle;
    }

    enum Operation {
        START(EngineLifecycle::start),
        PAUSE(EngineLifecycle::pause),
        RESUME(EngineLifecycle::resume),
        STOP(EngineLifecycle::stop),
        FAIL(EngineLifecycle::fail);

        private final Consumer<EngineLifecycle> action;

        Operation(Consumer<EngineLifecycle> action) {
            this.action = action;
        }

        void applyTo(EngineLifecycle lifecycle) {
            this.action.accept(lifecycle);
        }
    }

}
