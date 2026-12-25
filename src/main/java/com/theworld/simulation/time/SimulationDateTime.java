package com.theworld.simulation.time;

public record SimulationDateTime(
        long year,
        int month,
        int day,
        int hour,
        int minute
) {
    public SimulationDateTime {
        validateYear(year);
        validateMonth(month);
        validateDay(day);
        validateHour(hour);
        validateMinute(minute);
    }

    private static void validateYear(long year) {
        if (year < 1) {
            throw new IllegalArgumentException("Year must be greater than 0");
        }
    }

    private static void validateMonth(int month) {
        if (month < 1 || month > SimulationCalendar.MONTHS_PER_YEAR) {
            throw new IllegalArgumentException("Months should be between 1 and " + SimulationCalendar.MONTHS_PER_YEAR);
        }
    }

    private static void validateDay(int day) {
        if (day < 1 || day > SimulationCalendar.DAYS_PER_MONTH) {
            throw new IllegalArgumentException("Days should be between 1 and " + SimulationCalendar.DAYS_PER_MONTH);
        }
    }

    private static void validateHour(int hour) {
        if (hour < 0 || hour >= SimulationCalendar.HOURS_PER_DAY) {
            throw new IllegalArgumentException("Hour should be between 0 and " + (SimulationCalendar.HOURS_PER_DAY - 1));
        }
    }

    private static void validateMinute(int minute) {
        if (minute < 0 || minute >= SimulationCalendar.MINUTES_PER_HOUR) {
            throw new IllegalArgumentException("Minute should be between 0 and " + (SimulationCalendar.MINUTES_PER_HOUR - 1));
        }
    }

}
