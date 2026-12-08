package it.unicam.cs.mpgc.rpg129547.casinoservices.casinointefaces;

/**
 * A generic Paytable interface for any casino game.
 * @param <T> The type of the outcome this paytable evaluates.
 */
public interface Paytable<T> {
    /**
     * Calculates the chips given back to the player for a wager with the given outcome.
     * The wager is included in the payout, so a lost wager pays 0.
     *
     * @param outcome the outcome of the wager.
     * @param wager   the chips bet.
     * @return the chips paid to the player (0 if lost).
     */
    long getPayout(T outcome, long wager);
}