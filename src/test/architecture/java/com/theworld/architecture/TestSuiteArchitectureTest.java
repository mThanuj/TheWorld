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

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.annotation.Annotation;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThat;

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

    private static final String FIXTURES_ROOT = "fixtures";

    private static final List<String> LEVEL_ROOTS = List.of(
            "unit", "component", "property", "architecture", "integration", "system", "e2e", FIXTURES_ROOT
    );

    private static final List<Map.Entry<String, String>> ROOTS_BY_SUFFIX = List.of(
            Map.entry("ComponentTest", "component"),
            Map.entry("PropertyTest", "property"),
            Map.entry("ArchitectureTest", "architecture"),
            Map.entry("Test", "unit"),
            Map.entry("SystemIT", "system"),
            Map.entry("E2EIT", "e2e"),
            Map.entry("IT", "integration")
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

    @Test
    void theTestSourceTreeHasOnlyTheLevelRootsWithJavaAndResourcesFolders() {
        Path testSources = testSources();

        List<String> roots = visibleNamesIn(testSources);

        assertThat(roots).isSubsetOf(LEVEL_ROOTS);
        assertThat(roots).allSatisfy(root ->
                assertThat(visibleNamesIn(testSources.resolve(root))).as(root).isSubsetOf("java", "resources"));
    }

    @Test
    void everyTestClassLivesInTheRootOfItsSuffix() {
        Path testSources = testSources();

        List<String> misplaced = LEVEL_ROOTS.stream()
                .filter(root -> !root.equals(FIXTURES_ROOT))
                .flatMap(root -> javaFilesIn(testSources.resolve(root).resolve("java")).stream()
                        .filter(file -> !rootFor(file).equals(root))
                        .map(file -> root + "/java/" + file + " belongs in " + rootFor(file)))
                .toList();

        assertThat(misplaced).isEmpty();
    }

    @Test
    void fixturesHoldNoTestClasses() {
        Path fixtureSources = testSources().resolve(FIXTURES_ROOT).resolve("java");

        List<String> tests = javaFilesIn(fixtureSources).stream()
                .filter(file -> !rootFor(file).equals(FIXTURES_ROOT))
                .map(file -> file + " belongs in " + rootFor(file))
                .toList();

        assertThat(tests).isEmpty();
    }

    @Test
    void noResourcePathIsInMoreThanOneRoot() {
        Path testSources = testSources();

        Map<Path, List<String>> rootsByResource = LEVEL_ROOTS.stream()
                .flatMap(root -> filesIn(testSources.resolve(root).resolve("resources")).stream()
                        .map(resource -> Map.entry(resource, root)))
                .collect(Collectors.groupingBy(Map.Entry::getKey, TreeMap::new,
                        Collectors.mapping(Map.Entry::getValue, Collectors.toList())));

        assertThat(rootsByResource).allSatisfy((resource, roots) ->
                assertThat(roots).as("roots holding %s", resource).hasSize(1));
    }

    private static Path testSources() {
        String basedir = System.getProperty("theworld.basedir");

        assertThat(basedir).as("system property theworld.basedir").isNotBlank();

        return Path.of(basedir, "src", "test");
    }

    private static String rootFor(Path javaFile) {
        String className = javaFile.getFileName().toString().replaceFirst("\\.java$", "");

        return ROOTS_BY_SUFFIX.stream()
                .filter(entry -> className.endsWith(entry.getKey()))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(FIXTURES_ROOT);
    }

    private static List<Path> javaFilesIn(Path directory) {
        return filesIn(directory).stream()
                .filter(file -> file.getFileName().toString().endsWith(".java"))
                .toList();
    }

    private static List<Path> filesIn(Path directory) {
        if (Files.notExists(directory)) {
            return List.of();
        }

        try (Stream<Path> paths = Files.walk(directory)) {
            return paths.filter(Files::isRegularFile)
                    .filter(path -> !path.getFileName().toString().startsWith("."))
                    .map(directory::relativize)
                    .sorted()
                    .toList();
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private static List<String> visibleNamesIn(Path directory) {
        try (Stream<Path> children = Files.list(directory)) {
            return children.map(child -> child.getFileName().toString())
                    .filter(name -> !name.startsWith("."))
                    .sorted()
                    .toList();
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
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
