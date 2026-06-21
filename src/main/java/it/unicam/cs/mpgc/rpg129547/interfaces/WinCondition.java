package it.unicam.cs.mpgc.rpg129547.interfaces;

import it.unicam.cs.mpgc.rpg129547.models.Player;

/**
 * Defines a strategy for checking game victory conditions.
 * Implementations specify the exact requirements a player must meet to win.
 */
public interface WinCondition
{
    /**
     * @param player The current player.
     * @return true if the player meets all requirements for this specific victory.
     */
    boolean isSatisfied(Player player);

    /**
     * @return A message explaining why the victory failed.
     */
    String getFailureMessage();
}
