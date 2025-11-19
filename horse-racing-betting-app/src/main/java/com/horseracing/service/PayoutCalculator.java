package com.horseracing.service;

import com.horseracing.domain.Bet;
import com.horseracing.domain.BetType;
import com.horseracing.simulation.RaceResult;

import java.math.BigDecimal;

public class PayoutCalculator {
    /**
     * Returns net winnings (profit). If losing, returns 0.
     */
    public BigDecimal calculateProfit(Bet bet, RaceResult result) {
        int position = result.positionOf(bet.getHorse());
        boolean win = switch (bet.getType()) {
            case WIN -> position == 1;
            case PLACE -> position > 0 && position <= 2;
            case SHOW -> position > 0 && position <= 3;
        };
        if (!win) return BigDecimal.ZERO;

        // Simple decimal odds payout: stake * (odds - 1) as profit
        BigDecimal oddsMinusOne = BigDecimal.valueOf(Math.max(1.0, bet.getOdds()) - 1.0);
        return bet.getStake().multiply(oddsMinusOne);
    }
}