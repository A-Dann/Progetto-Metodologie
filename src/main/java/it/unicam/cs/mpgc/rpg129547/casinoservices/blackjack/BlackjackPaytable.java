package it.unicam.cs.mpgc.rpg129547.casinoservices.blackjack;

/**
 * Manages the payout rules and configurations for Blackjack.
 * Provides separate methods to calculate Net Profit (for UI text messages)
 * and Total Return (for updating the player's chip balance).
 */
public class BlackjackPaytable {

    /**
     * The result of a hand compared with the dealer.
     */
    public enum Outcome {
        BLACKJACK, WIN, PUSH, LOSS
    }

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
     * Calculates the profit of a hand: positive for a win, 0 for a push, negative for a loss.
     *
     * @param outcome the result of the hand.
     * @param wager   the chips bet on the hand.
     * @return the net profit.
     */
    public long getNetProfit(Outcome outcome, long wager) {
        return switch (outcome) {
            case BLACKJACK -> (long) Math.floor(wager * blackjackMultiplier);
            case WIN -> (long) Math.floor(wager * standardWinMultiplier);
            case PUSH -> 0L;
            case LOSS -> -wager;
        };
    }

    /**
     * Calculates the chips given back to the player: the wager plus the profit,
     * or 0 if the hand lost.
     *
     * @param outcome the result of the hand.
     * @param wager   the chips bet on the hand.
     * @return the total return.
     */
    public long getTotalReturn(Outcome outcome, long wager) {
        return (outcome == Outcome.LOSS) ? 0L : wager + getNetProfit(outcome, wager);
    }
}