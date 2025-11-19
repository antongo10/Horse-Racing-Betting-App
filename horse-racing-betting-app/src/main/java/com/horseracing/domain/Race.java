package com.horseracing.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Race {
    private final String id;
    private final String name;
    private final double distanceMeters;
    private final List<Horse> entrants;
    private final Instant scheduledAt;

    public Race(String name, double distanceMeters, List<Horse> entrants, Instant scheduledAt) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.distanceMeters = distanceMeters;
        this.entrants = new ArrayList<>(entrants);
        this.scheduledAt = scheduledAt;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getDistanceMeters() { return distanceMeters; }
    public List<Horse> getEntrants() { return Collections.unmodifiableList(entrants); }
    public Instant getScheduledAt() { return scheduledAt; }
}