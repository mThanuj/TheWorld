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
            throw new IllegalArgumentException("completedTicks must not be negative but was " + completedTicks);
        }
    }

    private static void validateElapsedMinutes(long elapsedMinutes) {
        if (elapsedMinutes < 0) {
            throw new IllegalArgumentException("elapsedMinutes must not be negative but was " + elapsedMinutes);
        }
    }

    private static void validateMinutesPerTick(int minutesPerTick) {
        if (minutesPerTick <= 0) {
            throw new IllegalArgumentException("minutesPerTick must be positive but was " + minutesPerTick);
        }
    }

    private static void validateSimulationDateTime(SimulationDateTime simulationDateTime) {
        if (simulationDateTime == null) {
            throw new IllegalArgumentException("simulationDateTime must not be null");
        }
    }

    private static void validateElapsedMinutesMatchTicks(long completedTicks, long elapsedMinutes, int minutesPerTick) {
        if (elapsedMinutes % minutesPerTick != 0 || elapsedMinutes / minutesPerTick != completedTicks) {
            throw new IllegalArgumentException(
                    "elapsedMinutes must equal completedTicks * minutesPerTick (" + completedTicks + " * "
                            + minutesPerTick + ") but was " + elapsedMinutes
            );
        }
    }

    private static void validateDateTimeMatchesElapsedMinutes(long elapsedMinutes, SimulationDateTime simulationDateTime) {
        SimulationDateTime expected = SimulationCalendar.fromElapsedMinutes(elapsedMinutes);

        if (!expected.equals(simulationDateTime)) {
            throw new IllegalArgumentException(
                    "simulationDateTime must be " + expected + " for elapsedMinutes " + elapsedMinutes
                            + " but was " + simulationDateTime
            );
        }
    }
}
