package com.theworld.architecture;

import com.theworld.testing.PropertyCheck;
import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.params.ParameterizedTest;

import java.lang.annotation.Annotation;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class TestSuiteArchitectureTest {

    private static final JavaClasses TEST_CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.ONLY_INCLUDE_TESTS)
            .importPackages("com.theworld");

    private static final List<Class<? extends Annotation>> TEST_ANNOTATIONS = List.of(
            Test.class,
            ParameterizedTest.class,
            RepeatedTest.class,
            TestFactory.class,
            TestTemplate.class
    );

    @Test
    void testClassesUseARunnerSuffix() {
        classes().that(declareMethodsAnnotatedWith(TEST_ANNOTATIONS))
                .should(beDeclaredInATopLevelClassNamedWith("Test", "IT"))
                .check(TEST_CLASSES);
    }

    @Test
    void propertyChecksLiveInPropertyTests() {
        noClasses().that(areDeclaredOutsideATopLevelClassNamedWith("PropertyTest"))
                .and().resideOutsideOfPackage("com.theworld.testing..")
                .should().callMethod(PropertyCheck.class, "forAll", Function.class, Consumer.class)
                .check(TEST_CLASSES);
    }

    @Test
    void testsUseOnlySeededRandomness() {
        noClasses()
                .should().accessTargetWhere(NondeterministicAccess.UNSEEDED_RANDOMNESS)
                .check(TEST_CLASSES);
    }

    @Test
    void testsDoNotSleep() {
        noClasses()
                .should().accessTargetWhere(NondeterministicAccess.SLEEP)
                .check(TEST_CLASSES);
    }

    private static DescribedPredicate<JavaClass> declareMethodsAnnotatedWith(
            List<Class<? extends Annotation>> annotations
    ) {
        return DescribedPredicate.describe(
                "declare methods annotated with " + annotations.stream().map(Class::getSimpleName).toList(),
                javaClass -> javaClass.getMethods().stream()
                        .anyMatch(method -> annotations.stream().anyMatch(method::isAnnotatedWith))
        );
    }

    private static DescribedPredicate<JavaClass> areDeclaredOutsideATopLevelClassNamedWith(String suffix) {
        return DescribedPredicate.describe(
                "are declared outside a top-level class whose name ends with " + suffix,
                javaClass -> !topLevelClassOf(javaClass).getSimpleName().endsWith(suffix)
        );
    }

    private static ArchCondition<JavaClass> beDeclaredInATopLevelClassNamedWith(String... suffixes) {
        List<String> allowedSuffixes = List.of(suffixes);

        return new ArchCondition<>("be declared in a top-level class whose name ends with " + allowedSuffixes) {
            @Override
            public void check(JavaClass javaClass, ConditionEvents events) {
                JavaClass topLevelClass = topLevelClassOf(javaClass);
                boolean satisfied = allowedSuffixes.stream().anyMatch(topLevelClass.getSimpleName()::endsWith);

                events.add(new SimpleConditionEvent(
                        javaClass,
                        satisfied,
                        javaClass.getName() + " is declared in " + topLevelClass.getName()
                ));
            }
        };
    }

    private static JavaClass topLevelClassOf(JavaClass javaClass) {
        JavaClass current = javaClass;

        while (current.getEnclosingClass().isPresent()) {
            current = current.getEnclosingClass().get();
        }

        return current;
    }

}
