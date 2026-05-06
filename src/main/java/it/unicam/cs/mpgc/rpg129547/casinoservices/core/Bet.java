package it.unicam.cs.mpgc.rpg129547.casinoservices.core;

import java.util.Objects;

/**
 * Represents a generic bet placed on any casino game.
 *
 * @param <T> the type of betting option (Roulette.BetType, Blackjack.HandOption, etc).
 */
public class Bet<T> {

    private final T gameType;
    private final int chipsPlaced;

    /**
     * Creates a generic bet.
     *
     * @param gameType      the specific option or area being bet on.
     * @param chipsPlaced the amount of chips wagered (must be positive).
     * @throws IllegalArgumentException if chips are less than or equal to zero.
     */
    public Bet(T gameType, int chipsPlaced) {
        if (chipsPlaced <= 0) {
            throw new IllegalArgumentException("Bet amount must be greater than zero!");
        }

        this.gameType = Objects.requireNonNull(gameType, "Game type cannot be null!");
        this.chipsPlaced = chipsPlaced;
    }

    public T getGameType() {
        return gameType;
    }

    public int chipsPlaced() {
        return chipsPlaced;
    }
}