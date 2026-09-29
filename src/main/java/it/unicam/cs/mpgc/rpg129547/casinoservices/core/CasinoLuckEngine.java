package it.unicam.cs.mpgc.rpg129547.casinoservices.core;

// Static import to get GameConfig constants
import static it.unicam.cs.mpgc.rpg129547.config.CasinoBalancingConfig.*;

import it.unicam.cs.mpgc.rpg129547.casinoservices.blackjack.BlackjackLuckConfig;
import it.unicam.cs.mpgc.rpg129547.casinoservices.roulette.RouletteLuckConfig;
import it.unicam.cs.mpgc.rpg129547.casinoservices.slotmachine.SlotLuckConfig;
import it.unicam.cs.mpgc.rpg129547.services.player.LuckManager;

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
            case LOW    -> new SlotLuckConfig(SLOT_LOW_CHERRY, SLOT_LOW_LEMON, SLOT_LOW_BAR, SLOT_LOW_SEVEN, SLOT_LOW_REEL2_BOOST, SLOT_LOW_REEL3_BOOST);
            case MEDIUM -> new SlotLuckConfig(SLOT_MED_CHERRY, SLOT_MED_LEMON, SLOT_MED_BAR, SLOT_MED_SEVEN, SLOT_MED_REEL2_BOOST, SLOT_MED_REEL3_BOOST);
            case HIGH   -> new SlotLuckConfig(SLOT_HIGH_CHERRY, SLOT_HIGH_LEMON, SLOT_HIGH_BAR, SLOT_HIGH_SEVEN, SLOT_HIGH_REEL2_BOOST, SLOT_HIGH_REEL3_BOOST);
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
            case LOW    -> new RouletteLuckConfig(ROULETTE_LOW_INTENTION_CHANCE, ROULETTE_LOW_SINGLE_BET_CHANCE, ROULETTE_LOW_GROUP_BET_CHANCE);
            case MEDIUM -> new RouletteLuckConfig(ROULETTE_MED_INTENTION_CHANCE, ROULETTE_MED_SINGLE_BET_CHANCE, ROULETTE_MED_GROUP_BET_CHANCE);
            case HIGH   -> new RouletteLuckConfig(ROULETTE_HIGH_INTENTION_CHANCE, ROULETTE_HIGH_SINGLE_BET_CHANCE, ROULETTE_HIGH_GROUP_BET_CHANCE);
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
        int activationChance;

        switch (luck) {
            case LOW    -> activationChance = BJ_LOW_CHANCE;
            case MEDIUM -> activationChance = BJ_MED_CHANCE;
            case HIGH   -> activationChance = BJ_HIGH_CHANCE;
            case NONE   -> activationChance = 0;
            default -> throw new IllegalStateException("Unexpected luck value: " + luck);
        }

        return new BlackjackLuckConfig(
                activationChance,
                BJ_LOW_DEACTIVATE_GAP,
                BJ_MED_DEACTIVATE_GAP,
                BJ_HIGH_DEACTIVATE_GAP );
    }
}