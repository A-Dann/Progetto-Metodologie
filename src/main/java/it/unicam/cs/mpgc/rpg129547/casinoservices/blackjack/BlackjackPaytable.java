package it.unicam.cs.mpgc.rpg129547.casinoservices.blackjack;

import it.unicam.cs.mpgc.rpg129547.casinoservices.casinointefaces.Paytable;

/**
 * Manages the payout rules and configurations for Blackjack.
 */
public class BlackjackPaytable implements Paytable<BlackjackOutcome> {

    private final double blackjackMultiplier;  // 1.5 for standard 3:2 profit
    private final double standardWinMultiplier; // 1.0 for standard 1:1 profit

    /**
     * Constructs a default Paytable with standard casino rules.
     */
    public BlackjackPaytable() {
        this(1.5, 1.0);
    }

    /**
     * Constructs a Paytable with custom profit multipliers.
     *
     * @param blackjackMultiplier   the profit for each chip bet on a natural Blackjack.
     * @param standardWinMultiplier the profit for each chip bet on a normal win.
     */
    public BlackjackPaytable(double blackjackMultiplier, double standardWinMultiplier) {
        if (blackjackMultiplier <= 0 || standardWinMultiplier <= 0) {
            throw new IllegalArgumentException("Multipliers must be positive.");
        }
        this.blackjackMultiplier = blackjackMultiplier;
        this.standardWinMultiplier = standardWinMultiplier;
    }

    /**
     * Calculates the chips given back to the player: the wager plus the profit,
     * the wager alone for a push, or 0 if the hand lost.
     *
     * @param outcome the result of the hand.
     * @param wager   the chips bet on the hand.
     * @return the chips paid.
     */
    @Override
    public long getPayout(BlackjackOutcome outcome, long wager) {
        return switch (outcome) {
            case BLACKJACK -> wager + (long) Math.floor(wager * blackjackMultiplier);
            case WIN -> wager + (long) Math.floor(wager * standardWinMultiplier);
            case PUSH -> wager;
            case LOSS -> 0L;
        };
    }
}