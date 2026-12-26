package com.theworld.simulation.time;

import com.theworld.validation.RejectionKind;
import com.theworld.validation.RejectionReason;

public enum SimulationDateTimeRejection implements RejectionReason {
    YEAR_NOT_POSITIVE(RejectionKind.ARGUMENT, "Year must be greater than 0"),
    MONTH_OUT_OF_RANGE(RejectionKind.ARGUMENT, "Months should be between 1 and " + SimulationCalendar.MONTHS_PER_YEAR),
    DAY_OUT_OF_RANGE(RejectionKind.ARGUMENT, "Days should be between 1 and " + SimulationCalendar.DAYS_PER_MONTH),
    HOUR_OUT_OF_RANGE(RejectionKind.ARGUMENT, "Hour should be between 0 and " + (SimulationCalendar.HOURS_PER_DAY - 1)),
    MINUTE_OUT_OF_RANGE(RejectionKind.ARGUMENT, "Minute should be between 0 and " + (SimulationCalendar.MINUTES_PER_HOUR - 1));

    private final RejectionKind kind;
    private final String message;

    SimulationDateTimeRejection(RejectionKind kind, String message) {
        this.kind = kind;
        this.message = message;
    }

    @Override
    public String message() {
        return this.message;
    }

    @Override
    public RejectionKind kind() {
        return this.kind;
    }

}
