package com.horseracing.simulation;

import com.horseracing.domain.Horse;
import com.horseracing.domain.Race;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * Very simple probabilistic race simulator. For MVP only.
 */
public class RaceSimulator {
    private final Random random = new Random();

    public RaceResult simulate(Race race) {
        List<HorsePerformance> performances = new ArrayList<>();
        for (Horse h : race.getEntrants()) {
            double variability = (0.5 + h.getTemperament()) * (random.nextDouble() - 0.5); // -0.5..0.5 scaled
            double staminaFactor = 1.0 - (1.0 - h.getStamina()) * 0.3; // reduce speed if low stamina
            double effectiveSpeed = h.getBaseSpeed() * staminaFactor * (1.0 + variability * 0.2);
            double time = race.getDistanceMeters() / Math.max(0.1, effectiveSpeed);
            performances.add(new HorsePerformance(h, time));
        }
        performances.sort(Comparator.comparingDouble(hp -> hp.timeSeconds));
        List<Horse> order = new ArrayList<>();
        for (HorsePerformance hp : performances) {
            order.add(hp.horse);
        }
        return new RaceResult(order);
    }

    private static class HorsePerformance {
        final Horse horse;
        final double timeSeconds;
        HorsePerformance(Horse horse, double timeSeconds) {
            this.horse = horse;
            this.timeSeconds = timeSeconds;
        }
    }
}