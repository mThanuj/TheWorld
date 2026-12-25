package com.theworld.simulation.engine;

import static org.assertj.core.api.Assertions.assertThat;

final class EngineLifecycles {

    private EngineLifecycles() {
    }

    static EngineLifecycle inStatus(EngineStatus status) {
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

        assertThat(lifecycle.status()).as("setup did not reach %s", status).isEqualTo(status);

        return lifecycle;
    }

}
