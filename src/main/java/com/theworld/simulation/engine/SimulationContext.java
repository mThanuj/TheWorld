package com.theworld.simulation.engine;

import com.theworld.simulation.time.SimulationCalendar;
import com.theworld.simulation.time.SimulationDateTime;

public record SimulationContext(
        long completedTicks,
        long elapsedMinutes,
        int minutesPerTick,
        SimulationDateTime simulationDateTime
) {
    public SimulationContext {
        validateCompletedTicks(completedTicks);
        validateElapsedMinutes(elapsedMinutes);
        validateMinutesPerTick(minutesPerTick);
        validateSimulationDateTime(simulationDateTime);
        validateElapsedMinutesMatchTicks(completedTicks, elapsedMinutes, minutesPerTick);
        validateDateTimeMatchesElapsedMinutes(elapsedMinutes, simulationDateTime);
    }

    private static void validateCompletedTicks(long completedTicks) {
        if (completedTicks < 0) {
            throw SimulationContextRejection.NEGATIVE_COMPLETED_TICKS.exception(" but was " + completedTicks);
        }
    }

    private static void validateElapsedMinutes(long elapsedMinutes) {
        if (elapsedMinutes < 0) {
            throw SimulationContextRejection.NEGATIVE_ELAPSED_MINUTES.exception(" but was " + elapsedMinutes);
        }
    }

    private static void validateMinutesPerTick(int minutesPerTick) {
        if (minutesPerTick <= 0) {
            throw SimulationContextRejection.MINUTES_PER_TICK_NOT_POSITIVE.exception(" but was " + minutesPerTick);
        }
    }

    private static void validateSimulationDateTime(SimulationDateTime simulationDateTime) {
        if (simulationDateTime == null) {
            throw SimulationContextRejection.MISSING_DATE_TIME.exception();
        }
    }

    private static void validateElapsedMinutesMatchTicks(long completedTicks, long elapsedMinutes, int minutesPerTick) {
        if (elapsedMinutes % minutesPerTick != 0 || elapsedMinutes / minutesPerTick != completedTicks) {
            throw SimulationContextRejection.ELAPSED_MINUTES_MISMATCH.exception(
                    " (" + completedTicks + " * " + minutesPerTick + ") but was " + elapsedMinutes
            );
        }
    }

    private static void validateDateTimeMatchesElapsedMinutes(long elapsedMinutes, SimulationDateTime simulationDateTime) {
        SimulationDateTime expected = SimulationCalendar.fromElapsedMinutes(elapsedMinutes);

        if (!expected.equals(simulationDateTime)) {
            throw SimulationContextRejection.DATE_TIME_MISMATCH.exception(
                    " " + expected + " for elapsedMinutes " + elapsedMinutes + " but was " + simulationDateTime
            );
        }
    }
}
