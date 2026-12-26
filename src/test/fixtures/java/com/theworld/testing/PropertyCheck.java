package com.theworld.testing;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public final class PropertyCheck {

    public static final String SEED_PROPERTY = "theworld.property.seed";
    public static final int SAMPLES = 1_000;

    private static final long DEFAULT_SEED = 20_261_225L;

    private final SplittableRandom random;

    private PropertyCheck(long seed) {
        this.random = new SplittableRandom(seed);
    }

    public static <T> void forAll(Function<PropertyCheck, T> generator, Consumer<T> property) {
        long seed = Long.getLong(SEED_PROPERTY, DEFAULT_SEED);
        PropertyCheck samples = new PropertyCheck(seed);

        for (int index = 0; index < SAMPLES; index++) {
            T sample = generator.apply(samples);

            try {
                property.accept(sample);
            } catch (AssertionError | RuntimeException failure) {
                throw new AssertionError(
                        "Property failed on sample " + (index + 1) + " of " + SAMPLES + ": " + sample
                                + " (reproduce with -D" + SEED_PROPERTY + "=" + seed + ")",
                        failure
                );
            }
        }
    }

    public long longBetween(long min, long max) {
        if (max < min) {
            throw new IllegalArgumentException("max must not be less than min but was " + max + " < " + min);
        }

        long span = max - min;

        if (span < 0) {
            throw new IllegalArgumentException("ranges wider than Long.MAX_VALUE are not supported: " + min + " to " + max);
        }

        int choice = random.nextInt(8);

        if (choice == 0) {
            return min;
        }

        if (choice == 1) {
            return max;
        }

        int bitLength = Long.SIZE - Long.numberOfLeadingZeros(span);
        long offset = random.nextLong(Math.max(1L, span >>> random.nextInt(bitLength + 1)));

        return random.nextBoolean() ? min + offset : max - offset;
    }

    public int intBetween(int min, int max) {
        return Math.toIntExact(longBetween(min, max));
    }

    public boolean nextBoolean() {
        return random.nextBoolean();
    }

    public <E> E oneOf(List<E> values) {
        return values.get(random.nextInt(values.size()));
    }

    public <E> List<E> listOf(int maxSize, Supplier<E> element) {
        int size = intBetween(0, maxSize);
        List<E> elements = new ArrayList<>(size);

        for (int index = 0; index < size; index++) {
            elements.add(element.get());
        }

        return List.copyOf(elements);
    }

}
