package com.theworld.simulation.engine;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

class EngineLifecycleTest {

    @Test
    void startsInReadyStatus() {
        assertThat(new EngineLifecycle().status()).isEqualTo(EngineStatus.READY);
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
    void appliesValidOperation(String scenario, EngineStatus initial, LifecycleOperation operation,
                               EngineStatus expected) {
        EngineLifecycle lifecycle = EngineLifecycles.inStatus(initial);

        operation.applyTo(lifecycle);

        assertThat(lifecycle.status()).isEqualTo(expected);
    }

    @ParameterizedTest(name = "stopping a {0} engine leaves it {0}")
    @CsvSource({"STOPPED", "FAILED"})
    void stoppingATerminalEngineIsANoOp(EngineStatus terminal) {
        EngineLifecycle lifecycle = EngineLifecycles.inStatus(terminal);

        assertThatCode(lifecycle::stop).doesNotThrowAnyException();
        assertThat(lifecycle.status()).isEqualTo(terminal);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "redundant start,        RUNNING, START",
            "start paused engine,    PAUSED,  START",
            "restart stopped engine, STOPPED, START",
            "restart failed engine,  FAILED,  START",
            "pause ready engine,     READY,   PAUSE",
            "redundant pause,        PAUSED,  PAUSE",
            "pause stopped engine,   STOPPED, PAUSE",
            "pause failed engine,    FAILED,  PAUSE",
            "resume ready engine,    READY,   RESUME",
            "redundant resume,       RUNNING, RESUME",
            "resume stopped engine,  STOPPED, RESUME",
            "resume failed engine,   FAILED,  RESUME",
            "fail stopped engine,    STOPPED, FAIL",
            "fail failed engine,     FAILED,  FAIL"
    })
    void rejectsInvalidOperationAndPreservesStatus(String scenario, EngineStatus initial,
                                                   LifecycleOperation operation) {
        EngineLifecycle lifecycle = EngineLifecycles.inStatus(initial);

        assertThatIllegalStateException().isThrownBy(() -> operation.applyTo(lifecycle));
        assertThat(lifecycle.status()).isEqualTo(initial);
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
        assertThat(EngineLifecycles.inStatus(status).isTerminal()).isEqualTo(terminal);
    }

}
