package com.theworld.simulation.engine;

import com.theworld.simulation.time.SimulationCalendar;
import com.theworld.simulation.time.SimulationDateTime;
import com.theworld.testing.PropertyCheck;
import org.junit.jupiter.api.Test;

import static com.theworld.testing.PropertyCheck.forAll;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class SimulationContextPropertyTest {

    private static final long MAX_TICKS = 1_000_000_000_000L;
    private static final long MAX_DISAGREEMENT = 1_000_000L;

    @Test
    void acceptsEveryInternallyConsistentContext() {
        forAll(SimulationContextPropertyTest::clockState, state -> {
            long elapsedMinutes = state.completedTicks() * state.minutesPerTick();
            SimulationDateTime dateTime = SimulationCalendar.fromElapsedMinutes(elapsedMinutes);

            SimulationContext context = new SimulationContext(state.completedTicks(), elapsedMinutes, state.minutesPerTick(), dateTime);

            assertThat(context.completedTicks()).isEqualTo(state.completedTicks());
            assertThat(context.elapsedMinutes()).isEqualTo(elapsedMinutes);
            assertThat(context.minutesPerTick()).isEqualTo(state.minutesPerTick());
            assertThat(context.simulationDateTime()).isEqualTo(dateTime);
        });
    }

    @Test
    void rejectsElapsedMinutesThatDisagreeWithTicks() {
        forAll(SimulationContextPropertyTest::disagreement, sample -> {
            ClockState state = sample.state();
            long elapsedMinutes = disagreeingMinutes(state, sample.offset(), sample.ahead());
            SimulationDateTime dateTime = SimulationCalendar.fromElapsedMinutes(elapsedMinutes);

            assertThatIllegalArgumentException()
                    .isThrownBy(() -> new SimulationContext(state.completedTicks(), elapsedMinutes, state.minutesPerTick(), dateTime))
                    .withMessageStartingWith("elapsedMinutes must equal completedTicks * minutesPerTick");
        });
    }

    @Test
    void rejectsDateTimesThatDisagreeWithElapsedMinutes() {
        forAll(SimulationContextPropertyTest::disagreement, sample -> {
            ClockState state = sample.state();
            long elapsedMinutes = state.completedTicks() * state.minutesPerTick();
            SimulationDateTime wrongDateTime = SimulationCalendar.fromElapsedMinutes(
                    disagreeingMinutes(state, sample.offset(), sample.ahead())
            );

            assertThatIllegalArgumentException()
                    .isThrownBy(() -> new SimulationContext(state.completedTicks(), elapsedMinutes, state.minutesPerTick(), wrongDateTime))
                    .withMessageStartingWith("simulationDateTime must be");
        });
    }

    private static ClockState clockState(PropertyCheck samples) {
        return new ClockState(samples.intBetween(1, 1440), samples.longBetween(0, MAX_TICKS));
    }

    private static Disagreement disagreement(PropertyCheck samples) {
        return new Disagreement(clockState(samples), samples.longBetween(1, MAX_DISAGREEMENT), samples.nextBoolean());
    }

    private static long disagreeingMinutes(ClockState state, long offset, boolean ahead) {
        long consistentMinutes = state.completedTicks() * state.minutesPerTick();

        return ahead || offset > consistentMinutes ? consistentMinutes + offset : consistentMinutes - offset;
    }

    private record ClockState(int minutesPerTick, long completedTicks) {
    }

    private record Disagreement(ClockState state, long offset, boolean ahead) {
    }

}
