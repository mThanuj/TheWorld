package com.theworld.simulation.engine;

import com.theworld.testing.PropertyCheck;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static com.theworld.testing.PropertyCheck.forAll;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

class SystemSchedulePropertyTest {

    private static final String LETTERS = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS = "0123456789";
    private static final String LETTERS_AND_DIGITS = LETTERS + DIGITS;
    private static final List<String> WHITESPACE = List.of(" ", "\t", "\n", "\r", "\f");
    private static final List<String> PUNCTUATION = List.of(
            ".", ",", ":", ";", "/", "\\", "!", "?", "@", "#", "$", "%", "&", "*", "+", "=", "~", "'", "\"",
            "(", ")", "[", "]", "{", "}", "<", ">", "|", "^", "`"
    );
    private static final List<String> NON_ASCII_LETTERS = List.of("\u00e9", "\u00fc", "\u00df", "\u00f8", "\u0131");
    private static final List<Corruption> CORRUPTIONS = List.of(Corruption.values());

    private static final String BLANK_IDENTIFIER = "System identifier must not be blank";
    private static final String INVALID_IDENTIFIER = "Invalid system identifier";
    private static final String DUPLICATE_IDENTIFIER = "Duplicate system identifier";
    private static final String FROZEN = "System schedule is frozen";

    @Test
    void uniqueValidIdentifiersAreScheduledInRegistrationOrder() {
        forAll(samples -> uniqueIdentifiers(samples, 0, 20), identifiers -> {
            List<SimulationSystem> systems = systemsFor(identifiers);
            SystemSchedule schedule = new SystemSchedule();

            systems.forEach(schedule::register);

            assertThat(schedule.systems()).containsExactlyElementsOf(systems);
            assertThat(schedule.systems()).extracting(SimulationSystem::id).containsExactlyElementsOf(identifiers);
        });
    }

    @Test
    void aDuplicateIdentifierNeverChangesTheSchedule() {
        forAll(samples -> {
            List<String> identifiers = uniqueIdentifiers(samples, 1, 20);
            return new DuplicateAttempt(identifiers, samples.intBetween(0, identifiers.size() - 1),
                    samples.nextBoolean());
        }, attempt -> {
            List<SimulationSystem> systems = systemsFor(attempt.identifiers());
            SystemSchedule schedule = scheduleWith(systems);
            SimulationSystem duplicate = attempt.sameInstance()
                    ? systems.get(attempt.duplicateIndex())
                    : new RecordingSimulationSystem(attempt.identifiers().get(attempt.duplicateIndex()));

            assertThatIllegalArgumentException()
                    .isThrownBy(() -> schedule.register(duplicate))
                    .withMessageStartingWith(DUPLICATE_IDENTIFIER);

            assertThat(schedule.systems()).containsExactlyElementsOf(systems);
            assertThat(schedule.isFrozen()).isFalse();
        });
    }

    @Test
    void aFrozenScheduleCannotBeExtended() {
        forAll(samples -> {
            List<String> registered = uniqueIdentifiers(samples, 0, 20);
            return new FrozenRun(registered, samples.listOf(10, () -> candidateIdentifier(samples, registered)));
        }, run -> {
            List<SimulationSystem> systems = systemsFor(run.registered());
            SystemSchedule schedule = scheduleWith(systems);
            schedule.freeze();

            for (String candidate : run.candidates()) {
                assertThatIllegalStateException()
                        .isThrownBy(() -> schedule.register(new RecordingSimulationSystem(candidate)))
                        .withMessageStartingWith(FROZEN);
            }
            for (SimulationSystem system : systems) {
                assertThatIllegalStateException()
                        .isThrownBy(() -> schedule.register(system))
                        .withMessageStartingWith(FROZEN);
            }
            assertThatIllegalStateException()
                    .isThrownBy(() -> schedule.register(new RecordingSimulationSystem(null)))
                    .withMessageStartingWith(FROZEN);
            assertThatIllegalStateException()
                    .isThrownBy(() -> schedule.register(null))
                    .withMessageStartingWith(FROZEN);
            assertThatCode(schedule::freeze).doesNotThrowAnyException();

            assertThat(schedule.systems()).containsExactlyElementsOf(systems);
            assertThat(schedule.isFrozen()).isTrue();
        });
    }

    @Test
    void earlierSnapshotsStayUnchangedAsTheScheduleGrows() {
        forAll(samples -> uniqueIdentifiers(samples, 0, 20), identifiers -> {
            List<SimulationSystem> systems = systemsFor(identifiers);
            SystemSchedule schedule = new SystemSchedule();
            List<List<SimulationSystem>> snapshots = new ArrayList<>();

            for (SimulationSystem system : systems) {
                snapshots.add(schedule.systems());
                schedule.register(system);
            }
            snapshots.add(schedule.systems());

            for (int registeredCount = 0; registeredCount < snapshots.size(); registeredCount++) {
                assertThat(snapshots.get(registeredCount))
                        .containsExactlyElementsOf(systems.subList(0, registeredCount));
            }
        });
    }

    @Test
    void generatedValidIdentifiersAreAccepted() {
        forAll(SystemSchedulePropertyTest::validIdentifier, identifier -> {
            SimulationSystem system = new RecordingSimulationSystem(identifier);
            SystemSchedule schedule = new SystemSchedule();

            schedule.register(system);

            assertThat(schedule.systems()).singleElement().isSameAs(system);
        });
    }

    @Test
    void generatedInvalidIdentifiersAreRejectedWithoutChangingMembership() {
        forAll(samples -> new InvalidRegistration(uniqueIdentifiers(samples, 0, 10), invalidIdentifier(samples)),
                registration -> {
                    List<SimulationSystem> systems = systemsFor(registration.registered());
                    SystemSchedule schedule = scheduleWith(systems);
                    InvalidIdentifier candidate = registration.candidate();

                    assertThatIllegalArgumentException()
                            .isThrownBy(() -> schedule.register(new RecordingSimulationSystem(candidate.identifier())))
                            .withMessageStartingWith(candidate.expectedRule());

                    assertThat(schedule.systems()).containsExactlyElementsOf(systems);
                    assertThat(schedule.isFrozen()).isFalse();
                });
    }

    private static String validIdentifier(PropertyCheck samples) {
        StringBuilder identifier = new StringBuilder();
        identifier.append(characterFrom(samples, LETTERS));
        appendCharacters(samples, identifier, samples.intBetween(0, 8));
        int extraSegments = samples.intBetween(0, 3);

        for (int segment = 0; segment < extraSegments; segment++) {
            identifier.append('-');
            appendCharacters(samples, identifier, samples.intBetween(1, 8));
        }

        return identifier.toString();
    }

    private static List<String> uniqueIdentifiers(PropertyCheck samples, int minSize, int maxSize) {
        int size = samples.intBetween(minSize, maxSize);
        List<String> identifiers = new ArrayList<>(size);

        for (int index = 0; index < size; index++) {
            identifiers.add(validIdentifier(samples) + "-" + index);
        }

        return List.copyOf(identifiers);
    }

    private static String candidateIdentifier(PropertyCheck samples, List<String> registered) {
        int kind = samples.intBetween(0, 2);

        if (kind == 0 && !registered.isEmpty()) {
            return samples.oneOf(registered);
        }

        if (kind == 1) {
            return invalidIdentifier(samples).identifier();
        }

        return validIdentifier(samples);
    }

    private static InvalidIdentifier invalidIdentifier(PropertyCheck samples) {
        Corruption corruption = samples.oneOf(CORRUPTIONS);
        String valid = validIdentifier(samples);
        String identifier = switch (corruption) {
            case BLANK -> String.join("", samples.listOf(5, () -> samples.oneOf(WHITESPACE)));
            case WHITESPACE_INSIDE_OR_AROUND -> insertAnywhere(samples, valid, samples.oneOf(WHITESPACE));
            case UPPERCASE_LETTER -> uppercaseOneLetter(samples, valid);
            case UNDERSCORE -> insertAnywhere(samples, valid, "_");
            case PUNCTUATION_MARK -> insertAnywhere(samples, valid, samples.oneOf(PUNCTUATION));
            case NON_ASCII_LETTER -> insertAnywhere(samples, valid, samples.oneOf(NON_ASCII_LETTERS));
            case LEADING_HYPHEN -> "-" + valid;
            case TRAILING_HYPHEN -> valid + "-";
            case CONSECUTIVE_HYPHENS -> insertAnywhere(samples, valid, "--");
            case LEADING_DIGIT -> characterFrom(samples, DIGITS) + valid;
        };
        String expectedRule = corruption == Corruption.BLANK ? BLANK_IDENTIFIER : INVALID_IDENTIFIER;

        return new InvalidIdentifier(corruption, identifier, expectedRule);
    }

    private static String insertAnywhere(PropertyCheck samples, String identifier, String insertion) {
        int position = samples.intBetween(0, identifier.length());

        return identifier.substring(0, position) + insertion + identifier.substring(position);
    }

    private static String uppercaseOneLetter(PropertyCheck samples, String identifier) {
        List<Integer> letterPositions = new ArrayList<>();

        for (int position = 0; position < identifier.length(); position++) {
            if (LETTERS.indexOf(identifier.charAt(position)) >= 0) {
                letterPositions.add(position);
            }
        }

        int position = samples.oneOf(letterPositions);

        return identifier.substring(0, position)
                + Character.toUpperCase(identifier.charAt(position))
                + identifier.substring(position + 1);
    }

    private static void appendCharacters(PropertyCheck samples, StringBuilder identifier, int count) {
        for (int index = 0; index < count; index++) {
            identifier.append(characterFrom(samples, LETTERS_AND_DIGITS));
        }
    }

    private static char characterFrom(PropertyCheck samples, String alphabet) {
        return alphabet.charAt(samples.intBetween(0, alphabet.length() - 1));
    }

    private static List<SimulationSystem> systemsFor(List<String> identifiers) {
        List<SimulationSystem> systems = new ArrayList<>(identifiers.size());

        for (String identifier : identifiers) {
            systems.add(new RecordingSimulationSystem(identifier));
        }

        return List.copyOf(systems);
    }

    private static SystemSchedule scheduleWith(List<SimulationSystem> systems) {
        SystemSchedule schedule = new SystemSchedule();
        systems.forEach(schedule::register);

        return schedule;
    }

    private enum Corruption {
        BLANK,
        WHITESPACE_INSIDE_OR_AROUND,
        UPPERCASE_LETTER,
        UNDERSCORE,
        PUNCTUATION_MARK,
        NON_ASCII_LETTER,
        LEADING_HYPHEN,
        TRAILING_HYPHEN,
        CONSECUTIVE_HYPHENS,
        LEADING_DIGIT
    }

    private record InvalidIdentifier(Corruption corruption, String identifier, String expectedRule) {
    }

    private record InvalidRegistration(List<String> registered, InvalidIdentifier candidate) {
    }

    private record DuplicateAttempt(List<String> identifiers, int duplicateIndex, boolean sameInstance) {
    }

    private record FrozenRun(List<String> registered, List<String> candidates) {
    }

}
