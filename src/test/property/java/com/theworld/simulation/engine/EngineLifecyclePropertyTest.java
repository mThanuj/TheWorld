package com.theworld.simulation.engine;

import com.theworld.validation.RejectedStateException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.theworld.testing.PropertyCheck.forAll;
import static com.theworld.testing.Rejections.assertRejection;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

class EngineLifecyclePropertyTest {

    private static final List<LifecycleOperation> OPERATIONS = List.of(LifecycleOperation.values());
    private static final List<EngineStatus> TERMINAL_STATUSES = List.of(EngineStatus.STOPPED, EngineStatus.FAILED);

    @Test
    void anyOperationSequenceKeepsTheLifecycleConsistent() {
        forAll(samples -> samples.listOf(20, () -> samples.oneOf(OPERATIONS)), operations -> {
            EngineLifecycle lifecycle = new EngineLifecycle();

            for (LifecycleOperation operation : operations) {
                EngineStatus before = lifecycle.status();

                Throwable failure = catchThrowable(() -> operation.applyTo(lifecycle));
                EngineStatus after = lifecycle.status();

                if (failure != null) {
                    assertRejection(failure, RejectedStateException.class, rejectionOf(operation));
                    assertThat(after).isEqualTo(before);
                } else if (after == before) {
                    assertThat(operation).isEqualTo(LifecycleOperation.STOP);
                    assertThat(before.isTerminal()).isTrue();
                } else {
                    assertThat(after).isEqualTo(targetOf(operation));
                    assertThat(before.canTransitionTo(after)).isTrue();
                }

                assertThat(lifecycle.isTerminal()).isEqualTo(after.isTerminal());
            }
        });
    }

    @Test
    void terminalStatusesAreFinal() {
        forAll(samples -> new TerminalRun(
                samples.oneOf(TERMINAL_STATUSES),
                samples.listOf(20, () -> samples.oneOf(OPERATIONS))
        ), run -> {
            EngineLifecycle lifecycle = EngineLifecycles.inStatus(run.terminal());

            for (LifecycleOperation operation : run.operations()) {
                catchThrowable(() -> operation.applyTo(lifecycle));

                assertThat(lifecycle.status()).isEqualTo(run.terminal());
            }
        });
    }

    private static EngineLifecycleRejection rejectionOf(LifecycleOperation operation) {
        return switch (operation) {
            case START -> EngineLifecycleRejection.CANNOT_START;
            case PAUSE -> EngineLifecycleRejection.CANNOT_PAUSE;
            case RESUME -> EngineLifecycleRejection.CANNOT_RESUME;
            case STOP, FAIL -> EngineLifecycleRejection.INVALID_TRANSITION;
        };
    }

    private static EngineStatus targetOf(LifecycleOperation operation) {
        return switch (operation) {
            case START, RESUME -> EngineStatus.RUNNING;
            case PAUSE -> EngineStatus.PAUSED;
            case STOP -> EngineStatus.STOPPED;
            case FAIL -> EngineStatus.FAILED;
        };
    }

    private record TerminalRun(EngineStatus terminal, List<LifecycleOperation> operations) {
    }

}
