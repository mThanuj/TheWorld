package com.theworld.simulation.pacing;

public class TickPacer {

    private final MonotonicTimeSource monotonicTimeSource;
    private final long periodNanos;
    private boolean tickInProgress;
    private boolean initialized;
    private long deadlineNanos;

    public TickPacer(
            int ticksPerSecond,
            MonotonicTimeSource monotonicTimeSource
    ) {
        validateTicksPerSecond(ticksPerSecond);

        validateMonotonicTimeSource(monotonicTimeSource);
        this.monotonicTimeSource = monotonicTimeSource;

        this.periodNanos = Math.max(1, 1_000_000_000L / ticksPerSecond);
        this.tickInProgress = false;
        this.initialized = false;
        this.deadlineNanos = 0;
    }

    public void beginTick() {
        if (this.isTickInProgress()) {
            throw TickPacerRejection.TICK_IN_PROGRESS.exception();
        }

        long currentNano = this.monotonicTimeSource.nanoTime();

        if (this.initialized && this.deadlineNanos - currentNano > 0) {
            throw TickPacerRejection.TICK_NOT_DUE.exception();
        }

        this.deadlineNanos = currentNano + this.periodNanos();
        this.tickInProgress = true;
        this.initialized = true;
    }

    public boolean endTick() {
        if (!this.isTickInProgress()) {
            throw TickPacerRejection.NO_TICK_IN_PROGRESS.exception();
        }

        long endNano = this.monotonicTimeSource.nanoTime();
        this.tickInProgress = false;

        return endNano - this.deadlineNanos > 0;
    }

    public long periodNanos() {
        return this.periodNanos;
    }

    public long remainingNanos() {
        if (!this.initialized) {
            return 0;
        }

        return Math.max(0L, this.deadlineNanos - this.monotonicTimeSource.nanoTime());
    }

    public boolean isTickInProgress() {
        return this.tickInProgress;
    }

    private static void validateTicksPerSecond(int ticksPerSecond) {
        if (ticksPerSecond <= 0) {
            throw TickPacerRejection.TICKS_PER_SECOND_NOT_POSITIVE.exception();
        }
    }

    private static void validateMonotonicTimeSource(MonotonicTimeSource monotonicTimeSource) {
        if (monotonicTimeSource == null) {
            throw TickPacerRejection.MISSING_TIME_SOURCE.exception();
        }
    }

}
