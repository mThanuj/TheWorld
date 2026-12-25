package com.theworld.simulation.engine;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

class SystemScheduleTest {

    private static final String BLANK_IDENTIFIER = "System identifier must not be blank";
    private static final String INVALID_IDENTIFIER = "Invalid system identifier";
    private static final String DUPLICATE_IDENTIFIER = "Duplicate system identifier";
    private static final String FROZEN = "System schedule is frozen";

    @Test
    void startsEmptyAndMutable() {
        SystemSchedule schedule = new SystemSchedule();

        assertThat(schedule.systems()).isEmpty();
        assertThat(schedule.isFrozen()).isFalse();
    }

    @Test
    void keepsSeparateSchedulesIndependent() {
        SimulationSystem environment = new RecordingSimulationSystem("environment");
        SystemSchedule populated = new SystemSchedule();
        SystemSchedule frozen = new SystemSchedule();

        populated.register(environment);
        frozen.freeze();

        assertThat(populated.systems()).containsExactly(environment);
        assertThat(populated.isFrozen()).isFalse();
        assertThat(frozen.systems()).isEmpty();
        assertThat(frozen.isFrozen()).isTrue();
    }

    @Test
    void registersASingleSystem() {
        SimulationSystem environment = new RecordingSimulationSystem("environment");
        SystemSchedule schedule = new SystemSchedule();

        schedule.register(environment);

        assertThat(schedule.systems()).singleElement().isSameAs(environment);
        assertThat(schedule.isFrozen()).isFalse();
    }

    @Test
    void preservesRegistrationOrderAndIdentity() {
        SimulationSystem resources = new RecordingSimulationSystem("resource-regeneration");
        SimulationSystem environment = new RecordingSimulationSystem("environment");
        SimulationSystem needs = new RecordingSimulationSystem("human-needs");
        SystemSchedule schedule = new SystemSchedule();

        schedule.register(resources);
        schedule.register(environment);
        schedule.register(needs);

        assertThat(schedule.systems()).satisfiesExactly(
                first -> assertThat(first).isSameAs(resources),
                second -> assertThat(second).isSameAs(environment),
                third -> assertThat(third).isSameAs(needs)
        );
    }

    @Test
    void acceptsSystemsWhoseIdentifiersShareAPrefix() {
        SimulationSystem resource = new RecordingSimulationSystem("resource");
        SimulationSystem secondResource = new RecordingSimulationSystem("resource-2");
        SimulationSystem resources = new RecordingSimulationSystem("resource-regeneration");
        SystemSchedule schedule = new SystemSchedule();

        schedule.register(resource);
        schedule.register(secondResource);
        schedule.register(resources);

        assertThat(schedule.systems()).containsExactly(resource, secondResource, resources);
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {
            "environment",
            "human-needs",
            "resource-regeneration",
            "system2",
            "resource-2",
            "a",
            "a1-2b-c3"
    })
    void acceptsLowercaseKebabCaseIdentifier(String identifier) {
        SimulationSystem system = new RecordingSimulationSystem(identifier);
        SystemSchedule schedule = new SystemSchedule();

        schedule.register(system);

        assertThat(schedule.systems()).singleElement().isSameAs(system);
    }

    @Test
    void neitherRegisteringNorFreezingExecutesASystem() {
        RecordingSimulationSystem environment = new RecordingSimulationSystem("environment");
        SystemSchedule schedule = new SystemSchedule();

        schedule.register(environment);
        schedule.freeze();

        assertThat(environment.receivedContexts()).isEmpty();
    }

    @Test
    void rejectsNullSystemAndKeepsTheSchedule() {
        SimulationSystem environment = new RecordingSimulationSystem("environment");
        SystemSchedule schedule = scheduleWith(environment);

        assertThatIllegalArgumentException()
                .isThrownBy(() -> schedule.register(null))
                .withMessageStartingWith("System must not be null");

        assertThat(schedule.systems()).containsExactly(environment);
        assertThat(schedule.isFrozen()).isFalse();
    }

    @Test
    void rejectsNullIdentifierAndKeepsTheSchedule() {
        SimulationSystem environment = new RecordingSimulationSystem("environment");
        SystemSchedule schedule = scheduleWith(environment);

        assertThatIllegalArgumentException()
                .isThrownBy(() -> schedule.register(new RecordingSimulationSystem(null)))
                .withMessageStartingWith("System identifier must not be null");

        assertThat(schedule.systems()).containsExactly(environment);
        assertThat(schedule.isFrozen()).isFalse();
    }

    static Stream<Arguments> invalidIdentifiers() {
        return Stream.of(
                Arguments.of("empty", "", BLANK_IDENTIFIER),
                Arguments.of("single space", " ", BLANK_IDENTIFIER),
                Arguments.of("single tab", "\t", BLANK_IDENTIFIER),
                Arguments.of("mixed whitespace", " \t\r\n ", BLANK_IDENTIFIER),
                Arguments.of("leading space", " environment", INVALID_IDENTIFIER),
                Arguments.of("trailing space", "environment ", INVALID_IDENTIFIER),
                Arguments.of("leading tab", "\tenvironment", INVALID_IDENTIFIER),
                Arguments.of("trailing newline", "environment\n", INVALID_IDENTIFIER),
                Arguments.of("uppercase first letter", "Environment", INVALID_IDENTIFIER),
                Arguments.of("uppercase inner letter", "humanNeeds", INVALID_IDENTIFIER),
                Arguments.of("all uppercase", "ENVIRONMENT", INVALID_IDENTIFIER),
                Arguments.of("underscore separator", "human_needs", INVALID_IDENTIFIER),
                Arguments.of("embedded space", "human needs", INVALID_IDENTIFIER),
                Arguments.of("embedded tab", "human\tneeds", INVALID_IDENTIFIER),
                Arguments.of("leading hyphen", "-environment", INVALID_IDENTIFIER),
                Arguments.of("trailing hyphen", "environment-", INVALID_IDENTIFIER),
                Arguments.of("consecutive hyphens", "human--needs", INVALID_IDENTIFIER),
                Arguments.of("hyphen only", "-", INVALID_IDENTIFIER),
                Arguments.of("leading digit", "2system", INVALID_IDENTIFIER),
                Arguments.of("digits only", "42", INVALID_IDENTIFIER),
                Arguments.of("dot separator", "human.needs", INVALID_IDENTIFIER),
                Arguments.of("slash separator", "human/needs", INVALID_IDENTIFIER),
                Arguments.of("colon separator", "human:needs", INVALID_IDENTIFIER),
                Arguments.of("trailing exclamation mark", "environment!", INVALID_IDENTIFIER),
                Arguments.of("non-ascii letter", "caf\u00e9", INVALID_IDENTIFIER)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidIdentifiers")
    void rejectsInvalidIdentifierNamingTheBrokenRuleAndKeepsTheSchedule(String scenario, String identifier,
                                                                         String expectedRule) {
        SimulationSystem environment = new RecordingSimulationSystem("environment");
        SystemSchedule schedule = scheduleWith(environment);

        assertThatIllegalArgumentException()
                .isThrownBy(() -> schedule.register(new RecordingSimulationSystem(identifier)))
                .withMessageStartingWith(expectedRule);

        assertThat(schedule.systems()).containsExactly(environment);
        assertThat(schedule.isFrozen()).isFalse();
    }

    @Test
    void rejectsRegisteringTheSameSystemTwice() {
        SimulationSystem environment = new RecordingSimulationSystem("environment");
        SystemSchedule schedule = scheduleWith(environment);

        assertThatIllegalArgumentException()
                .isThrownBy(() -> schedule.register(environment))
                .withMessageStartingWith(DUPLICATE_IDENTIFIER);

        assertThat(schedule.systems()).containsExactly(environment);
        assertThat(schedule.isFrozen()).isFalse();
    }

    @Test
    void rejectsADifferentSystemWithARegisteredIdentifierAndKeepsTheOriginal() {
        SimulationSystem original = new RecordingSimulationSystem("environment");
        SimulationSystem needs = new RecordingSimulationSystem("human-needs");
        SimulationSystem replacement = new RecordingSimulationSystem("environment");
        SystemSchedule schedule = scheduleWith(original, needs);

        assertThatIllegalArgumentException()
                .isThrownBy(() -> schedule.register(replacement))
                .withMessageStartingWith(DUPLICATE_IDENTIFIER);

        assertThat(schedule.systems()).satisfiesExactly(
                first -> assertThat(first).isSameAs(original),
                second -> assertThat(second).isSameAs(needs)
        );
        assertThat(schedule.isFrozen()).isFalse();
    }

    @Test
    void stillAcceptsRegistrationAfterARejectedDuplicate() {
        SimulationSystem environment = new RecordingSimulationSystem("environment");
        SimulationSystem needs = new RecordingSimulationSystem("human-needs");
        SystemSchedule schedule = scheduleWith(environment);
        assertThatIllegalArgumentException()
                .isThrownBy(() -> schedule.register(new RecordingSimulationSystem("environment")));

        schedule.register(needs);

        assertThat(schedule.systems()).containsExactly(environment, needs);
    }

    @Test
    void freezesAnEmptySchedule() {
        SystemSchedule schedule = new SystemSchedule();

        schedule.freeze();

        assertThat(schedule.isFrozen()).isTrue();
        assertThat(schedule.systems()).isEmpty();
    }

    @Test
    void freezesAPopulatedScheduleKeepingItsSystemsInOrder() {
        SimulationSystem environment = new RecordingSimulationSystem("environment");
        SimulationSystem needs = new RecordingSimulationSystem("human-needs");
        SystemSchedule schedule = scheduleWith(environment, needs);

        schedule.freeze();

        assertThat(schedule.isFrozen()).isTrue();
        assertThat(schedule.systems()).containsExactly(environment, needs);
    }

    @Test
    void freezingAFrozenScheduleIsANoOp() {
        SimulationSystem environment = new RecordingSimulationSystem("environment");
        SystemSchedule schedule = frozenScheduleWith(environment);

        assertThatCode(schedule::freeze).doesNotThrowAnyException();

        assertThat(schedule.isFrozen()).isTrue();
        assertThat(schedule.systems()).containsExactly(environment);
    }

    @Test
    void rejectsRegistrationOnceAnEmptyScheduleIsFrozen() {
        SystemSchedule schedule = frozenScheduleWith();

        assertThatIllegalStateException()
                .isThrownBy(() -> schedule.register(new RecordingSimulationSystem("environment")))
                .withMessageStartingWith(FROZEN);

        assertThat(schedule.systems()).isEmpty();
        assertThat(schedule.isFrozen()).isTrue();
    }

    static Stream<Arguments> identifiersRegisteredAfterFreezing() {
        Stream<Arguments> validOrMissing = Stream.of(
                Arguments.of("unregistered identifier", "human-needs"),
                Arguments.of("registered identifier", "environment"),
                Arguments.of("null identifier", null)
        );
        Stream<Arguments> invalid = invalidIdentifiers()
                .map(Arguments::get)
                .map(row -> Arguments.of(row[0], row[1]));

        return Stream.concat(validOrMissing, invalid);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("identifiersRegisteredAfterFreezing")
    void rejectsRegistrationOnceFrozenBeforeValidatingTheSystem(String scenario, String identifier) {
        SimulationSystem environment = new RecordingSimulationSystem("environment");
        SystemSchedule schedule = frozenScheduleWith(environment);

        assertThatIllegalStateException()
                .isThrownBy(() -> schedule.register(new RecordingSimulationSystem(identifier)))
                .withMessageStartingWith(FROZEN);

        assertThat(schedule.systems()).containsExactly(environment);
        assertThat(schedule.isFrozen()).isTrue();
    }

    @Test
    void rejectsReRegisteringTheSameSystemOnceFrozen() {
        SimulationSystem environment = new RecordingSimulationSystem("environment");
        SystemSchedule schedule = frozenScheduleWith(environment);

        assertThatIllegalStateException()
                .isThrownBy(() -> schedule.register(environment))
                .withMessageStartingWith(FROZEN);

        assertThat(schedule.systems()).containsExactly(environment);
        assertThat(schedule.isFrozen()).isTrue();
    }

    @Test
    void rejectsNullSystemOnceFrozen() {
        SimulationSystem environment = new RecordingSimulationSystem("environment");
        SystemSchedule schedule = frozenScheduleWith(environment);

        assertThatIllegalStateException()
                .isThrownBy(() -> schedule.register(null))
                .withMessageStartingWith(FROZEN);

        assertThat(schedule.systems()).containsExactly(environment);
        assertThat(schedule.isFrozen()).isTrue();
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(ListMutation.class)
    void exposesItsSystemsAsAnUnmodifiableList(ListMutation mutation) {
        SimulationSystem environment = new RecordingSimulationSystem("environment");
        SimulationSystem needs = new RecordingSimulationSystem("human-needs");
        SystemSchedule schedule = scheduleWith(environment, needs);
        List<SimulationSystem> systems = schedule.systems();

        assertThatExceptionOfType(UnsupportedOperationException.class)
                .isThrownBy(() -> mutation.applyTo(systems));

        assertThat(systems).containsExactly(environment, needs);
        assertThat(schedule.systems()).containsExactly(environment, needs);
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(ListMutation.class)
    void exposesAFrozenSchedulesSystemsAsAnUnmodifiableList(ListMutation mutation) {
        SimulationSystem environment = new RecordingSimulationSystem("environment");
        SimulationSystem needs = new RecordingSimulationSystem("human-needs");
        SystemSchedule schedule = frozenScheduleWith(environment, needs);
        List<SimulationSystem> systems = schedule.systems();

        assertThatExceptionOfType(UnsupportedOperationException.class)
                .isThrownBy(() -> mutation.applyTo(systems));

        assertThat(systems).containsExactly(environment, needs);
        assertThat(schedule.systems()).containsExactly(environment, needs);
    }

    @Test
    void exposesAnEmptyScheduleAsAnUnmodifiableList() {
        SystemSchedule schedule = new SystemSchedule();
        List<SimulationSystem> systems = schedule.systems();

        assertThatExceptionOfType(UnsupportedOperationException.class)
                .isThrownBy(() -> systems.add(new RecordingSimulationSystem("environment")));

        assertThat(schedule.systems()).isEmpty();
    }

    @Test
    void keepsAnEmptySnapshotEmptyAfterLaterRegistrations() {
        SystemSchedule schedule = new SystemSchedule();
        List<SimulationSystem> snapshot = schedule.systems();

        schedule.register(new RecordingSimulationSystem("environment"));

        assertThat(snapshot).isEmpty();
    }

    @Test
    void keepsEarlierSnapshotsUnchangedByLaterRegistrations() {
        SimulationSystem environment = new RecordingSimulationSystem("environment");
        SimulationSystem needs = new RecordingSimulationSystem("human-needs");
        SystemSchedule schedule = scheduleWith(environment);
        List<SimulationSystem> snapshot = schedule.systems();

        schedule.register(needs);

        assertThat(snapshot).containsExactly(environment);
        assertThat(schedule.systems()).containsExactly(environment, needs);
    }

    private static SystemSchedule scheduleWith(SimulationSystem... systems) {
        SystemSchedule schedule = new SystemSchedule();

        for (SimulationSystem system : systems) {
            schedule.register(system);
        }

        return schedule;
    }

    private static SystemSchedule frozenScheduleWith(SimulationSystem... systems) {
        SystemSchedule schedule = scheduleWith(systems);
        schedule.freeze();

        return schedule;
    }

    enum ListMutation {
        ADD(systems -> systems.add(new RecordingSimulationSystem("resource-regeneration"))),
        INSERT(systems -> systems.add(0, new RecordingSimulationSystem("resource-regeneration"))),
        REMOVE_BY_INDEX(systems -> systems.remove(0)),
        REMOVE_ELEMENT(systems -> systems.remove(systems.getFirst())),
        REPLACE(systems -> systems.set(0, new RecordingSimulationSystem("resource-regeneration"))),
        CLEAR(List::clear);

        private final Consumer<List<SimulationSystem>> mutation;

        ListMutation(Consumer<List<SimulationSystem>> mutation) {
            this.mutation = mutation;
        }

        void applyTo(List<SimulationSystem> systems) {
            this.mutation.accept(systems);
        }
    }

}
