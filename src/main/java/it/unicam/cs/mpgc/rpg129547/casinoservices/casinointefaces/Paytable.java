package it.unicam.cs.mpgc.rpg129547.casinoservices.casinointefaces;

/**
 * A generic Paytable interface for any casino game.
 * @param <T> The type of the game result this paytable evaluates.
 */
public interface Paytable<T> {
    /**
     * Evaluates the game outcome and returns the corresponding winning multiplier.
     * @param outcome The outcome of the game round.
     * @return the winning multiplier (0 if lost).
     */
    int getMultiplier   (T outcome);
}