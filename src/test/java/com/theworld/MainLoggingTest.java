package com.theworld;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

class MainLoggingTest {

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
    void mainLogsGreetingAtInfo() {
        Main.main();

        assertEquals(1, captured.list.size());
        ILoggingEvent event = captured.list.getFirst();
        assertEquals(Level.INFO, event.getLevel());
        assertEquals("Hello world", event.getFormattedMessage());
    }
}
