package com.horseracing.service;

import com.horseracing.domain.Horse;
import com.horseracing.domain.Race;
import java.util.HashMap;
import java.util.Map;

/**
 * MVP odds calculator: derive decimal odds inversely from baseSpeed and stamina.
 */
public class OddsService {
    public Map<Horse, Double> calculateOdds(Race race) {
        Map<Horse, Double> odds = new HashMap<>();
        double sumScore = 0.0;
        Map<Horse, Double> scores = new HashMap<>();
        for (Horse h : race.getEntrants()) {
            double score = h.getBaseSpeed() * (0.8 + h.getStamina() * 0.2);
            scores.put(h, score);
            sumScore += score;
        }
        for (Map.Entry<Horse, Double> e : scores.entrySet()) {
            double prob = e.getValue() / sumScore; // 0..1
            double decOdds = Math.max(1.2, 1.0 / prob * 0.9); // floor odds
            odds.put(e.getKey(), round2(decOdds));
        }
        return odds;
    }

    private double round2(double v) { return Math.round(v * 100.0) / 100.0; }
}