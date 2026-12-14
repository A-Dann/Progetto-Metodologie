package it.unicam.cs.mpgc.rpg129547.casinoservices.slotmachine;

import it.unicam.cs.mpgc.rpg129547.casinoservices.core.CasinoLuckEngine;
import it.unicam.cs.mpgc.rpg129547.casinoservices.slotmachine.SlotMachine.SpinResult;
import it.unicam.cs.mpgc.rpg129547.casinoservices.slotmachine.SlotMachine.Symbols;
import it.unicam.cs.mpgc.rpg129547.services.player.LuckManager;

import java.util.Map;

/**
 * The luck of the Slot Machine: tunes the symbol weights and the reel boosts before the spin.
 */
public class SlotLuck {

    private static final int REEL_2_BOOST = 46; // Base boost to match Reel 1
    private static final int REEL_3_BOOST = 46; // Base boost to match Reel 1 & Reel 2

    private final CasinoLuckEngine luckEngine;
    private final SlotReels reels = new SlotReels();

    /**
     * @param luckEngine the engine providing the luck parameters of the Slot Machine.
     */
    public SlotLuck(CasinoLuckEngine luckEngine) {
        this.luckEngine = luckEngine;
    }

    /**
     * @param luck the player's luck outcome.
     * @return the result of the spin.
     */
    public SpinResult spin(LuckManager.LuckOutcome luck) {
        SlotLuckConfig config = luckEngine.getSlotConfig(luck);

        return reels.spin(alterWeights(config),
                REEL_2_BOOST + config.reel2BoostBonus(),
                REEL_3_BOOST + config.reel3BoostBonus());
    }

    // Shifts the weights of some symbols according to the luck.
    private Map<Symbols, Integer> alterWeights(SlotLuckConfig config) {
        Map<Symbols, Integer> weights = reels.getBaseWeights();

        weights.put(Symbols.CHERRY, weights.get(Symbols.CHERRY) + config.cherryShift());
        weights.put(Symbols.LEMON,  weights.get(Symbols.LEMON) + config.lemonShift());
        weights.put(Symbols.BAR,    weights.get(Symbols.BAR) + config.barShift());
        weights.put(Symbols.SEVEN,  weights.get(Symbols.SEVEN) + config.sevenShift());

        return weights;
    }
}