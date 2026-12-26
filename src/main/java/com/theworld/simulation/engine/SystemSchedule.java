package com.theworld.simulation.engine;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SystemSchedule {

    private final Map<String, SimulationSystem> systems;
    private boolean frozen;
    private static final Pattern SYSTEM_IDENTIFIER_PATTERN = Pattern.compile("[a-z][a-z0-9]*(?:-[a-z0-9]+)*");

    public SystemSchedule() {
        this.systems = new LinkedHashMap<>();
        this.frozen = false;
    }

    public void register(SimulationSystem system) {
        if (this.isFrozen()) {
            throw SystemScheduleRejection.FROZEN.exception();
        }

        if (system == null) {
            throw SystemScheduleRejection.MISSING_SYSTEM.exception();
        }

        String identifier = system.id();

        validateSystemIdentifierDuringRegistration(identifier);

        this.systems.put(identifier, system);
    }

    private void validateSystemIdentifierDuringRegistration(String identifier) {
        if (identifier == null) {
            throw SystemScheduleRejection.MISSING_IDENTIFIER.exception();
        }

        if (identifier.isBlank()) {
            throw SystemScheduleRejection.BLANK_IDENTIFIER.exception();
        }

        Matcher systemIdentifierMatcher = SYSTEM_IDENTIFIER_PATTERN.matcher(identifier);
        if (!systemIdentifierMatcher.matches()) {
            throw SystemScheduleRejection.INVALID_IDENTIFIER.exception();
        }

        if (this.systems.containsKey(identifier)) {
            throw SystemScheduleRejection.DUPLICATE_IDENTIFIER.exception();
        }
    }

    public List<SimulationSystem> systems() {
        return List.copyOf(this.systems.values());
    }

    public void freeze() {
        this.frozen = true;
    }

    public boolean isFrozen() {
        return this.frozen;
    }

}
