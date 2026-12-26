package com.theworld.simulation.time;

import com.theworld.config.SimulationConfig;
import org.junit.jupiter.api.Test;

import static com.theworld.testing.PropertyCheck.forAll;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SimulationClockPropertyTest {

    @Test
    void advancingCompletesExactlyThatManyTicks() {
        forAll(samples -> new Advance(samples.intBetween(1, 1440), samples.intBetween(0, 5000)), advance -> {
            SimulationClock clock = SimulationClocks.advancedBy(advance.minutesPerTick(), 1, advance.ticks());

            assertThat(clock.completedTicks()).isEqualTo(advance.ticks());
            assertThat(clock.elapsedMinutes()).isEqualTo((long) advance.ticks() * advance.minutesPerTick());
        });
    }

    @Test
    void tickRateDoesNotChangeSimulatedTime() {
        forAll(samples -> new TickRate(samples.intBetween(1, 1000), samples.intBetween(0, 5000)), rate ->
                assertThat(SimulationClocks.advancedBy(10, rate.ticksPerSecond(), rate.ticks()).elapsedMinutes())
                        .isEqualTo(SimulationClocks.advancedBy(10, 1, rate.ticks()).elapsedMinutes()));
    }

    @Test
    void advancingEitherCompletesOneMoreTickOrLeavesTheClockUnchanged() {
        forAll(samples -> {
            int minutesPerTick = samples.intBetween(1, Integer.MAX_VALUE);

            return new ClockState(minutesPerTick, samples.longBetween(0, Long.MAX_VALUE / minutesPerTick));
        }, state -> {
            SimulationClock clock = new SimulationClock(new SimulationConfig(state.minutesPerTick(), 1), state.ticks());

            if (state.ticks() < Long.MAX_VALUE / state.minutesPerTick()) {
                clock.advance();

                assertThat(clock.completedTicks()).isEqualTo(state.ticks() + 1);
                assertThat(clock.elapsedMinutes()).isEqualTo((state.ticks() + 1) * state.minutesPerTick());
            } else {
                assertThatThrownBy(clock::advance).isInstanceOf(ArithmeticException.class);
                assertThat(clock.completedTicks()).isEqualTo(state.ticks());
            }
        });
    }

    private record Advance(int minutesPerTick, int ticks) {
    }

    private record TickRate(int ticksPerSecond, int ticks) {
    }

    private record ClockState(int minutesPerTick, long ticks) {
    }

}
