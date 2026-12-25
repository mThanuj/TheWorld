package com.theworld.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;

import java.security.SecureRandom;

import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.GeneralCodingRules.NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS;
import static com.tngtech.archunit.library.GeneralCodingRules.NO_CLASSES_SHOULD_USE_JAVA_UTIL_LOGGING;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

class ArchitectureTest {

    private static final JavaClasses PRODUCTION_CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("com.theworld");

    @Test
    void configurationDependsOnNoOtherApplicationPackage() {
        noClasses().that().resideInAPackage("com.theworld.config..")
                .should().dependOnClassesThat(resideInAPackage("com.theworld..")
                        .and(not(resideInAPackage("com.theworld.config.."))))
                .check(PRODUCTION_CLASSES);
    }

    @Test
    void simulationDependsOnlyOnSimulationAndConfigurationTypes() {
        noClasses().that().resideInAPackage("com.theworld.simulation..")
                .should().dependOnClassesThat(resideInAPackage("com.theworld..")
                        .and(not(resideInAnyPackage("com.theworld.simulation..", "com.theworld.config.."))))
                .check(PRODUCTION_CLASSES);
    }

    @Test
    void applicationPackagesAreFreeOfCycles() {
        slices().matching("com.theworld.(*)..").should().beFreeOfCycles().check(PRODUCTION_CLASSES);
        slices().matching("com.theworld.simulation.(*)..").should().beFreeOfCycles().check(PRODUCTION_CLASSES);
    }

    @Test
    void simulationDoesNotReadTheWallClock() {
        noClasses().that().resideInAPackage("com.theworld.simulation..")
                .should().accessTargetWhere(NondeterministicAccess.WALL_CLOCK)
                .check(PRODUCTION_CLASSES);
    }

    @Test
    void simulationUsesNoUnseededRandomness() {
        noClasses().that().resideInAPackage("com.theworld.simulation..")
                .should().accessTargetWhere(NondeterministicAccess.UNSEEDED_RANDOMNESS)
                .orShould().dependOnClassesThat().areAssignableTo(SecureRandom.class)
                .check(PRODUCTION_CLASSES);
    }

    @Test
    void staticFieldsAreFinal() {
        fields().that().areStatic().should().beFinal().check(PRODUCTION_CLASSES);
    }

    @Test
    void noClassWritesToStandardStreams() {
        NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS.check(PRODUCTION_CLASSES);
    }

    @Test
    void noClassUsesJavaUtilLogging() {
        NO_CLASSES_SHOULD_USE_JAVA_UTIL_LOGGING.check(PRODUCTION_CLASSES);
    }

    @Test
    void loggersArePrivateStaticFinalAndNamedLog() {
        fields().that().haveRawType(Logger.class)
                .should().bePrivate()
                .andShould().beStatic()
                .andShould().beFinal()
                .andShould().haveName("LOG")
                .check(PRODUCTION_CLASSES);
    }

}
