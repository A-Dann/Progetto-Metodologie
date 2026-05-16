package it.unicam.cs.mpgc.rpg129547.casinoservices.roulette;

import it.unicam.cs.mpgc.rpg129547.casinoservices.casinointefaces.GameLuckModifier;

/**
 * Read-only configuration container holding the luck parameters
 * used specifically by the Roulette wheel spin.
 *
 * @param interventionChance    the percentage chance the croupier attempts to intervene (Filter 1).
 * @param singleNumberPrecision the croupier's accuracy on single number bets (Filter 2).
 * @param otherBetsPrecision    the croupier's accuracy on all other group bets (Filter 2).
 */
public record RouletteLuckConfig(
        int interventionChance,
        int singleNumberPrecision,
        int otherBetsPrecision
) implements GameLuckModifier {}