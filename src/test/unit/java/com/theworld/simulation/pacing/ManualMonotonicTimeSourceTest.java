package com.theworld.simulation.pacing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class ManualMonotonicTimeSourceTest {

    @ParameterizedTest(name = "starts at {0}")
    @ValueSource(longs = {0, 1, -1, Long.MIN_VALUE, Long.MAX_VALUE})
    void startsAtTheGivenReading(long initialNanos) {
        MonotonicTimeSource source = new ManualMonotonicTimeSource(initialNanos);

        long reading = source.nanoTime();

        assertThat(reading).isEqualTo(initialNanos);
    }

    @Test
    void keepsTheSameReadingUntilAdvanced() {
        MonotonicTimeSource source = new ManualMonotonicTimeSource(42);

        long first = source.nanoTime();
        long second = source.nanoTime();

        assertThat(second).isEqualTo(first).isEqualTo(42);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "from zero by one,             0,   1,                   1",
            "from a negative reading,      -10, 15,                  5",
            "by zero,                      100, 0,                   100",
            "by the largest advance,       0,   9223372036854775807, 9223372036854775807"
    })
    void advancesByExactlyTheGivenNanoseconds(String scenario, long initialNanos, long advance, long expected) {
        ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(initialNanos);

        source.advanceNanos(advance);

        assertThat(source.nanoTime()).isEqualTo(expected);
    }

    @Test
    void accumulatesSuccessiveAdvances() {
        ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(1_000);

        source.advanceNanos(250);
        source.advanceNanos(0);
        source.advanceNanos(750);

        assertThat(source.nanoTime()).isEqualTo(2_000);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "past the largest reading,  9223372036854775802, 10, -9223372036854775804",
            "onto the smallest reading, 9223372036854775807, 1,  -9223372036854775808"
    })
    void wrapsAroundWhileTheDifferenceStaysTheElapsedTime(String scenario, long initialNanos, long advance,
                                                          long expected) {
        ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(initialNanos);
        long before = source.nanoTime();

        source.advanceNanos(advance);

        assertThat(source.nanoTime()).isEqualTo(expected);
        assertThat(source.nanoTime() - before).isEqualTo(advance);
    }

    @ParameterizedTest(name = "by {0}")
    @ValueSource(longs = {-1, Long.MIN_VALUE})
    void rejectsAdvancingBackwardsAndKeepsTheReading(long advance) {
        ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(500);

        assertThatExceptionOfType(AssertionError.class)
                .isThrownBy(() -> source.advanceNanos(advance))
                .withMessageStartingWith("[nanoseconds to advance]");

        assertThat(source.nanoTime()).isEqualTo(500);
    }

}
