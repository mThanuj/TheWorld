package com.theworld;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

import static org.assertj.core.api.Assertions.assertThat;

class PackagedApplicationE2EIT {

    private static final String STARTUP_LINE = "Simulation configuration loaded: minutesPerTick=10, ticksPerSecond=1";
    private static final long TIMEOUT_SECONDS = 30;
    private static final List<String> TEST_ONLY_PACKAGES = List.of(
            "org/junit/",
            "org/assertj/",
            "com/tngtech/archunit/",
            "net/bytebuddy/",
            "org/opentest4j/",
            "org/apiguardian/",
            "com/theworld/testing/"
    );

    @TempDir
    Path workDirectory;

    @Test
    void startsLogsTheConfigurationAndExitsSuccessfully() throws Exception {
        RunResult result = run(List.of("-jar", packagedJar().toString()));

        assertThat(result.exitCode()).as(result.output()).isZero();
        assertThat(result.output()).contains(STARTUP_LINE);
        assertThat(workDirectory.resolve("theworld.log")).content(StandardCharsets.UTF_8).contains(STARTUP_LINE);
    }

    @Test
    void rejectsInvalidConfigurationWithExitStatusOne() throws Exception {
        String classPath = fixture("e2e/negative-minutes-per-tick") + File.pathSeparator + packagedJar();

        RunResult result = run(List.of("-cp", classPath, Main.class.getName()));

        assertThat(result.exitCode()).as(result.output()).isEqualTo(1);
        assertThat(result.output())
                .contains("Simulation config error:")
                .contains("minutesPerTick must be positive")
                .doesNotContain("Simulation configuration loaded");
    }

    @Test
    void bundlesNoTestOnlyClasses() throws IOException {
        try (JarFile jar = new JarFile(packagedJar().toFile())) {
            List<String> entries = jar.stream().map(JarEntry::getName).toList();

            assertThat(entries).contains("com/theworld/Main.class", "config/simulation.json");
            assertThat(entries)
                    .filteredOn(name -> TEST_ONLY_PACKAGES.stream().anyMatch(name::startsWith))
                    .isEmpty();
        }
    }

    private RunResult run(List<String> arguments) throws IOException, InterruptedException {
        List<String> command = new ArrayList<>();
        command.add(Path.of(System.getProperty("java.home"), "bin", "java").toString());
        command.add("-DLOG_DIR=" + workDirectory);
        command.addAll(arguments);

        Path output = workDirectory.resolve("process-output.txt");
        Process process = new ProcessBuilder(command)
                .directory(workDirectory.toFile())
                .redirectErrorStream(true)
                .redirectOutput(output.toFile())
                .start();

        try {
            assertThat(process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS))
                    .as("application exited within %d seconds", TIMEOUT_SECONDS)
                    .isTrue();

            return new RunResult(process.exitValue(), Files.readString(output, StandardCharsets.UTF_8));
        } finally {
            process.destroyForcibly().waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        }
    }

    private static Path packagedJar() {
        String jar = System.getProperty("theworld.jar");

        assertThat(jar).as("system property theworld.jar is set by the Failsafe configuration").isNotBlank();
        assertThat(Path.of(jar)).isRegularFile();

        return Path.of(jar);
    }

    private static Path fixture(String resource) throws URISyntaxException {
        return Path.of(Objects.requireNonNull(
                PackagedApplicationE2EIT.class.getClassLoader().getResource(resource),
                "missing test resource " + resource
        ).toURI());
    }

    private record RunResult(int exitCode, String output) {
    }

}
