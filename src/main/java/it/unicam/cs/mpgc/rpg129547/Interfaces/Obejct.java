package it.unicam.cs.mpgc.rpg129547.Interfaces;

import Services.HealthManager;

/**
 * Represents a generic usable item in the game.
 * Anything that can be stored in the inventory must implement this interface.
 */
public interface Obejct
{
    String getName();
    String getDescription();

    /**
     * Executes the item's effect on the player.
     * @param player The player using the item.
     * @param manager The service that applies the changes to the statistics or state.
     */
    void use(Player player, HealthManager healthManager);
}
