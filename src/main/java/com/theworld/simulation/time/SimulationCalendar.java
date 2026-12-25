package com.theworld.simulation.time;

public final class SimulationCalendar {

    public static final int MINUTES_PER_HOUR = 60;
    public static final int HOURS_PER_DAY = 24;
    public static final int DAYS_PER_MONTH = 30;
    public static final int MONTHS_PER_YEAR = 12;

    public static final int MINUTES_PER_DAY = MINUTES_PER_HOUR * HOURS_PER_DAY;
    public static final int MINUTES_PER_MONTH = MINUTES_PER_DAY * DAYS_PER_MONTH;
    public static final int MINUTES_PER_YEAR = MINUTES_PER_MONTH * MONTHS_PER_YEAR;
    public static final int DAYS_PER_YEAR = DAYS_PER_MONTH * MONTHS_PER_YEAR;

    private SimulationCalendar() {
    }

    public static SimulationDateTime fromElapsedMinutes(
            long elapsedMinutes
    ) {
        if (elapsedMinutes < 0) {
            throw new IllegalArgumentException("Elapsed minutes must be non-negative");
        }

        long remainingMinutes = elapsedMinutes;

        long year = remainingMinutes / MINUTES_PER_YEAR;
        year++;
        remainingMinutes %= MINUTES_PER_YEAR;

        int month = (int) (remainingMinutes / MINUTES_PER_MONTH);
        month++;
        remainingMinutes %= MINUTES_PER_MONTH;

        int day = (int) (remainingMinutes / MINUTES_PER_DAY);
        day++;
        remainingMinutes %= MINUTES_PER_DAY;

        int hour = (int) (remainingMinutes / MINUTES_PER_HOUR);
        remainingMinutes %= MINUTES_PER_HOUR;

        int minute = (int) remainingMinutes;

        return new SimulationDateTime(year, month, day, hour, minute);
    }

}
