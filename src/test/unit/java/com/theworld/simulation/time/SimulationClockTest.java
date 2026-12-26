package com.theworld.simulation.time;

import com.theworld.config.SimulationConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SimulationClockTest {

    private static final SimulationConfig TEN_MINUTE_TICKS = new SimulationConfig(10, 1);

    @Test
    void startsWithNoCompletedTicksAndNoElapsedMinutes() {
        SimulationClock clock = new SimulationClock(TEN_MINUTE_TICKS);

        assertThat(clock.completedTicks()).isZero();
        assertThat(clock.elapsedMinutes()).isZero();
    }

    @Test
    void retainsConfiguredMinutesPerTick() {
        assertThat(new SimulationClock(new SimulationConfig(15, 1)).minutesPerTick()).isEqualTo(15);
    }

    @ParameterizedTest(name = "{0} advances complete {0} ticks")
    @CsvSource({"1", "144"})
    void completesOneTickPerAdvance(long advances) {
        assertThat(SimulationClocks.advancedBy(10, 1, advances).completedTicks()).isEqualTo(advances);
    }

    @ParameterizedTest(name = "{1} ticks of {0} minutes -> {2} elapsed minutes")
    @CsvSource({
            "1,    1,   1",
            "10,   144, 1440",
            "1440, 360, 518400"
    })
    void elapsedMinutesAreCompletedTicksTimesMinutesPerTick(int minutesPerTick, long ticks, long expectedElapsedMinutes) {
        assertThat(SimulationClocks.advancedBy(minutesPerTick, 1, ticks).elapsedMinutes())
                .isEqualTo(expectedElapsedMinutes);
    }

    @Test
    void rejectsNullConfiguration() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new SimulationClock(null))
                .withMessageStartingWith("Simulation config must not be null");
    }

    @Test
    void advanceThatWouldOverflowElapsedMinutesFailsWithoutChangingTheClock() {
        long lastRepresentableTick = Long.MAX_VALUE / 10;
        SimulationClock clock = new SimulationClock(TEN_MINUTE_TICKS, lastRepresentableTick);

        assertThatThrownBy(clock::advance).isInstanceOf(ArithmeticException.class);
        assertThat(clock.completedTicks()).isEqualTo(lastRepresentableTick);
        assertThat(clock.elapsedMinutes()).isEqualTo(lastRepresentableTick * 10);
    }

    @Test
    void rejectsNegativeStartingTicks() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new SimulationClock(TEN_MINUTE_TICKS, -1))
                .withMessageStartingWith("completedTicks must not be negative");
    }

    @Test
    void rejectsStartingTicksWhoseElapsedMinutesOverflow() {
        assertThatThrownBy(() -> new SimulationClock(TEN_MINUTE_TICKS, Long.MAX_VALUE / 10 + 1))
                .isInstanceOf(ArithmeticException.class);
    }

}
