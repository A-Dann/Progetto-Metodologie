package it.unicam.cs.mpgc.rpg129547.casinoservices.slotmachine;

import it.unicam.cs.mpgc.rpg129547.casinoservices.casinointefaces.GameLuckModifier;

/**
 * Read-only configuration container holding the luck parameters
 * used specifically by the Slot Machine spin.
 *
 * @param cherryShift      the probability shift applied to the Cherry symbol.
 * @param lemonShift       the probability shift applied to the Lemon symbol.
 * @param barShift         the probability shift applied to the Bar symbol.
 * @param sevenShift       the probability shift applied to the Seven symbol.
 * @param reel2BoostBonus  the additional percentage boost applied to Reel 2 matching Reel 1.
 * @param reel3BoostBonus  the additional percentage boost applied to Reel 3 matching Reel 1 & 2.
 */
public record SlotLuckConfig(
        int cherryShift,
        int lemonShift,
        int barShift,
        int sevenShift,
        int reel2BoostBonus,
        int reel3BoostBonus
) implements GameLuckModifier {}