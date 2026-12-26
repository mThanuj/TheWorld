package com.theworld;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

class ApplicationStartupSystemIT {

    private final Logger mainLogger = (Logger) LoggerFactory.getLogger(Main.class);
    private final ListAppender<ILoggingEvent> captured = new ListAppender<>();

    @BeforeEach
    void attachAppender() {
        captured.start();
        mainLogger.addAppender(captured);
    }

    @AfterEach
    void detachAppender() {
        mainLogger.detachAppender(captured);
        captured.stop();
    }

    @Test
    void startupLogsTheLoadedConfigurationAtInfo() throws IOException {
        Main.main();

        assertThat(captured.list)
                .extracting(ILoggingEvent::getFormattedMessage)
                .containsExactly("Simulation configuration loaded: minutesPerTick=10, ticksPerSecond=1");
        assertThat(captured.list)
                .extracting(ILoggingEvent::getLevel)
                .containsOnly(Level.INFO);
    }

}
