package com.theworld.architecture;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.AccessTarget;
import com.tngtech.archunit.core.domain.JavaAccess;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaConstructor;

import java.time.Duration;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Random;
import java.util.SplittableRandom;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;
import java.util.random.RandomGenerator;
import java.util.random.RandomGeneratorFactory;

final class NondeterministicAccess {

    static final DescribedPredicate<JavaAccess<?>> WALL_CLOCK = anyOf("read the wall clock", List.of(
            method(System.class, "currentTimeMillis"),
            javaTimeMember("now", name -> name.equals("now")),
            javaTimeMember("system*", name -> name.startsWith("system")),
            constructor(Date.class),
            constructor(GregorianCalendar.class),
            anyOverload(Calendar.class, "getInstance")
    ));

    static final DescribedPredicate<JavaAccess<?>> MONOTONIC_CLOCK = anyOf("read the monotonic clock", List.of(
            method(System.class, "nanoTime")
    ));

    static final DescribedPredicate<JavaAccess<?>> UNSEEDED_RANDOMNESS = anyOf("use unseeded randomness", List.of(
            method(Math.class, "random"),
            method(StrictMath.class, "random"),
            method(ThreadLocalRandom.class, "current"),
            method(RandomGenerator.class, "getDefault"),
            method(RandomGenerator.class, "of", String.class),
            method(RandomGeneratorFactory.class, "create"),
            constructor(Random.class),
            constructor(SplittableRandom.class),
            method(Collections.class, "shuffle", List.class),
            method(UUID.class, "randomUUID")
    ));

    static final DescribedPredicate<JavaAccess<?>> SLEEP = anyOf("sleep", List.of(
            method(Thread.class, "sleep", long.class),
            method(Thread.class, "sleep", long.class, int.class),
            method(Thread.class, "sleep", Duration.class),
            method(TimeUnit.class, "sleep", long.class)
    ));

    private NondeterministicAccess() {
    }

    private static DescribedPredicate<JavaAccess<?>> method(Class<?> owner, String name, Class<?>... parameterTypes) {
        List<String> expected = Arrays.stream(parameterTypes).map(Class::getName).toList();

        return DescribedPredicate.describe(
                owner.getSimpleName() + "." + name + "(" + String.join(", ", expected) + ")",
                access -> access.getTargetOwner().isEquivalentTo(owner)
                        && access.getName().equals(name)
                        && parameterTypesOf(access).equals(expected)
        );
    }

    private static DescribedPredicate<JavaAccess<?>> constructor(Class<?> owner) {
        return method(owner, JavaConstructor.CONSTRUCTOR_NAME);
    }

    private static DescribedPredicate<JavaAccess<?>> anyOverload(Class<?> owner, String name) {
        return DescribedPredicate.describe(
                owner.getSimpleName() + "." + name + "(..)",
                access -> access.getTargetOwner().isEquivalentTo(owner) && access.getName().equals(name)
        );
    }

    private static DescribedPredicate<JavaAccess<?>> javaTimeMember(String description, Predicate<String> name) {
        return DescribedPredicate.describe(
                "java.time.*." + description + "(..)",
                access -> access.getTargetOwner().getPackageName().equals("java.time") && name.test(access.getName())
        );
    }

    private static List<String> parameterTypesOf(JavaAccess<?> access) {
        return access.getTarget() instanceof AccessTarget.CodeUnitAccessTarget codeUnit
                ? codeUnit.getRawParameterTypes().stream().map(JavaClass::getName).toList()
                : List.of();
    }

    private static DescribedPredicate<JavaAccess<?>> anyOf(String description, List<DescribedPredicate<JavaAccess<?>>> apis) {
        return DescribedPredicate.describe(
                description + " through any of " + apis.stream().map(DescribedPredicate::getDescription).toList(),
                access -> apis.stream().anyMatch(api -> api.test(access))
        );
    }

}
