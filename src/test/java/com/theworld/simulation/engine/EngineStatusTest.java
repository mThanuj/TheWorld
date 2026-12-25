package com.theworld.simulation.engine;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

}
