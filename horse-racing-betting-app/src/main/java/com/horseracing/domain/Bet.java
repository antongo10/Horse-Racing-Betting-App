package com.horseracing.domain;

import java.math.BigDecimal;
import java.util.UUID;

public class Bet {
    private final String id;
    private final String raceId;
    private final Horse horse;
    private final BetType type;
    private final BigDecimal stake; // amount wagered
    private final double odds; // decimal odds (e.g., 2.5)

    public Bet(String raceId, Horse horse, BetType type, BigDecimal stake, double odds) {
        this.id = UUID.randomUUID().toString();
        this.raceId = raceId;
        this.horse = horse;
        this.type = type;
        this.stake = stake;
        this.odds = odds;
    }

    public String getId() { return id; }
    public String getRaceId() { return raceId; }
    public Horse getHorse() { return horse; }
    public BetType getType() { return type; }
    public BigDecimal getStake() { return stake; }
    public double getOdds() { return odds; }
}