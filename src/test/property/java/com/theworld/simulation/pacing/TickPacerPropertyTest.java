package com.theworld.simulation.pacing;

import com.theworld.testing.PropertyCheck;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.IntStream;

import static com.theworld.testing.PropertyCheck.forAll;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.Assertions.fail;

class TickPacerPropertyTest {

    private static final long NANOS_PER_SECOND = 1_000_000_000L;
    private static final long LONGEST_STEP_NANOS = Long.MAX_VALUE / 64;
    private static final long WRAPAROUND_MARGIN_NANOS = 4 * NANOS_PER_SECOND;
    private static final int MOST_TICKS = 16;
    private static final int MOST_OPERATIONS = 40;
    private static final String TICK_IN_PROGRESS = "Tick already in progress";
    private static final String NEXT_TICK_NOT_DUE = "Next tick is not due";
    private static final String NO_TICK_IN_PROGRESS = "No tick in progress";
    private static final List<String> RULES = List.of(TICK_IN_PROGRESS, NEXT_TICK_NOT_DUE, NO_TICK_IN_PROGRESS);
    private static final List<OperationKind> OPERATION_KINDS = List.of(OperationKind.values());
    private static final List<TimestampRegion> TIMESTAMP_REGIONS = List.of(TimestampRegion.values());
    private static final List<Throwable> TIME_SOURCE_FAILURES = List.of(
            new IllegalStateException("monotonic clock unavailable"),
            new AssertionError("monotonic clock error")
    );

    @Test
    void everyPositiveSpeedHasAPeriodFromOneNanosecondToOneSecond() {
        forAll(samples -> samples.intBetween(1, Integer.MAX_VALUE), ticksPerSecond ->
                assertThat(new TickPacer(ticksPerSecond, new ManualMonotonicTimeSource(0)).periodNanos())
                        .isBetween(1L, NANOS_PER_SECOND));
    }

    @Test
    void thePeriodIsTheLargestWholeNumberOfNanosecondsThatFitsEachTickIntoOneSecond() {
        forAll(samples -> samples.intBetween(1, 1_000_000_000), ticksPerSecond -> {
            long period = new TickPacer(ticksPerSecond, new ManualMonotonicTimeSource(0)).periodNanos();

            assertThat(period * ticksPerSecond).isLessThanOrEqualTo(NANOS_PER_SECOND);
            assertThat((period + 1) * ticksPerSecond).isGreaterThan(NANOS_PER_SECOND);
        });
    }

    @Test
    void speedsAboveOneBillionTicksPerSecondHaveTheOneNanosecondMinimumPeriod() {
        forAll(samples -> samples.intBetween(1_000_000_001, Integer.MAX_VALUE), ticksPerSecond ->
                assertThat(new TickPacer(ticksPerSecond, new ManualMonotonicTimeSource(0)).periodNanos())
                        .isEqualTo(1));
    }

    @Test
    void theRemainingWaitIsTheUnusedPortionOfThePeriod() {
        forAll(samples -> {
            int ticksPerSecond = anySpeed(samples);
            long period = periodOf(ticksPerSecond);

            return new TimedTick(ticksPerSecond, period, anyTimestamp(samples), samples.longBetween(0, period));
        }, tick -> {
            ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(tick.origin());
            TickPacer pacer = new TickPacer(tick.ticksPerSecond(), source);
            pacer.beginTick();
            source.advanceNanos(tick.executionNanos());

            long duringTheTick = pacer.remainingNanos();
            pacer.endTick();
            long afterTheTick = pacer.remainingNanos();

            assertThat(duringTheTick).isEqualTo(tick.period() - tick.executionNanos());
            assertThat(afterTheTick).isEqualTo(tick.period() - tick.executionNanos());
        });
    }

    @Test
    void endTickReportsAnOverrunExactlyWhenTheExecutionExceedsThePeriod() {
        forAll(samples -> {
            int ticksPerSecond = anySpeed(samples);
            long period = periodOf(ticksPerSecond);
            long execution = samples.nextBoolean()
                    ? samples.longBetween(0, period)
                    : samples.longBetween(period + 1, Long.MAX_VALUE);

            return new TimedTick(ticksPerSecond, period, anyTimestamp(samples), execution);
        }, tick -> {
            ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(tick.origin());
            TickPacer pacer = new TickPacer(tick.ticksPerSecond(), source);
            pacer.beginTick();
            source.advanceNanos(tick.executionNanos());

            boolean overrun = pacer.endTick();

            assertThat(overrun).isEqualTo(tick.executionNanos() > tick.period());
        });
    }

    @Test
    void theRemainingWaitIsNeverNegative() {
        forAll(samples -> {
            int ticksPerSecond = anySpeed(samples);
            long period = periodOf(ticksPerSecond);

            return new ReadingSchedule(
                    ticksPerSecond,
                    period,
                    anyTimestamp(samples),
                    samples.listOf(MOST_TICKS, () -> anyWait(samples, period)),
                    samples.listOf(MOST_TICKS, () -> anyWait(samples, period))
            );
        }, schedule -> {
            ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(schedule.origin());
            TickPacer pacer = new TickPacer(schedule.ticksPerSecond(), source);
            List<Long> remaining = new ArrayList<>();
            List<Long> unusedPortions = new ArrayList<>();
            long elapsed = 0;

            pacer.beginTick();
            for (long wait : schedule.waitsDuringTheTick()) {
                source.advanceNanos(wait);
                elapsed += wait;
                remaining.add(pacer.remainingNanos());
                unusedPortions.add(Math.max(0, schedule.period() - elapsed));
            }
            pacer.endTick();
            for (long wait : schedule.waitsAfterTheTick()) {
                source.advanceNanos(wait);
                elapsed += wait;
                remaining.add(pacer.remainingNanos());
                unusedPortions.add(Math.max(0, schedule.period() - elapsed));
            }

            assertThat(remaining).allSatisfy(wait -> assertThat(wait).isNotNegative());
            assertThat(remaining).isEqualTo(unusedPortions);
        });
    }

    @Test
    void timelyTicksBeginExactlyOnePeriodApartWhateverTheirExecutionTimes() {
        forAll(samples -> {
            int ticksPerSecond = anySpeed(samples);
            long period = periodOf(ticksPerSecond);

            return new TimelyRun(
                    ticksPerSecond,
                    period,
                    anyTimestamp(samples),
                    IntStream.range(0, samples.intBetween(2, MOST_TICKS))
                            .mapToObj(index -> samples.longBetween(0, period))
                            .toList()
            );
        }, run -> {
            ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(run.origin());
            TickPacer pacer = new TickPacer(run.ticksPerSecond(), source);
            List<Long> starts = new ArrayList<>();
            List<Boolean> overruns = new ArrayList<>();

            for (long execution : run.executions()) {
                source.advanceNanos(pacer.remainingNanos());
                pacer.beginTick();
                starts.add(source.nanoTime());
                source.advanceNanos(execution);
                overruns.add(pacer.endTick());
            }

            assertThat(starts.getFirst()).isEqualTo(run.origin());
            assertThat(IntStream.range(1, starts.size()).mapToObj(index -> starts.get(index) - starts.get(index - 1)))
                    .containsOnly(run.period());
            assertThat(overruns).containsOnly(false);
        });
    }

    @Test
    void overrunsAndLateStartsAccumulateNoTimingDebt() {
        forAll(samples -> {
            int ticksPerSecond = anySpeed(samples);
            long period = periodOf(ticksPerSecond);

            return new LateRun(
                    ticksPerSecond,
                    period,
                    anyTimestamp(samples),
                    IntStream.range(0, samples.intBetween(1, MOST_TICKS))
                            .mapToObj(index -> anyTickTiming(samples, period))
                            .toList()
            );
        }, run -> {
            ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(run.origin());
            TickPacer pacer = new TickPacer(run.ticksPerSecond(), source);
            List<Long> budgets = new ArrayList<>();
            List<Boolean> overruns = new ArrayList<>();
            List<Long> waits = new ArrayList<>();

            for (TickTiming tick : run.ticks()) {
                pacer.beginTick();
                budgets.add(pacer.remainingNanos());
                source.advanceNanos(tick.executionNanos());
                overruns.add(pacer.endTick());
                long wait = pacer.remainingNanos();
                waits.add(wait);
                source.advanceNanos(wait + tick.latenessNanos());
            }

            assertThat(budgets).containsOnly(run.period());
            assertThat(overruns).isEqualTo(run.ticks().stream()
                    .map(tick -> tick.executionNanos() > run.period())
                    .toList());
            assertThat(waits).isEqualTo(run.ticks().stream()
                    .map(tick -> Math.max(0, run.period() - tick.executionNanos()))
                    .toList());
        });
    }

    @Test
    void pacingOutcomesDependOnlyOnDifferencesBetweenTimestamps() {
        forAll(samples -> {
            int ticksPerSecond = anySpeed(samples);
            long period = periodOf(ticksPerSecond);
            List<Operation> operations = samples.listOf(MOST_OPERATIONS, () -> anyOperation(samples, period, false));
            long crossingOrigin = Long.MAX_VALUE - samples.longBetween(0, mostAdvancedBy(operations, period));

            return new RelocatedRun(ticksPerSecond, anyTimestamp(samples), crossingOrigin, operations);
        }, run -> assertThat(outcomesFrom(run.crossingOrigin(), run))
                .isEqualTo(outcomesFrom(run.origin(), run)));
    }

    @Test
    void rejectedOperationsInAnySequenceLeaveThePacingStateUnchanged() {
        forAll(samples -> anyOperationRun(samples, false), TickPacerPropertyTest::assertFollowsTheReferencePacer);
    }

    @Test
    void timeSourceFailuresInAnySequenceLeaveThePacingStateUnchanged() {
        forAll(samples -> anyOperationRun(samples, true), TickPacerPropertyTest::assertFollowsTheReferencePacer);
    }

    private static void assertFollowsTheReferencePacer(OperationRun run) {
        FaultyMonotonicTimeSource source = new FaultyMonotonicTimeSource(run.origin());
        TickPacer pacer = new TickPacer(run.ticksPerSecond(), source);
        ReferencePacer reference = new ReferencePacer(run.period());

        for (Operation operation : run.operations()) {
            Observation before = Observation.of(pacer);

            if (operation.failure() != null && reference.specifiesAFailureOutcomeFor(operation.kind())) {
                applyWithAFailingTimeSource(operation, pacer, source, reference, before);
            } else {
                applyToBoth(operation, pacer, source, reference, before);
            }

            assertThat(Observation.of(pacer)).as("after %s", operation).isEqualTo(reference.observation());
        }
    }

    private static void applyToBoth(Operation operation, TickPacer pacer, FaultyMonotonicTimeSource source,
                                    ReferencePacer reference, Observation before) {
        switch (operation.kind()) {
            case BEGIN -> reference.beginRejection().ifPresentOrElse(
                    rule -> assertRejectedWithoutChange(pacer::beginTick, rule, pacer, before),
                    () -> {
                        pacer.beginTick();
                        reference.begin();
                    });
            case END -> reference.endRejection().ifPresentOrElse(
                    rule -> assertRejectedWithoutChange(pacer::endTick, rule, pacer, before),
                    () -> {
                        boolean overrun = pacer.endTick();
                        assertThat(overrun).as("overrun").isEqualTo(reference.end());
                    });
            case REMAINING -> assertThat(pacer.remainingNanos()).isEqualTo(reference.remainingNanos());
            case ADVANCE -> advanceBoth(operation.nanos(), source, reference);
            case AWAIT_DEADLINE -> advanceBoth(reference.remainingNanos(), source, reference);
        }
    }

    private static void applyWithAFailingTimeSource(Operation operation, TickPacer pacer,
                                                    FaultyMonotonicTimeSource source, ReferencePacer reference,
                                                    Observation before) {
        Throwable failure = operation.failure();
        source.failNextReadWith(failure);

        switch (operation.kind()) {
            case BEGIN -> {
                if (reference.tickInProgress()) {
                    assertRejectedWithoutReading(pacer::beginTick, TICK_IN_PROGRESS, source, failure);
                } else {
                    assertThat(catchThrowable(pacer::beginTick)).isSameAs(failure);
                }
            }
            case END -> {
                if (reference.tickInProgress()) {
                    assertThat(catchThrowable(pacer::endTick)).isSameAs(failure);
                } else {
                    assertRejectedWithoutReading(pacer::endTick, NO_TICK_IN_PROGRESS, source, failure);
                }
            }
            case REMAINING -> assertThat(catchThrowable(pacer::remainingNanos)).isSameAs(failure);
            case ADVANCE, AWAIT_DEADLINE -> fail("no time-source failure is injected into " + operation.kind());
        }

        assertThat(Observation.of(pacer)).as("after a failing %s", operation.kind()).isEqualTo(before);
    }

    private static void assertRejectedWithoutChange(ThrowingCallable operation, String rule, TickPacer pacer,
                                                    Observation before) {
        assertThatIllegalStateException().isThrownBy(operation).withMessageStartingWith(rule);
        assertThat(Observation.of(pacer)).as("after a rejection").isEqualTo(before);
    }

    private static void assertRejectedWithoutReading(ThrowingCallable operation, String rule,
                                                     FaultyMonotonicTimeSource source, Throwable failure) {
        assertThatIllegalStateException().isThrownBy(operation).withMessageStartingWith(rule);
        assertThat(catchThrowable(source::nanoTime)).as("pending time-source failure").isSameAs(failure);
    }

    private static void advanceBoth(long nanos, FaultyMonotonicTimeSource source, ReferencePacer reference) {
        source.advanceNanos(nanos);
        reference.advance(nanos);
    }

    private static List<Outcome> outcomesFrom(long origin, RelocatedRun run) {
        ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(origin);
        TickPacer pacer = new TickPacer(run.ticksPerSecond(), source);
        List<Outcome> outcomes = new ArrayList<>();

        for (Operation operation : run.operations()) {
            String result = switch (operation.kind()) {
                case BEGIN -> resultOf(() -> {
                    pacer.beginTick();
                    return "began";
                });
                case END -> resultOf(() -> pacer.endTick() ? "ended after the deadline" : "ended in time");
                case REMAINING -> resultOf(() -> "remaining " + pacer.remainingNanos());
                case ADVANCE -> {
                    source.advanceNanos(operation.nanos());
                    yield "advanced";
                }
                case AWAIT_DEADLINE -> {
                    source.advanceNanos(pacer.remainingNanos());
                    yield "awaited the deadline";
                }
            };
            outcomes.add(new Outcome(result, pacer.isTickInProgress(), pacer.remainingNanos()));
        }

        return outcomes;
    }

    private static String resultOf(Supplier<String> operation) {
        try {
            return operation.get();
        } catch (IllegalStateException rejection) {
            String message = String.valueOf(rejection.getMessage());

            return "rejected: " + RULES.stream().filter(message::startsWith).findFirst().orElse(message);
        }
    }

    private static OperationRun anyOperationRun(PropertyCheck samples, boolean withTimeSourceFailures) {
        int ticksPerSecond = anySpeed(samples);
        long period = periodOf(ticksPerSecond);

        return new OperationRun(
                ticksPerSecond,
                period,
                anyTimestamp(samples),
                samples.listOf(MOST_OPERATIONS, () -> anyOperation(samples, period, withTimeSourceFailures))
        );
    }

    private static Operation anyOperation(PropertyCheck samples, long period, boolean withTimeSourceFailures) {
        OperationKind kind = samples.oneOf(OPERATION_KINDS);
        long nanos = kind == OperationKind.ADVANCE ? anyWait(samples, period) : 0;
        Throwable failure = withTimeSourceFailures && kind.readsTheTimeSource() && samples.nextBoolean()
                ? samples.oneOf(TIME_SOURCE_FAILURES)
                : null;

        return new Operation(kind, nanos, failure);
    }

    private static long mostAdvancedBy(List<Operation> operations, long period) {
        return operations.stream()
                .mapToLong(operation -> switch (operation.kind()) {
                    case ADVANCE -> operation.nanos();
                    case AWAIT_DEADLINE -> period;
                    case BEGIN, END, REMAINING -> 0;
                })
                .sum();
    }

    private static TickTiming anyTickTiming(PropertyCheck samples, long period) {
        long execution = samples.nextBoolean()
                ? samples.longBetween(0, period)
                : samples.longBetween(period + 1, period + LONGEST_STEP_NANOS);
        long lateness = samples.nextBoolean() ? 0 : samples.longBetween(1, LONGEST_STEP_NANOS);

        return new TickTiming(execution, lateness);
    }

    private static long anyWait(PropertyCheck samples, long period) {
        return samples.nextBoolean() ? samples.longBetween(0, 2 * period) : samples.longBetween(0, LONGEST_STEP_NANOS);
    }

    private static int anySpeed(PropertyCheck samples) {
        return samples.intBetween(1, Integer.MAX_VALUE);
    }

    private static long periodOf(int ticksPerSecond) {
        return Math.max(1L, NANOS_PER_SECOND / ticksPerSecond);
    }

    private static long anyTimestamp(PropertyCheck samples) {
        return switch (samples.oneOf(TIMESTAMP_REGIONS)) {
            case NEGATIVE -> samples.longBetween(Long.MIN_VALUE, -1);
            case NON_NEGATIVE -> samples.longBetween(0, Long.MAX_VALUE);
            case JUST_BEFORE_WRAPAROUND -> Long.MAX_VALUE - samples.longBetween(0, WRAPAROUND_MARGIN_NANOS);
        };
    }

    private enum TimestampRegion {
        NEGATIVE,
        NON_NEGATIVE,
        JUST_BEFORE_WRAPAROUND
    }

    private enum OperationKind {

        BEGIN(true),
        END(true),
        REMAINING(true),
        ADVANCE(false),
        AWAIT_DEADLINE(false);

        private final boolean readsTheTimeSource;

        OperationKind(boolean readsTheTimeSource) {
            this.readsTheTimeSource = readsTheTimeSource;
        }

        boolean readsTheTimeSource() {
            return this.readsTheTimeSource;
        }

    }

    private static final class ReferencePacer {

        private final long period;
        private long now;
        private boolean tickInProgress;
        private boolean hasDeadline;
        private long deadline;

        ReferencePacer(long period) {
            this.period = period;
        }

        boolean tickInProgress() {
            return this.tickInProgress;
        }

        boolean specifiesAFailureOutcomeFor(OperationKind kind) {
            return kind != OperationKind.REMAINING || this.hasDeadline;
        }

        Optional<String> beginRejection() {
            if (this.tickInProgress) {
                return Optional.of(TICK_IN_PROGRESS);
            }

            if (this.hasDeadline && this.now < this.deadline) {
                return Optional.of(NEXT_TICK_NOT_DUE);
            }

            return Optional.empty();
        }

        void begin() {
            this.tickInProgress = true;
            this.hasDeadline = true;
            this.deadline = this.now + this.period;
        }

        Optional<String> endRejection() {
            return this.tickInProgress ? Optional.empty() : Optional.of(NO_TICK_IN_PROGRESS);
        }

        boolean end() {
            this.tickInProgress = false;
            return this.now > this.deadline;
        }

        long remainingNanos() {
            return this.hasDeadline ? Math.max(0, this.deadline - this.now) : 0;
        }

        void advance(long nanos) {
            this.now += nanos;
        }

        Observation observation() {
            return new Observation(this.tickInProgress, this.remainingNanos());
        }

    }

    private record TimedTick(int ticksPerSecond, long period, long origin, long executionNanos) {
    }

    private record ReadingSchedule(int ticksPerSecond, long period, long origin, List<Long> waitsDuringTheTick,
                                   List<Long> waitsAfterTheTick) {
    }

    private record TimelyRun(int ticksPerSecond, long period, long origin, List<Long> executions) {
    }

    private record TickTiming(long executionNanos, long latenessNanos) {
    }

    private record LateRun(int ticksPerSecond, long period, long origin, List<TickTiming> ticks) {
    }

    private record Operation(OperationKind kind, long nanos, Throwable failure) {
    }

    private record OperationRun(int ticksPerSecond, long period, long origin, List<Operation> operations) {
    }

    private record RelocatedRun(int ticksPerSecond, long origin, long crossingOrigin, List<Operation> operations) {
    }

    private record Outcome(String result, boolean tickInProgress, long remainingNanos) {
    }

    private record Observation(boolean tickInProgress, long remainingNanos) {

        static Observation of(TickPacer pacer) {
            return new Observation(pacer.isTickInProgress(), pacer.remainingNanos());
        }

    }

}
