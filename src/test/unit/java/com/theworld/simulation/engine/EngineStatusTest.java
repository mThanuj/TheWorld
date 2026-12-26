package com.theworld.simulation.engine;

import com.theworld.validation.RejectedArgumentException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static com.theworld.simulation.engine.EngineStatus.FAILED;
import static com.theworld.simulation.engine.EngineStatus.PAUSED;
import static com.theworld.simulation.engine.EngineStatus.READY;
import static com.theworld.simulation.engine.EngineStatus.RUNNING;
import static com.theworld.simulation.engine.EngineStatus.STOPPED;
import static com.theworld.testing.Rejections.assertRejected;
import static org.assertj.core.api.Assertions.assertThat;

class EngineStatusTest {

    @Test
    void declaresExactlyTheDocumentedStatuses() {
        assertThat(EngineStatus.values()).containsExactlyInAnyOrder(READY, RUNNING, PAUSED, STOPPED, FAILED);
    }

    @ParameterizedTest
    @EnumSource(value = EngineStatus.class, names = {"STOPPED", "FAILED"})
    void terminalStatusesReportTerminal(EngineStatus status) {
        assertThat(status.isTerminal()).isTrue();
    }

    @ParameterizedTest
    @EnumSource(value = EngineStatus.class, names = {"STOPPED", "FAILED"}, mode = EnumSource.Mode.EXCLUDE)
    void nonTerminalStatusesReportNotTerminal(EngineStatus status) {
        assertThat(status.isTerminal()).isFalse();
    }

    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @CsvSource({
            "READY,   READY,   false",
            "READY,   RUNNING, true",
            "READY,   PAUSED,  false",
            "READY,   STOPPED, true",
            "READY,   FAILED,  true",

            "RUNNING, READY,   false",
            "RUNNING, RUNNING, false",
            "RUNNING, PAUSED,  true",
            "RUNNING, STOPPED, true",
            "RUNNING, FAILED,  true",

            "PAUSED,  READY,   false",
            "PAUSED,  RUNNING, true",
            "PAUSED,  PAUSED,  false",
            "PAUSED,  STOPPED, true",
            "PAUSED,  FAILED,  true",

            "STOPPED, READY,   false",
            "STOPPED, RUNNING, false",
            "STOPPED, PAUSED,  false",
            "STOPPED, STOPPED, false",
            "STOPPED, FAILED,  false",

            "FAILED,  READY,   false",
            "FAILED,  RUNNING, false",
            "FAILED,  PAUSED,  false",
            "FAILED,  STOPPED, false",
            "FAILED,  FAILED,  false"
    })
    void followsTransitionMatrix(EngineStatus current, EngineStatus target, boolean allowed) {
        assertThat(current.canTransitionTo(target)).isEqualTo(allowed);
    }

    @ParameterizedTest
    @EnumSource(EngineStatus.class)
    void rejectsNullTargetStatus(EngineStatus current) {
        assertRejected(RejectedArgumentException.class, EngineLifecycleRejection.MISSING_TARGET_STATUS,
                () -> current.canTransitionTo(null));
    }

}
