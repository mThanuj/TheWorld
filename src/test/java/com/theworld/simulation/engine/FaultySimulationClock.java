package com.theworld.simulation.engine;

import com.theworld.config.SimulationConfig;
import com.theworld.simulation.time.SimulationClock;

import static org.assertj.core.api.Assertions.assertThat;

final class FaultySimulationClock extends SimulationClock {

    private final int reportedMinutesPerTick;
    private Throwable nextReadFailure;

    FaultySimulationClock(int minutesPerTick) {
        this(minutesPerTick, minutesPerTick);
    }

    FaultySimulationClock(int minutesPerTick, int reportedMinutesPerTick) {
        super(new SimulationConfig(minutesPerTick, 1));
        this.reportedMinutesPerTick = reportedMinutesPerTick;
    }

    void failNextReadWith(Throwable failure) {
        assertThat(failure).as("failure").isInstanceOfAny(RuntimeException.class, Error.class);
        this.nextReadFailure = failure;
    }

    @Override
    public long completedTicks() {
        this.failIfArmed();
        return super.completedTicks();
    }

    @Override
    public long elapsedMinutes() {
        this.failIfArmed();
        return super.elapsedMinutes();
    }

    @Override
    public int minutesPerTick() {
        this.failIfArmed();
        return this.reportedMinutesPerTick;
    }

    private void failIfArmed() {
        Throwable failure = this.nextReadFailure;
        this.nextReadFailure = null;

        if (failure instanceof Error error) {
            throw error;
        }

        if (failure instanceof RuntimeException exception) {
            throw exception;
        }
    }

}
