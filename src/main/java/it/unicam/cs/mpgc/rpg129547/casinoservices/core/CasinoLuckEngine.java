package it.unicam.cs.mpgc.rpg129547.casinoservices.core;

import it.unicam.cs.mpgc.rpg129547.casinoservices.roulette.RouletteLuckConfig;
import it.unicam.cs.mpgc.rpg129547.casinoservices.slotmachine.SlotLuckConfig;
import it.unicam.cs.mpgc.rpg129547.services.LuckManager;

/**
 * Central engine that manages every game luck configurations.
 * All balancing parameters for every casino game are declared and managed here.
 */
public class CasinoLuckEngine {

    /**
     * Generates and returns the custom luck parameters calibrated for the Roulette.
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
     * Generates and returns the custom luck parameters calibrated for the Slot Machine.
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
}