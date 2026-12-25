package com.theworld.testing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.theworld.testing.PropertyCheck.forAll;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PropertyCheckTest {

    @ParameterizedTest
    @CsvSource({
            "0, 9223372036854775807",
            "-9223372036854775808, -1",
            "1, 1440",
            "7, 7"
    })
    void generatedLongsStayWithinBoundsAndReachBothEnds(long min, long max) {
        Set<Long> seen = new HashSet<>();

        forAll(samples -> samples.longBetween(min, max), value -> {
            assertThat(value).isBetween(min, max);
            seen.add(value);
        });

        assertThat(seen).contains(min, max);
    }

    @ParameterizedTest
    @CsvSource({
            "1, 1440",
            "0, 9223372036854775807",
            "-9223372036854775808, -1"
    })
    void manySamplesLieStrictlyInsideTheRange(long min, long max) {
        List<Long> values = new ArrayList<>();

        forAll(samples -> samples.longBetween(min, max), values::add);

        assertThat(values)
                .filteredOn(value -> value > min && value < max)
                .hasSizeGreaterThan(PropertyCheck.SAMPLES * 2 / 5);
    }

    @Test
    void generatedListsRangeFromEmptyToTheMaximumSize() {
        Set<Integer> sizes = new HashSet<>();

        forAll(samples -> samples.listOf(3, () -> "element"), list -> sizes.add(list.size()));

        assertThat(sizes).containsExactlyInAnyOrder(0, 1, 2, 3);
    }

    @Test
    void theSameSeedGeneratesTheSameSamples() {
        List<Long> firstRun = new ArrayList<>();
        List<Long> secondRun = new ArrayList<>();

        forAll(samples -> samples.longBetween(0, Long.MAX_VALUE), firstRun::add);
        forAll(samples -> samples.longBetween(0, Long.MAX_VALUE), secondRun::add);

        assertThat(firstRun).hasSize(PropertyCheck.SAMPLES).isEqualTo(secondRun);
    }

    @Test
    void failureNamesTheSampleAndTheSeed() {
        assertThatThrownBy(() -> forAll(samples -> samples.longBetween(0, 10), value -> assertThat(value).isLessThan(10)))
                .isInstanceOf(AssertionError.class)
                .hasMessageStartingWith("Property failed on sample ")
                .hasMessageContaining(": 10 (reproduce with -D" + PropertyCheck.SEED_PROPERTY + "=")
                .hasCauseInstanceOf(AssertionError.class);
    }

    @Test
    void rejectsAnEmptyRange() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> forAll(samples -> samples.longBetween(5, 4), value -> {
                }))
                .withMessageStartingWith("max must not be less than min");
    }

    @Test
    void rejectsARangeWiderThanTheLargestLong() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> forAll(samples -> samples.longBetween(Long.MIN_VALUE, Long.MAX_VALUE), value -> {
                }))
                .withMessageStartingWith("ranges wider than Long.MAX_VALUE are not supported");
    }

}
