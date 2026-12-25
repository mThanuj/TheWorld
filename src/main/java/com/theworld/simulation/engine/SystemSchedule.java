package com.theworld.simulation.engine;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SystemSchedule {

    private final Map<String, SimulationSystem> systems;
    private boolean frozen;
    private static final Pattern systemIdentifierPattern = Pattern.compile("[a-z][a-z0-9]*(?:-[a-z0-9]+)*");

    public SystemSchedule() {
        this.systems = new LinkedHashMap<>();
        this.frozen = false;
    }

    public void register(SimulationSystem system) {
        validateSystemDuringRegistration(system);

        this.systems.put(system.id(), system);
    }

    private void validateSystemDuringRegistration(SimulationSystem system) {
        if (this.isFrozen()) {
            throw new IllegalStateException("System schedule is frozen");
        }

        if (system == null) {
            throw new IllegalArgumentException("System must not be null");
        }

        if (system.id() == null) {
            throw new IllegalArgumentException("System identifier must not be null");
        }

        if (system.id().isBlank()) {
            throw new IllegalArgumentException("System identifier must not be blank");
        }

        Matcher systemIdentifierMatcher = systemIdentifierPattern.matcher(system.id());
        if (!systemIdentifierMatcher.matches()) {
            throw new IllegalArgumentException("Invalid system identifier");
        }

        if (this.systems.containsKey(system.id())) {
            throw new IllegalArgumentException("Duplicate system identifier");
        }
    }

    public List<SimulationSystem> systems() {
        return this.systems.values().stream().toList();
    }

    public void freeze() {
        this.frozen = true;
    }

    public boolean isFrozen() {
        return this.frozen;
    }

}
