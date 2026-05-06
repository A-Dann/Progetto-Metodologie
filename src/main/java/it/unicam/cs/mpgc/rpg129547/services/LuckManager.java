package it.unicam.cs.mpgc.rpg129547.services;

import it.unicam.cs.mpgc.rpg129547.coreItems.LuckyObject;
import it.unicam.cs.mpgc.rpg129547.models.Player;

import java.util.Random;

/**
 * This class applies luck from the player's LuckyObject to the game he is playing.
 * Evaluates whether a player possesses a lucky charm in their inventory
 * and rolls a dice to determine the quality of the luck intervention.
 */
public class LuckManager {
    private static final Random random = new Random();

    /**
     * Represents the strength of the luck intervention for the current round.
     */
    public enum LuckOutcome {
        NONE,   // Normal game, standard probabilities.
        LOW,    // Slight boost to winning chances.
        MEDIUM, // Strong boost to winning chances.
        HIGH    // Massive boost (aims for the highest payouts).
    }

    /**
     * Extracts the luckPoints from the LuckyObject inside the player's inventory.
     * @param player the player participating in the casino game.
     * @return the evaluated LuckOutcome for this game's round, NONE if the player is null or doesn't have any luckyObject.
     */
    public static LuckOutcome evaluateLuck(Player player) {
        if (player == null || ! player.hasLuckyObject()) {
            return LuckOutcome.NONE;
        }

        //Extracts the luckPoint of the LuckyObject inside the player's inventory.
        int luckPoints = player.getInventory().getEquippedLuckyObject().getLuckPoints();

        //returns the randomly chosen luckBoost that will be added to the game's round.
        return rollDice(luckPoints);
    }


    /**
     * This class randmly choses if the LuckyObject is active and how much boosts luck in the game.
     * The luckPoints are directly used as the activation percentage, capped at 90%.
     *
     * @param luckPoints the power of the equipped lucky object (1 to 100).
     * @return the determined LuckOutcome.
     */
    private static LuckOutcome rollDice(int luckPoints) {
        if (luckPoints <= 0) {
            return LuckOutcome.NONE;
        }

        // Limit the maximum luck points internally to 100
        int cappedLuck = Math.min(luckPoints, 100);

        // ====================================================================================
        // DICE ROLL 1: ACTIVATION (Probability matches the luckPoints, capped at 90%)
        // ====================================================================================

        int activationChance = Math.min(cappedLuck, 90);
        int activationRoll = random.nextInt(100) + 1;

        if (activationRoll > activationChance) {
            return LuckOutcome.NONE; // Failed to activate, play a standard round
        }

        // ====================================================================================
        // DICE ROLL 2: QUALITY (Roll 1-100 + bonus proportional to the points)
        // ====================================================================================

        int qualityRoll = random.nextInt(100) + 1;

        // The final score is half the LuckyPoints + a number from 1 to 100.
        int finalScore = qualityRoll + (cappedLuck / 2);

        // Thresholds: HIGH >= 75, MEDIUM >= 40, else LOW
        if (finalScore >= 75) {
            return LuckOutcome.HIGH;
        } else if (finalScore >= 40) {
            return LuckOutcome.MEDIUM;
        } else {
            return LuckOutcome.LOW;
        }
    }
}