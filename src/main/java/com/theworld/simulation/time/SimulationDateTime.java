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
            throw SimulationDateTimeRejection.YEAR_NOT_POSITIVE.exception();
        }
    }

    private static void validateMonth(int month) {
        if (month < 1 || month > SimulationCalendar.MONTHS_PER_YEAR) {
            throw SimulationDateTimeRejection.MONTH_OUT_OF_RANGE.exception();
        }
    }

    private static void validateDay(int day) {
        if (day < 1 || day > SimulationCalendar.DAYS_PER_MONTH) {
            throw SimulationDateTimeRejection.DAY_OUT_OF_RANGE.exception();
        }
    }

    private static void validateHour(int hour) {
        if (hour < 0 || hour >= SimulationCalendar.HOURS_PER_DAY) {
            throw SimulationDateTimeRejection.HOUR_OUT_OF_RANGE.exception();
        }
    }

    private static void validateMinute(int minute) {
        if (minute < 0 || minute >= SimulationCalendar.MINUTES_PER_HOUR) {
            throw SimulationDateTimeRejection.MINUTE_OUT_OF_RANGE.exception();
        }
    }

}
