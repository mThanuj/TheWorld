package com.theworld.simulation.engine;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;

final class SystemFailures {

    private SystemFailures() {
    }

    static Consumer<SimulationContext> throwing(Throwable failure) {
        return throwingAfter(0, failure);
    }

    static Consumer<SimulationContext> throwingAfter(int successfulExecutions, Throwable failure) {
        assertThat(successfulExecutions).as("successful executions before the failure").isNotNegative();
        assertThat(failure).as("failure").isInstanceOfAny(RuntimeException.class, Error.class);
        AtomicInteger executions = new AtomicInteger();

        return context -> {
            if (executions.incrementAndGet() > successfulExecutions) {
                rethrow(failure);
            }
        };
    }

    private static void rethrow(Throwable failure) {
        if (failure instanceof Error error) {
            throw error;
        }

        throw (RuntimeException) failure;
    }

}
