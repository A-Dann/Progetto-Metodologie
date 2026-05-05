package it.unicam.cs.mpgc.rpg129547.casinoservices;

import it.unicam.cs.mpgc.rpg129547.models.Player;

public interface PlayableGame {

    /**
     * Represents the generic outcome of any playable casino game.
     */
    public record GameResult(int multiplier, String outcomeDescription) {}

    /**
     * Starts the game for the player with a specified bet.
     */
    boolean play(Player player, int betAmount);
}