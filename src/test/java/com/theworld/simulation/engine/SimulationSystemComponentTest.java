package com.theworld.simulation.engine;

import com.theworld.simulation.time.SimulationCalendar;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SimulationSystemComponentTest {

    @Test
    void executesAgainstTheSuppliedContext() {
        SimulationContext context = new SimulationContext(144, 1440, 10, SimulationCalendar.fromElapsedMinutes(1440));
        RecordingSimulationSystem recording = new RecordingSimulationSystem("recording-system");
        SimulationSystem system = recording;

        system.execute(context);

        assertThat(recording.receivedContexts()).singleElement().isSameAs(context);
    }

    @Test
    void exposesItsIdentifierThroughTheInterface() {
        SimulationSystem system = new RecordingSimulationSystem("recording-system");

        String id = system.id();

        assertThat(id).isEqualTo("recording-system");
    }

}
