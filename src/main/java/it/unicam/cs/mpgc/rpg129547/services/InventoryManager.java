package it.unicam.cs.mpgc.rpg129547.services;

import it.unicam.cs.mpgc.rpg129547.coreItems.GenericObject;
import it.unicam.cs.mpgc.rpg129547.coreItems.LuckyObject;
import it.unicam.cs.mpgc.rpg129547.models.Player;

/**
 * This class handles the player's inventory.
 * Adds and removes Objects.
 */
public class InventoryManager
{
    // =================================================================================
    // SLOTS MANAGEMENT
    // =================================================================================

    /**
     * Adds an object to the first available inventory slot.
     * @param player The player receiving the object.
     * @param object The object to add.
     * @return true if added successfully, false if no slots are available, the object is null or a lucky object.
     */
    public static boolean addObjectToSlot(Player player, GenericObject object) {
        return player.getInventory().addToFirstFreeSlot(object);
    }

    /**
     * Removes an object from the inventory at a specific position.
     * @param player The player whose inventory will be modified.
     * @param slotIndex The index of the slot to clear.
     * @return true if the slot was cleared, false otherwise.
     */
    public static boolean removeObjectByIndex(Player player, int slotIndex) {
        return player.getInventory().removeObject(slotIndex);
    }


    // =================================================================================
    // LUCKY OBJECT MANAGEMENT
    // =================================================================================

    /**
     * Attempts to equip a lucky charm to the player's dedicated slot.
     * @param player The player equipping the charm.
     * @param luckyObject The charm to equip.
     * @return true if successfully equipped, false if the slot was already occupied or the object wasn't a lucky charm.
     */
    public static boolean addLuckCharm(Player player, LuckyObject luckyObject) {
        return player.getInventory().addLuckCharm(luckyObject);
    }

    /**
     * Removes the current lucky object from the player's dedicated slot.
     * @param player The player to unequip.
     * @return true if the charm was removed, false if the slot was already empty.
     */
    public static boolean removeLuckCharm(Player player) {
        return player.getInventory().removeLuckyObject();
    }
}
