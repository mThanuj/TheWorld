package com.theworld.simulation.time;

import com.theworld.validation.RejectedArgumentException;
import org.junit.jupiter.api.Test;

import java.util.Comparator;

import static com.theworld.testing.PropertyCheck.forAll;
import static com.theworld.testing.Rejections.assertRejected;
import static org.assertj.core.api.Assertions.assertThat;

class SimulationCalendarPropertyTest {

    private static final Comparator<SimulationDateTime> CHRONOLOGICAL = Comparator
            .comparingLong(SimulationDateTime::year)
            .thenComparingInt(SimulationDateTime::month)
            .thenComparingInt(SimulationDateTime::day)
            .thenComparingInt(SimulationDateTime::hour)
            .thenComparingInt(SimulationDateTime::minute);

    @Test
    void conversionRoundTripsToElapsedMinutes() {
        forAll(samples -> samples.longBetween(0, Long.MAX_VALUE), elapsedMinutes ->
                assertThat(toElapsedMinutes(SimulationCalendar.fromElapsedMinutes(elapsedMinutes)))
                        .isEqualTo(elapsedMinutes));
    }

    @Test
    void oneMoreMinuteIsAlwaysLater() {
        forAll(samples -> samples.longBetween(0, Long.MAX_VALUE - 1), elapsedMinutes -> {
            SimulationDateTime current = SimulationCalendar.fromElapsedMinutes(elapsedMinutes);
            SimulationDateTime next = SimulationCalendar.fromElapsedMinutes(elapsedMinutes + 1);

            assertThat(CHRONOLOGICAL.compare(next, current)).isPositive();
        });
    }

    @Test
    void calendarOrderFollowsElapsedMinuteOrder() {
        forAll(samples -> new MinutePair(samples.longBetween(0, Long.MAX_VALUE), samples.longBetween(0, Long.MAX_VALUE)),
                pair -> {
                    int calendarOrder = CHRONOLOGICAL.compare(
                            SimulationCalendar.fromElapsedMinutes(pair.first()),
                            SimulationCalendar.fromElapsedMinutes(pair.second())
                    );

                    assertThat(Integer.signum(calendarOrder)).isEqualTo(Long.compare(pair.first(), pair.second()));
                });
    }

    @Test
    void rejectsEveryNegativeElapsedMinute() {
        forAll(samples -> samples.longBetween(Long.MIN_VALUE, -1), elapsedMinutes ->
                assertRejected(RejectedArgumentException.class, SimulationCalendarRejection.NEGATIVE_ELAPSED_MINUTES,
                        () -> SimulationCalendar.fromElapsedMinutes(elapsedMinutes)));
    }

    private static long toElapsedMinutes(SimulationDateTime dateTime) {
        long months = Math.addExact(Math.multiplyExact(dateTime.year() - 1, 12L), dateTime.month() - 1);
        long days = Math.addExact(Math.multiplyExact(months, 30L), dateTime.day() - 1);
        long hours = Math.addExact(Math.multiplyExact(days, 24L), dateTime.hour());

        return Math.addExact(Math.multiplyExact(hours, 60L), dateTime.minute());
    }

    private record MinutePair(long first, long second) {
    }

}
