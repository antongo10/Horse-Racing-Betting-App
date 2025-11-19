package com.horseracing.simulation;

import com.horseracing.domain.Horse;
import java.util.List;
import java.util.Collections;

public class RaceResult {
    private final List<Horse> finishingOrder;

    public RaceResult(List<Horse> finishingOrder) {
        this.finishingOrder = List.copyOf(finishingOrder);
    }

    public List<Horse> getFinishingOrder() {
        return Collections.unmodifiableList(finishingOrder);
    }

    public Horse getWinner() {
        return finishingOrder.isEmpty() ? null : finishingOrder.get(0);
    }

    public int positionOf(Horse horse) {
        for (int i = 0; i < finishingOrder.size(); i++) {
            if (finishingOrder.get(i).equals(horse)) return i + 1;
        }
        return -1;
    }
}