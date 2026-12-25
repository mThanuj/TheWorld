package com.theworld.simulation.engine;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

public class EngineStatusTest {

    @Test
    void declaresLifecycleStatusesInOrder() {
        EngineStatus[] expected = {
                EngineStatus.READY,
                EngineStatus.RUNNING,
                EngineStatus.PAUSED,
                EngineStatus.STOPPED,
                EngineStatus.FAILED
        };

        assertArrayEquals(expected, EngineStatus.values());
    }

    @ParameterizedTest
    @EnumSource(value = EngineStatus.class, names = {"STOPPED", "FAILED"})
    void terminalStatusesReportTerminal(EngineStatus status) {
        assertTrue(status.isTerminal());
    }

    @ParameterizedTest
    @EnumSource(value = EngineStatus.class, names = {"STOPPED", "FAILED"}, mode = EnumSource.Mode.EXCLUDE)
    void nonTerminalStatusesReportNotTerminal(EngineStatus status) {
        assertFalse(status.isTerminal());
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
        assertEquals(allowed, current.canTransitionTo(target));
    }

    @ParameterizedTest
    @EnumSource(EngineStatus.class)
    void rejectsNullTargetStatus(EngineStatus current) {
        assertThrows(IllegalArgumentException.class, () -> current.canTransitionTo(null));
    }

}
