package it.unicam.cs.mpgc.rpg129547.casinoservices.blackjack;

import it.unicam.cs.mpgc.rpg129547.casinoservices.casinointefaces.GameLuckModifier;

/**
 * Configuration container holding the luck parameters and gap deactivation thresholds
 * for Blackjack, managed centrally by the CasinoLuckEngine.
 *
 * @param activationChance       the percentage chance the luck activates.
 * @param lowDeactivationGap     the gap threshold below which LOW tier deactivates.
 * @param mediumDeactivationGap  the gap threshold below which MEDIUM tier deactivates.
 * @param highDeactivationGap    the gap threshold below which HIGH tier deactivates (usually 0).
 */
public record BlackjackLuckConfig(
        int activationChance,
        int lowDeactivationGap,
        int mediumDeactivationGap,
        int highDeactivationGap
    ) implements GameLuckModifier {}