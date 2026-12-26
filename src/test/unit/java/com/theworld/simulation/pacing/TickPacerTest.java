package com.theworld.simulation.pacing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.LongConsumer;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.catchThrowable;

class TickPacerTest {

    private static final int TICKS_PER_SECOND = 2_000_000;
    private static final long PERIOD_NANOS = 500;
    private static final String TICK_IN_PROGRESS = "Tick already in progress";
    private static final String NEXT_TICK_NOT_DUE = "Next tick is not due";
    private static final String NO_TICK_IN_PROGRESS = "No tick in progress";

    @ParameterizedTest(name = "{0} ticks per second")
    @ValueSource(ints = {0, -1, -60, Integer.MIN_VALUE})
    void rejectsTicksPerSecondThatAreNotPositive(int ticksPerSecond) {
        ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(0);

        assertThatIllegalArgumentException()
                .isThrownBy(() -> new TickPacer(ticksPerSecond, source))
                .withMessageStartingWith("Ticks per second must be positive");
    }

    @Test
    void rejectsAMissingTimeSource() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new TickPacer(TICKS_PER_SECOND, null))
                .withMessageStartingWith("Monotonic time source must not be null");
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "one tick per second,                      1,          1000000000",
            "two ticks per second,                     2,          500000000",
            "three ticks per second truncates,         3,          333333333",
            "seven ticks per second truncates,         7,          142857142",
            "ten ticks per second,                     10,         100000000",
            "twenty ticks per second,                  20,         50000000",
            "sixty ticks per second truncates,         60,         16666666",
            "999 ticks per second truncates,           999,        1001001",
            "one thousand ticks per second,            1000,       1000000",
            "two million ticks per second,             2000000,    500",
            "just under half a billion truncates,      499999999,  2",
            "half a billion ticks per second,          500000000,  2",
            "just over half a billion truncates,       500000001,  1",
            "just under one billion truncates,         999999999,  1",
            "one billion ticks per second,             1000000000, 1"
    })
    void computesThePeriodAsTheWholeNanosecondsPerTick(String scenario, int ticksPerSecond, long expectedPeriod) {
        TickPacer pacer = new TickPacer(ticksPerSecond, new ManualMonotonicTimeSource(0));

        long period = pacer.periodNanos();

        assertThat(period).isEqualTo(expectedPeriod);
    }

    @ParameterizedTest(name = "{0} ticks per second")
    @ValueSource(ints = {1_000_000_001, 1_500_000_000, Integer.MAX_VALUE - 1, Integer.MAX_VALUE})
    void usesTheOneNanosecondMinimumPeriodAboveOneBillionTicksPerSecond(int ticksPerSecond) {
        TickPacer pacer = new TickPacer(ticksPerSecond, new ManualMonotonicTimeSource(0));

        long period = pacer.periodNanos();

        assertThat(period).isEqualTo(1);
    }

    @Test
    void doesNotReadTheTimeSourceWhenConstructed() {
        FaultyMonotonicTimeSource source = new FaultyMonotonicTimeSource(0);
        RuntimeException failure = new IllegalStateException("monotonic clock unavailable");
        source.failNextReadWith(failure);

        TickPacer pacer = new TickPacer(TICKS_PER_SECOND, source);

        assertThat(pacer.periodNanos()).isEqualTo(PERIOD_NANOS);
        assertThat(catchThrowable(source::nanoTime)).isSameAs(failure);
    }

    @Test
    void keepsItsPeriodThroughTicksOverrunsAndRejections() {
        ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(0);
        TickPacer pacer = new TickPacer(TICKS_PER_SECOND, source);
        List<Long> periods = new ArrayList<>();

        periods.add(pacer.periodNanos());
        pacer.beginTick();
        periods.add(pacer.periodNanos());
        source.advanceNanos(700);
        pacer.endTick();
        periods.add(pacer.periodNanos());
        catchThrowable(pacer::endTick);
        periods.add(pacer.periodNanos());
        pacer.beginTick();
        catchThrowable(pacer::beginTick);
        periods.add(pacer.periodNanos());

        assertThat(periods).containsExactly(500L, 500L, 500L, 500L, 500L);
    }

    @ParameterizedTest(name = "starting at {0}")
    @ValueSource(longs = {Long.MIN_VALUE, -1_000_000_000, -1, 0, 1, 1_000_000_000, Long.MAX_VALUE})
    void startsWithoutATickInProgressOrARemainingWait(long origin) {
        TickPacer pacer = new TickPacer(TICKS_PER_SECOND, new ManualMonotonicTimeSource(origin));

        boolean tickInProgress = pacer.isTickInProgress();
        long remaining = pacer.remainingNanos();

        assertThat(tickInProgress).isFalse();
        assertThat(remaining).isZero();
    }

    @ParameterizedTest(name = "starting at {0}")
    @ValueSource(longs = {Long.MIN_VALUE, -1_000_000_000, -1, 0, 1, 1_000_000_000, Long.MAX_VALUE})
    void beginsTheFirstTickImmediately(long origin) {
        TickPacer pacer = new TickPacer(TICKS_PER_SECOND, new ManualMonotonicTimeSource(origin));

        pacer.beginTick();

        assertThat(pacer.isTickInProgress()).isTrue();
        assertThat(pacer.remainingNanos()).isEqualTo(PERIOD_NANOS);
    }

    @Test
    void readingTheRemainingWaitBeforeTheFirstTickEstablishesNoDeadline() {
        ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(0);
        TickPacer pacer = new TickPacer(TICKS_PER_SECOND, source);
        pacer.remainingNanos();
        pacer.remainingNanos();

        pacer.beginTick();

        assertThat(pacer.isTickInProgress()).isTrue();
        assertThat(pacer.remainingNanos()).isEqualTo(PERIOD_NANOS);
    }

    @Test
    void separatePacersOnOneTimeSourceKeepSeparateState() {
        ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(0);
        TickPacer first = new TickPacer(TICKS_PER_SECOND, source);
        TickPacer second = new TickPacer(1_000_000, source);

        first.beginTick();
        source.advanceNanos(300);
        second.beginTick();
        source.advanceNanos(400);
        boolean firstOverran = first.endTick();

        assertThat(firstOverran).isTrue();
        assertThat(first.isTickInProgress()).isFalse();
        assertThat(first.remainingNanos()).isZero();
        assertThat(second.isTickInProgress()).isTrue();
        assertThat(second.remainingNanos()).isEqualTo(600);
        assertThat(second.endTick()).isFalse();
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(value = PacerState.class, names = {
            "NEVER_STARTED", "WAITED_UNTIL_ITS_DEADLINE", "WAITED_PAST_ITS_DEADLINE", "ENDED_WITH_AN_OVERRUN"
    })
    void beginsATickWhenNoneIsInProgressAndTheNextIsDue(PacerState state) {
        TickPacer pacer = pacerIn(state, new ManualMonotonicTimeSource(0));

        pacer.beginTick();

        assertThat(pacer.isTickInProgress()).isTrue();
        assertThat(pacer.remainingNanos()).isEqualTo(PERIOD_NANOS);
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(value = PacerState.class, names = {
            "IN_PROGRESS_BEFORE_ITS_DEADLINE", "IN_PROGRESS_AT_ITS_DEADLINE", "IN_PROGRESS_PAST_ITS_DEADLINE"
    })
    void rejectsBeginningWhileATickIsInProgressAndKeepsTheState(PacerState state) {
        TickPacer pacer = pacerIn(state, new ManualMonotonicTimeSource(0));
        Observation before = Observation.of(pacer);

        assertThatIllegalStateException()
                .isThrownBy(pacer::beginTick)
                .withMessageStartingWith(TICK_IN_PROGRESS);

        assertThat(Observation.of(pacer)).isEqualTo(before);
    }

    @ParameterizedTest(name = "{0}: overrun {1}")
    @CsvSource({
            "IN_PROGRESS_BEFORE_ITS_DEADLINE, false",
            "IN_PROGRESS_AT_ITS_DEADLINE,     false",
            "IN_PROGRESS_PAST_ITS_DEADLINE,   true"
    })
    void aRejectedBeginKeepsTheDeadlineOfTheTickInProgress(PacerState state, boolean expectedOverrun) {
        TickPacer pacer = pacerIn(state, new ManualMonotonicTimeSource(0));
        Throwable rejection = catchThrowable(pacer::beginTick);

        boolean overrun = pacer.endTick();

        assertThat(rejection).isInstanceOf(IllegalStateException.class);
        assertThat(overrun).isEqualTo(expectedOverrun);
        assertThat(pacer.isTickInProgress()).isFalse();
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "right after a zero-length tick,         0,   0",
            "right after the tick ended,             120, 120",
            "while waiting for the deadline,         120, 300",
            "one nanosecond before the deadline,     120, 499",
            "right after a tick that used it all but one nanosecond, 499, 499"
    })
    void rejectsBeginningBeforeThePreviousDeadlineAndKeepsTheState(String scenario, long execution, long attempt) {
        ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(0);
        TickPacer pacer = new TickPacer(TICKS_PER_SECOND, source);
        pacer.beginTick();
        source.advanceNanos(execution);
        pacer.endTick();
        source.advanceNanos(attempt - execution);

        assertThatIllegalStateException()
                .isThrownBy(pacer::beginTick)
                .withMessageStartingWith(NEXT_TICK_NOT_DUE);

        assertThat(Observation.of(pacer)).isEqualTo(new Observation(false, PERIOD_NANOS - attempt));
    }

    @Test
    void aRejectedEarlyStartKeepsThePreviousDeadline() {
        ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(0);
        TickPacer pacer = pacerIn(PacerState.ENDED_BEFORE_ITS_DEADLINE, source);
        catchThrowable(pacer::beginTick);

        source.advanceNanos(299);
        Throwable oneNanosecondEarly = catchThrowable(pacer::beginTick);
        source.advanceNanos(1);
        Throwable atTheDeadline = catchThrowable(pacer::beginTick);

        assertThat(oneNanosecondEarly).isInstanceOf(IllegalStateException.class)
                .hasMessageStartingWith(NEXT_TICK_NOT_DUE);
        assertThat(atTheDeadline).isNull();
        assertThat(pacer.remainingNanos()).isEqualTo(PERIOD_NANOS);
    }

    @ParameterizedTest(name = "{0}: overrun {1}, then {2} ns to wait")
    @CsvSource({
            "IN_PROGRESS_BEFORE_ITS_DEADLINE, false, 300",
            "IN_PROGRESS_AT_ITS_DEADLINE,     false, 0",
            "IN_PROGRESS_PAST_ITS_DEADLINE,   true,  0"
    })
    void endsTheTickInProgress(PacerState state, boolean expectedOverrun, long expectedRemaining) {
        TickPacer pacer = pacerIn(state, new ManualMonotonicTimeSource(0));

        boolean overrun = pacer.endTick();

        assertThat(overrun).isEqualTo(expectedOverrun);
        assertThat(Observation.of(pacer)).isEqualTo(new Observation(false, expectedRemaining));
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(value = PacerState.class, names = {
            "NEVER_STARTED", "ENDED_BEFORE_ITS_DEADLINE", "WAITED_UNTIL_ITS_DEADLINE", "WAITED_PAST_ITS_DEADLINE",
            "ENDED_WITH_AN_OVERRUN"
    })
    void rejectsEndingWhenNoTickIsInProgressAndKeepsTheState(PacerState state) {
        TickPacer pacer = pacerIn(state, new ManualMonotonicTimeSource(0));
        Observation before = Observation.of(pacer);

        assertThatIllegalStateException()
                .isThrownBy(pacer::endTick)
                .withMessageStartingWith(NO_TICK_IN_PROGRESS);

        assertThat(Observation.of(pacer)).isEqualTo(before);
    }

    @Test
    void aTickCanBeginAfterARejectedEnd() {
        TickPacer pacer = pacerIn(PacerState.NEVER_STARTED, new ManualMonotonicTimeSource(0));
        catchThrowable(pacer::endTick);

        pacer.beginTick();

        assertThat(pacer.isTickInProgress()).isTrue();
        assertThat(pacer.remainingNanos()).isEqualTo(PERIOD_NANOS);
    }

    @Test
    void aRejectedEndKeepsTheDeadlineOfTheEndedTick() {
        ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(0);
        TickPacer pacer = pacerIn(PacerState.ENDED_BEFORE_ITS_DEADLINE, source);
        catchThrowable(pacer::endTick);

        Throwable early = catchThrowable(pacer::beginTick);
        source.advanceNanos(300);
        Throwable atTheDeadline = catchThrowable(pacer::beginTick);

        assertThat(early).isInstanceOf(IllegalStateException.class).hasMessageStartingWith(NEXT_TICK_NOT_DUE);
        assertThat(atTheDeadline).isNull();
    }

    @ParameterizedTest(name = "{0}: in progress {1}, {2} ns to wait")
    @CsvSource({
            "NEVER_STARTED,                   false, 0",
            "IN_PROGRESS_BEFORE_ITS_DEADLINE, true,  300",
            "IN_PROGRESS_AT_ITS_DEADLINE,     true,  0",
            "IN_PROGRESS_PAST_ITS_DEADLINE,   true,  0",
            "ENDED_BEFORE_ITS_DEADLINE,       false, 300",
            "WAITED_UNTIL_ITS_DEADLINE,       false, 0",
            "WAITED_PAST_ITS_DEADLINE,        false, 0",
            "ENDED_WITH_AN_OVERRUN,           false, 0"
    })
    void reportsTheRemainingWaitWithoutChangingTheState(PacerState state, boolean tickInProgress,
                                                        long expectedRemaining) {
        ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(0);
        TickPacer pacer = pacerIn(state, source);
        long reading = source.nanoTime();

        long first = pacer.remainingNanos();
        long second = pacer.remainingNanos();

        assertThat(first).isEqualTo(expectedRemaining);
        assertThat(second).isEqualTo(first);
        assertThat(pacer.isTickInProgress()).isEqualTo(tickInProgress);
        assertThat(source.nanoTime()).isEqualTo(reading);
    }

    @Test
    void readingTheRemainingWaitBetweenTicksNeitherMovesNorClearsTheDeadline() {
        ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(0);
        TickPacer pacer = pacerIn(PacerState.ENDED_BEFORE_ITS_DEADLINE, source);
        pacer.remainingNanos();
        pacer.remainingNanos();

        Throwable early = catchThrowable(pacer::beginTick);
        source.advanceNanos(300);
        Throwable atTheDeadline = catchThrowable(pacer::beginTick);

        assertThat(early).isInstanceOf(IllegalStateException.class).hasMessageStartingWith(NEXT_TICK_NOT_DUE);
        assertThat(atTheDeadline).isNull();
    }

    @ParameterizedTest(name = "{0} ticks per second: {1} ns")
    @CsvSource({
            "1,          1000000000",
            "60,         16666666",
            "2000000,    500",
            "1000000000, 1",
            "2147483647, 1"
    })
    void aNewlyBegunTickHasItsWholePeriodRemaining(int ticksPerSecond, long expectedRemaining) {
        TickPacer pacer = new TickPacer(ticksPerSecond, new ManualMonotonicTimeSource(0));

        pacer.beginTick();

        assertThat(pacer.remainingNanos()).isEqualTo(expectedRemaining);
    }

    @ParameterizedTest(name = "{0} ns into the tick: {1} ns left")
    @CsvSource({
            "0,   500",
            "1,   499",
            "120, 380",
            "499, 1",
            "500, 0"
    })
    void theRemainingWaitCountsDownToTheDeadlineDuringATick(long elapsed, long expectedRemaining) {
        ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(0);
        TickPacer pacer = new TickPacer(TICKS_PER_SECOND, source);
        pacer.beginTick();

        source.advanceNanos(elapsed);

        assertThat(pacer.remainingNanos()).isEqualTo(expectedRemaining);
    }

    @ParameterizedTest(name = "a {0} ns tick leaves {1} ns to wait")
    @CsvSource({
            "0,   500",
            "1,   499",
            "120, 380",
            "499, 1",
            "500, 0"
    })
    void theTickExecutionTimeIsDeductedFromTheWaitingBudget(long execution, long expectedRemaining) {
        ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(0);
        TickPacer pacer = new TickPacer(TICKS_PER_SECOND, source);
        pacer.beginTick();
        source.advanceNanos(execution);

        pacer.endTick();

        assertThat(pacer.remainingNanos()).isEqualTo(expectedRemaining);
    }

    @ParameterizedTest(name = "{0} ns after the tick began")
    @ValueSource(longs = {501, 700, 1_000_000_000, Long.MAX_VALUE})
    void theRemainingWaitIsZeroOnceTheDeadlineHasPassed(long elapsed) {
        ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(0);
        TickPacer pacer = new TickPacer(TICKS_PER_SECOND, source);
        pacer.beginTick();
        source.advanceNanos(elapsed);

        long duringTheTick = pacer.remainingNanos();
        pacer.endTick();
        long afterTheTick = pacer.remainingNanos();

        assertThat(duringTheTick).isZero();
        assertThat(afterTheTick).isZero();
    }

    @ParameterizedTest(name = "a {0} ns tick overruns: {1}")
    @CsvSource({
            "0,                   false",
            "1,                   false",
            "499,                 false",
            "500,                 false",
            "501,                 true",
            "700,                 true",
            "9223372036854775807, true"
    })
    void reportsAnOverrunOnlyWhenTheTickEndsAfterItsDeadline(long execution, boolean expectedOverrun) {
        ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(0);
        TickPacer pacer = new TickPacer(TICKS_PER_SECOND, source);
        pacer.beginTick();
        source.advanceNanos(execution);

        boolean overrun = pacer.endTick();

        assertThat(overrun).isEqualTo(expectedOverrun);
    }

    @Test
    void consecutiveTimelyTicksBeginOnePeriodApart() {
        List<Long> starts = startsOfTimelyTicks(List.of(0L, 120L, 499L, 500L));

        assertThat(starts).containsExactly(0L, 500L, 1_000L, 1_500L);
    }

    @Test
    void executionDurationsDoNotChangeWhenTimelyTicksBegin() {
        List<Long> instantTicks = startsOfTimelyTicks(List.of(0L, 0L, 0L, 0L));

        List<Long> variedTicks = startsOfTimelyTicks(List.of(500L, 1L, 499L, 250L));

        assertThat(variedTicks).isEqualTo(instantTicks);
    }

    @Test
    void followsTheOverrunExampleWithoutCarryingTimingDebt() {
        ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(0);
        TickPacer pacer = new TickPacer(TICKS_PER_SECOND, source);
        pacer.beginTick();
        source.advanceNanos(700);

        boolean firstOverran = pacer.endTick();
        long waitAfterTheOverrun = pacer.remainingNanos();
        pacer.beginTick();
        long secondStart = source.nanoTime();
        long secondBudget = pacer.remainingNanos();
        source.advanceNanos(100);
        boolean secondOverran = pacer.endTick();
        long waitAfterTheSecondTick = pacer.remainingNanos();

        assertThat(firstOverran).isTrue();
        assertThat(waitAfterTheOverrun).isZero();
        assertThat(secondStart).isEqualTo(700);
        assertThat(secondBudget).isEqualTo(500);
        assertThat(secondOverran).isFalse();
        assertThat(waitAfterTheSecondTick).isEqualTo(400);
    }

    @Test
    void theTickAfterAnOverrunIsPacedFromItsOwnStartWithoutCatchingUp() {
        ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(0);
        TickPacer pacer = new TickPacer(TICKS_PER_SECOND, source);
        pacer.beginTick();
        source.advanceNanos(700);
        pacer.endTick();
        pacer.beginTick();
        source.advanceNanos(100);
        pacer.endTick();

        source.advanceNanos(200);
        Throwable atTheOriginalSchedule = catchThrowable(pacer::beginTick);
        source.advanceNanos(199);
        Throwable oneNanosecondEarly = catchThrowable(pacer::beginTick);
        source.advanceNanos(1);
        Throwable atTheRebasedDeadline = catchThrowable(pacer::beginTick);

        assertThat(atTheOriginalSchedule).isInstanceOf(IllegalStateException.class)
                .hasMessageStartingWith(NEXT_TICK_NOT_DUE);
        assertThat(oneNanosecondEarly).isInstanceOf(IllegalStateException.class)
                .hasMessageStartingWith(NEXT_TICK_NOT_DUE);
        assertThat(atTheRebasedDeadline).isNull();
    }

    @Test
    void consecutiveOverrunsEachRestartTheScheduleFromTheirOwnStart() {
        ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(0);
        TickPacer pacer = new TickPacer(TICKS_PER_SECOND, source);
        List<Long> starts = new ArrayList<>();
        List<Long> budgets = new ArrayList<>();
        List<Boolean> overruns = new ArrayList<>();

        for (long execution : List.of(700L, 650L, 500L)) {
            pacer.beginTick();
            starts.add(source.nanoTime());
            budgets.add(pacer.remainingNanos());
            source.advanceNanos(execution);
            overruns.add(pacer.endTick());
        }

        assertThat(starts).containsExactly(0L, 700L, 1_350L);
        assertThat(budgets).containsExactly(500L, 500L, 500L);
        assertThat(overruns).containsExactly(true, true, false);
    }

    @Test
    void aTickAfterAnOverrunCanUseItsWholeBudget() {
        ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(0);
        TickPacer pacer = pacerIn(PacerState.ENDED_WITH_AN_OVERRUN, source);
        pacer.beginTick();
        source.advanceNanos(500);

        boolean overrun = pacer.endTick();

        assertThat(overrun).isFalse();
        assertThat(pacer.remainingNanos()).isZero();
    }

    @Test
    void aDelayedStartSetsTheNextDeadlineFromTheActualStart() {
        ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(0);
        TickPacer pacer = new TickPacer(TICKS_PER_SECOND, source);
        pacer.beginTick();
        source.advanceNanos(100);
        pacer.endTick();
        source.advanceNanos(800);

        pacer.beginTick();

        assertThat(pacer.remainingNanos()).isEqualTo(PERIOD_NANOS);
    }

    @Test
    void theTickAfterADelayedStartIsPacedFromTheDelayedStart() {
        ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(0);
        TickPacer pacer = new TickPacer(TICKS_PER_SECOND, source);
        pacer.beginTick();
        source.advanceNanos(100);
        pacer.endTick();
        source.advanceNanos(800);
        pacer.beginTick();
        source.advanceNanos(100);
        pacer.endTick();

        Throwable atTheOriginalSchedule = catchThrowable(pacer::beginTick);
        source.advanceNanos(400);
        Throwable atTheRebasedDeadline = catchThrowable(pacer::beginTick);

        assertThat(atTheOriginalSchedule).isInstanceOf(IllegalStateException.class)
                .hasMessageStartingWith(NEXT_TICK_NOT_DUE);
        assertThat(atTheRebasedDeadline).isNull();
    }

    @Test
    void aDelayedStartIsNotReportedAsAnOverrun() {
        ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(0);
        TickPacer pacer = new TickPacer(TICKS_PER_SECOND, source);
        pacer.beginTick();
        source.advanceNanos(100);
        boolean timelyTickOverran = pacer.endTick();
        source.advanceNanos(800);
        pacer.beginTick();
        source.advanceNanos(450);

        boolean delayedTickOverran = pacer.endTick();

        assertThat(timelyTickOverran).isFalse();
        assertThat(delayedTickOverran).isFalse();
        assertThat(pacer.remainingNanos()).isEqualTo(50);
    }

    static Stream<Arguments> timestampBoundaries() {
        return Stream.of(
                Arguments.of("from Long.MIN_VALUE, ending before the deadline", Long.MIN_VALUE, 120L, false, 380L),
                Arguments.of("from a negative timestamp, ending at a deadline of zero", -500L, 500L, false, 0L),
                Arguments.of("across zero, ending one nanosecond late", -300L, 501L, true, 0L),
                Arguments.of("from a large positive timestamp, ending before the deadline", 1L << 62, 499L, false, 1L),
                Arguments.of("deadline at Long.MAX_VALUE, ending exactly at it", Long.MAX_VALUE - 500, 500L, false, 0L),
                Arguments.of("deadline at Long.MAX_VALUE, ending one nanosecond late as the reading wraps",
                        Long.MAX_VALUE - 500, 501L, true, 0L),
                Arguments.of("wrapped deadline, ending before the reading wraps", Long.MAX_VALUE - 100, 50L, false, 450L),
                Arguments.of("wrapped deadline, ending after the reading wraps", Long.MAX_VALUE - 100, 300L, false, 200L),
                Arguments.of("wrapped deadline, ending exactly at it", Long.MAX_VALUE - 100, 500L, false, 0L),
                Arguments.of("wrapped deadline, ending one nanosecond late", Long.MAX_VALUE - 100, 501L, true, 0L),
                Arguments.of("wrapped deadline, ending the longest representable interval later",
                        Long.MAX_VALUE - 100, Long.MAX_VALUE, true, 0L),
                Arguments.of("from Long.MAX_VALUE, ending before the deadline", Long.MAX_VALUE, 1L, false, 499L),
                Arguments.of("from Long.MAX_VALUE, ending one nanosecond late", Long.MAX_VALUE, 501L, true, 0L)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("timestampBoundaries")
    void measuresTicksAcrossTimestampBoundaries(String scenario, long origin, long execution, boolean expectedOverrun,
                                                long expectedRemaining) {
        ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(origin);
        TickPacer pacer = new TickPacer(TICKS_PER_SECOND, source);
        pacer.beginTick();
        source.advanceNanos(execution);

        long remainingBeforeTheEnd = pacer.remainingNanos();
        boolean overrun = pacer.endTick();
        long remainingAfterTheEnd = pacer.remainingNanos();

        assertThat(remainingBeforeTheEnd).isEqualTo(expectedRemaining);
        assertThat(overrun).isEqualTo(expectedOverrun);
        assertThat(remainingAfterTheEnd).isEqualTo(expectedRemaining);
    }

    static Stream<Arguments> earlyStartsAcrossTimestampBoundaries() {
        return Stream.of(
                Arguments.of("wrapped deadline, before the reading wraps", Long.MAX_VALUE - 100, 50L),
                Arguments.of("wrapped deadline, after the reading wraps", Long.MAX_VALUE - 100, 300L),
                Arguments.of("wrapped deadline, one nanosecond before it", Long.MAX_VALUE - 100, 499L),
                Arguments.of("deadline at Long.MAX_VALUE, one nanosecond before it", Long.MAX_VALUE - 500, 499L),
                Arguments.of("from Long.MAX_VALUE, one nanosecond before the deadline", Long.MAX_VALUE, 499L),
                Arguments.of("from Long.MIN_VALUE, one nanosecond before the deadline", Long.MIN_VALUE, 499L)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("earlyStartsAcrossTimestampBoundaries")
    void rejectsBeginningBeforeTheDeadlineAcrossTimestampBoundaries(String scenario, long origin, long elapsed) {
        ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(origin);
        TickPacer pacer = new TickPacer(TICKS_PER_SECOND, source);
        pacer.beginTick();
        source.advanceNanos(elapsed);
        pacer.endTick();

        assertThatIllegalStateException()
                .isThrownBy(pacer::beginTick)
                .withMessageStartingWith(NEXT_TICK_NOT_DUE);

        assertThat(Observation.of(pacer)).isEqualTo(new Observation(false, PERIOD_NANOS - elapsed));
    }

    static Stream<Arguments> nextTicksAcrossTimestampBoundaries() {
        return Stream.of(
                Arguments.of("next tick begins at a wrapped deadline", Long.MAX_VALUE - 100, 120L, 380L, 500L, false),
                Arguments.of("next tick begins late after the reading wrapped", Long.MAX_VALUE - 100, 120L, 1_000L,
                        501L, true),
                Arguments.of("next tick begins at once after an overrun across the boundary", Long.MAX_VALUE - 100,
                        700L, 0L, 499L, false),
                Arguments.of("next deadline wraps, ending before the reading wraps", Long.MAX_VALUE - 700, 120L, 380L,
                        100L, false),
                Arguments.of("next deadline wraps, ending one nanosecond late", Long.MAX_VALUE - 700, 120L, 380L,
                        501L, true),
                Arguments.of("next tick begins at the deadline of a tick that began at Long.MAX_VALUE",
                        Long.MAX_VALUE, 500L, 0L, 500L, false)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("nextTicksAcrossTimestampBoundaries")
    void pacesTheNextTickAcrossTimestampBoundaries(String scenario, long origin, long firstExecution, long wait,
                                                   long secondExecution, boolean expectedOverrun) {
        ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(origin);
        TickPacer pacer = new TickPacer(TICKS_PER_SECOND, source);
        pacer.beginTick();
        source.advanceNanos(firstExecution);
        pacer.endTick();
        source.advanceNanos(wait);

        pacer.beginTick();
        long budget = pacer.remainingNanos();
        source.advanceNanos(secondExecution);
        boolean overrun = pacer.endTick();

        assertThat(budget).isEqualTo(PERIOD_NANOS);
        assertThat(overrun).isEqualTo(expectedOverrun);
    }

    static Stream<Arguments> timeSourceFailures() {
        return Stream.of(
                Arguments.of("runtime exception", new IllegalStateException("monotonic clock unavailable")),
                Arguments.of("error", new AssertionError("monotonic clock error"))
        );
    }

    static Stream<Arguments> beginsThatReadTheTimeSource() {
        return withEachTimeSourceFailure(
                Stream.of(
                        PacerState.NEVER_STARTED,
                        PacerState.ENDED_BEFORE_ITS_DEADLINE,
                        PacerState.WAITED_UNTIL_ITS_DEADLINE,
                        PacerState.WAITED_PAST_ITS_DEADLINE,
                        PacerState.ENDED_WITH_AN_OVERRUN
                ).map(Arguments::of)
        );
    }

    static Stream<Arguments> endsThatReadTheTimeSource() {
        return withEachTimeSourceFailure(Stream.of(
                Arguments.of(PacerState.IN_PROGRESS_BEFORE_ITS_DEADLINE, false),
                Arguments.of(PacerState.IN_PROGRESS_AT_ITS_DEADLINE, false),
                Arguments.of(PacerState.IN_PROGRESS_PAST_ITS_DEADLINE, true)
        ));
    }

    static Stream<Arguments> remainingWaitsThatReadTheTimeSource() {
        return withEachTimeSourceFailure(
                Arrays.stream(PacerState.values())
                        .filter(state -> state != PacerState.NEVER_STARTED)
                        .map(Arguments::of)
        );
    }

    @ParameterizedTest(name = "{0} with a {1}")
    @MethodSource("beginsThatReadTheTimeSource")
    void aTimeSourceFailureWhileBeginningPropagatesAndChangesNothing(PacerState state, String kind,
                                                                     Throwable failure) {
        FaultyMonotonicTimeSource source = new FaultyMonotonicTimeSource(0);
        TickPacer pacer = faultyPacerIn(state, source);
        Observation before = Observation.of(pacer);
        source.failNextReadWith(failure);

        Throwable thrown = catchThrowable(pacer::beginTick);

        assertThat(thrown).isSameAs(failure);
        assertThat(Observation.of(pacer)).isEqualTo(before);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("timeSourceFailures")
    void theFirstTickBeginsNormallyOnceTheTimeSourceRecovers(String kind, Throwable failure) {
        FaultyMonotonicTimeSource source = new FaultyMonotonicTimeSource(0);
        TickPacer pacer = new TickPacer(TICKS_PER_SECOND, source);
        source.failNextReadWith(failure);
        catchThrowable(pacer::beginTick);

        pacer.beginTick();

        assertThat(pacer.isTickInProgress()).isTrue();
        assertThat(pacer.remainingNanos()).isEqualTo(PERIOD_NANOS);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("timeSourceFailures")
    void aTimeSourceFailureWhileBeginningEarlyKeepsThePreviousDeadline(String kind, Throwable failure) {
        FaultyMonotonicTimeSource source = new FaultyMonotonicTimeSource(0);
        TickPacer pacer = faultyPacerIn(PacerState.ENDED_BEFORE_ITS_DEADLINE, source);
        source.failNextReadWith(failure);
        catchThrowable(pacer::beginTick);

        Throwable early = catchThrowable(pacer::beginTick);
        source.advanceNanos(300);
        Throwable atTheDeadline = catchThrowable(pacer::beginTick);

        assertThat(early).isInstanceOf(IllegalStateException.class).hasMessageStartingWith(NEXT_TICK_NOT_DUE);
        assertThat(atTheDeadline).isNull();
        assertThat(pacer.remainingNanos()).isEqualTo(PERIOD_NANOS);
    }

    @ParameterizedTest(name = "{0} with a {2}")
    @MethodSource("endsThatReadTheTimeSource")
    void aTimeSourceFailureWhileEndingKeepsTheTickInProgressWithItsDeadline(PacerState state,
                                                                           boolean expectedOverrun, String kind,
                                                                           Throwable failure) {
        FaultyMonotonicTimeSource source = new FaultyMonotonicTimeSource(0);
        TickPacer pacer = faultyPacerIn(state, source);
        Observation before = Observation.of(pacer);
        source.failNextReadWith(failure);

        Throwable thrown = catchThrowable(pacer::endTick);

        assertThat(thrown).isSameAs(failure);
        assertThat(Observation.of(pacer)).isEqualTo(before);
        assertThat(pacer.endTick()).isEqualTo(expectedOverrun);
    }

    @ParameterizedTest(name = "{0} with a {1}")
    @MethodSource("remainingWaitsThatReadTheTimeSource")
    void aTimeSourceFailureWhileReadingTheRemainingWaitPropagatesAndChangesNothing(PacerState state, String kind,
                                                                                    Throwable failure) {
        FaultyMonotonicTimeSource source = new FaultyMonotonicTimeSource(0);
        TickPacer pacer = faultyPacerIn(state, source);
        Observation before = Observation.of(pacer);
        source.failNextReadWith(failure);

        Throwable thrown = catchThrowable(pacer::remainingNanos);

        assertThat(thrown).isSameAs(failure);
        assertThat(Observation.of(pacer)).isEqualTo(before);
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(value = PacerState.class, names = {
            "IN_PROGRESS_BEFORE_ITS_DEADLINE", "IN_PROGRESS_AT_ITS_DEADLINE", "IN_PROGRESS_PAST_ITS_DEADLINE"
    })
    void rejectsBeginningWhileATickIsInProgressWithoutReadingTheTimeSource(PacerState state) {
        FaultyMonotonicTimeSource source = new FaultyMonotonicTimeSource(0);
        TickPacer pacer = faultyPacerIn(state, source);
        RuntimeException failure = new IllegalStateException("monotonic clock unavailable");
        source.failNextReadWith(failure);

        Throwable rejection = catchThrowable(pacer::beginTick);

        assertThat(rejection).isInstanceOf(IllegalStateException.class).hasMessageStartingWith(TICK_IN_PROGRESS);
        assertThat(catchThrowable(source::nanoTime)).isSameAs(failure);
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(value = PacerState.class, names = {
            "NEVER_STARTED", "ENDED_BEFORE_ITS_DEADLINE", "WAITED_UNTIL_ITS_DEADLINE", "WAITED_PAST_ITS_DEADLINE",
            "ENDED_WITH_AN_OVERRUN"
    })
    void rejectsEndingWithoutATickInProgressWithoutReadingTheTimeSource(PacerState state) {
        FaultyMonotonicTimeSource source = new FaultyMonotonicTimeSource(0);
        TickPacer pacer = faultyPacerIn(state, source);
        RuntimeException failure = new IllegalStateException("monotonic clock unavailable");
        source.failNextReadWith(failure);

        Throwable rejection = catchThrowable(pacer::endTick);

        assertThat(rejection).isInstanceOf(IllegalStateException.class).hasMessageStartingWith(NO_TICK_IN_PROGRESS);
        assertThat(catchThrowable(source::nanoTime)).isSameAs(failure);
    }

    private static Stream<Arguments> withEachTimeSourceFailure(Stream<Arguments> cases) {
        return cases.flatMap(testCase -> timeSourceFailures().map(failure -> Arguments.of(
                Stream.concat(Arrays.stream(testCase.get()), Arrays.stream(failure.get())).toArray()
        )));
    }

    private static List<Long> startsOfTimelyTicks(List<Long> executions) {
        ManualMonotonicTimeSource source = new ManualMonotonicTimeSource(0);
        TickPacer pacer = new TickPacer(TICKS_PER_SECOND, source);
        List<Long> starts = new ArrayList<>();

        for (long execution : executions) {
            source.advanceNanos(pacer.remainingNanos());
            pacer.beginTick();
            starts.add(source.nanoTime());
            source.advanceNanos(execution);
            assertThat(pacer.endTick()).as("overrun of a %d ns tick", execution).isFalse();
        }

        return starts;
    }

    private static TickPacer pacerIn(PacerState state, ManualMonotonicTimeSource source) {
        TickPacer pacer = new TickPacer(TICKS_PER_SECOND, source);
        state.arrange(pacer, source::advanceNanos);
        return pacer;
    }

    private static TickPacer faultyPacerIn(PacerState state, FaultyMonotonicTimeSource source) {
        TickPacer pacer = new TickPacer(TICKS_PER_SECOND, source);
        state.arrange(pacer, source::advanceNanos);
        return pacer;
    }

    enum PacerState {

        NEVER_STARTED((pacer, advance) -> {
        }),
        IN_PROGRESS_BEFORE_ITS_DEADLINE((pacer, advance) -> {
            pacer.beginTick();
            advance.accept(200);
        }),
        IN_PROGRESS_AT_ITS_DEADLINE((pacer, advance) -> {
            pacer.beginTick();
            advance.accept(500);
        }),
        IN_PROGRESS_PAST_ITS_DEADLINE((pacer, advance) -> {
            pacer.beginTick();
            advance.accept(700);
        }),
        ENDED_BEFORE_ITS_DEADLINE((pacer, advance) -> {
            pacer.beginTick();
            advance.accept(200);
            assertThat(pacer.endTick()).as("overrun while arranging").isFalse();
        }),
        WAITED_UNTIL_ITS_DEADLINE((pacer, advance) -> {
            pacer.beginTick();
            advance.accept(200);
            assertThat(pacer.endTick()).as("overrun while arranging").isFalse();
            advance.accept(300);
        }),
        WAITED_PAST_ITS_DEADLINE((pacer, advance) -> {
            pacer.beginTick();
            advance.accept(200);
            assertThat(pacer.endTick()).as("overrun while arranging").isFalse();
            advance.accept(500);
        }),
        ENDED_WITH_AN_OVERRUN((pacer, advance) -> {
            pacer.beginTick();
            advance.accept(700);
            assertThat(pacer.endTick()).as("overrun while arranging").isTrue();
        });

        private final BiConsumer<TickPacer, LongConsumer> arrangement;

        PacerState(BiConsumer<TickPacer, LongConsumer> arrangement) {
            this.arrangement = arrangement;
        }

        void arrange(TickPacer pacer, LongConsumer advance) {
            this.arrangement.accept(pacer, advance);
        }

    }

    private record Observation(boolean tickInProgress, long remainingNanos) {

        static Observation of(TickPacer pacer) {
            return new Observation(pacer.isTickInProgress(), pacer.remainingNanos());
        }

    }

}
