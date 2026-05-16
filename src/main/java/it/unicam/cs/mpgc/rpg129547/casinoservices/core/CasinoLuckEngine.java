package it.unicam.cs.mpgc.rpg129547.casinoservices.core;

import it.unicam.cs.mpgc.rpg129547.casinoservices.blackjack.BlackjackLuckConfig;
import it.unicam.cs.mpgc.rpg129547.casinoservices.roulette.RouletteLuckConfig;
import it.unicam.cs.mpgc.rpg129547.casinoservices.slotmachine.SlotLuckConfig;
import it.unicam.cs.mpgc.rpg129547.services.LuckManager;

/**
 * Central engine that manages every game luck configurations.
 * All balancing parameters for every casino game are declared and managed here.
 */
public class CasinoLuckEngine {
    /**
     * Generates and returns the custom luck parameters calibrated for the Slot Machine.
     * Maps the probability shifts for symbols and sets the performance boosts for the next reels
     * based on the player's luck tier.
     *
     * @param luck the player's current luck outcome.
     * @return a SlotLuckConfig containing the probability shifts and reel boosts.
     */
    public SlotLuckConfig getSlotConfig(LuckManager.LuckOutcome luck) {
        return switch (luck) {
            case HIGH   -> new SlotLuckConfig(-8, -8, 6, 10, 24, 24);
            case MEDIUM -> new SlotLuckConfig(-4, -4, 3, 5, 14, 14);
            case LOW    -> new SlotLuckConfig(-2, -2, 2, 2, 6, 6);
            case NONE   -> new SlotLuckConfig(0, 0, 0, 0, 0, 0);
        };
    }

    /**
     * Generates and returns the custom luck parameters calibrated for the Roulette.
     * Centralizes the croupier's intervention chances and sets the probability (precision)
     * for single number bets and group bets to occur.
     *
     * @param luck the player's current luck outcome.
     * @return a RouletteLuckConfig containing the parameters for the wheel spin.
     */
    public RouletteLuckConfig getRouletteConfig(LuckManager.LuckOutcome luck) {
        return switch (luck) {
            case HIGH   -> new RouletteLuckConfig(50, 20, 50);
            case MEDIUM -> new RouletteLuckConfig(45, 15, 45);
            case LOW    -> new RouletteLuckConfig(40, 10, 40);
            case NONE   -> new RouletteLuckConfig(0, 0, 0);
        };
    }

    /**
     * Generates and returns the custom luck parameters calibrated for Blackjack.
     * Centralizes the activation probabilities and maps the specific gap thresholds
     * below which each luck tier becomes deactivated.
     *
     * @param luck the player's current luck outcome determined by the system.
     * @return a BlackjackLuckConfig containing the calibrated parameters for the card dealer.
     */
    public BlackjackLuckConfig getBlackjackConfig(LuckManager.LuckOutcome luck) {
        int LOW_DEACTIVATION_GAP = 2;
        int MEDIUM_DEACTIVATION_GAP = 1;
        int HIGH_DEACTIVATION_GAP = 0;
        int activationChance;

        switch (luck) {
            case HIGH   -> activationChance = 60;
            case MEDIUM -> activationChance = 65;
            case LOW    -> activationChance = 75;
            case NONE   -> activationChance = 0;
            default -> throw new IllegalStateException("Unexpected luck value: " + luck);
        };

        return new BlackjackLuckConfig(
                    activationChance,
                   LOW_DEACTIVATION_GAP,
                MEDIUM_DEACTIVATION_GAP,
                   HIGH_DEACTIVATION_GAP );
    }
}