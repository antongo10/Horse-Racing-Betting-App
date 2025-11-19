package com.horseracing.domain;

import java.util.Objects;

public class Horse {
    private final String name;
    private final double baseSpeed; // meters/second baseline
    private final double stamina;   // 0..1 affects speed decay
    private final double temperament; // 0..1 randomness factor

    public Horse(String name, double baseSpeed, double stamina, double temperament) {
        this.name = name;
        this.baseSpeed = baseSpeed;
        this.stamina = stamina;
        this.temperament = temperament;
    }

    public String getName() { return name; }
    public double getBaseSpeed() { return baseSpeed; }
    public double getStamina() { return stamina; }
    public double getTemperament() { return temperament; }

    @Override
    public String toString() {
        return "Horse{" +
                "name='" + name + '\'' +
                ", baseSpeed=" + baseSpeed +
                ", stamina=" + stamina +
                ", temperament=" + temperament +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Horse)) return false;
        Horse horse = (Horse) o;
        return Objects.equals(name, horse.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}