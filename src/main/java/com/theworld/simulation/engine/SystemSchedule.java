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
        String identifier = system.id();

        validateSystemDuringRegistration(identifier, system);

        this.systems.put(identifier, system);
    }

    private void validateSystemDuringRegistration(String identifier, SimulationSystem system) {
        if (this.isFrozen()) {
            throw new IllegalStateException("System schedule is frozen");
        }

        if (system == null) {
            throw new IllegalArgumentException("System must not be null");
        }

        if (identifier == null) {
            throw new IllegalArgumentException("System identifier must not be null");
        }

        if (identifier.isBlank()) {
            throw new IllegalArgumentException("System identifier must not be blank");
        }

        Matcher systemIdentifierMatcher = SYSTEM_IDENTIFIER_PATTERN.matcher(identifier);
        if (!systemIdentifierMatcher.matches()) {
            throw new IllegalArgumentException("Invalid system identifier");
        }

        if (this.systems.containsKey(identifier)) {
            throw new IllegalArgumentException("Duplicate system identifier");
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
