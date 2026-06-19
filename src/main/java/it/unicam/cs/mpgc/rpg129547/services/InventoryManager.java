package it.unicam.cs.mpgc.rpg129547.services;

import it.unicam.cs.mpgc.rpg129547.config.GameConfig;
import it.unicam.cs.mpgc.rpg129547.coreItems.GenericObject;
import it.unicam.cs.mpgc.rpg129547.coreItems.LuckyObject;
import it.unicam.cs.mpgc.rpg129547.models.Inventory;
import it.unicam.cs.mpgc.rpg129547.models.Player;

/**
 * This class handles the player's inventory.
 * Adds and removes Objects.
 */
public class InventoryManager
{

    /**
     * Scans the inventory to find the first empty index.
     *
     * @param player The player whose inventory is scanned.
     * @return The first free index found, or -1 if the inventory is full.
     */
    public static int firstFreeSlot(Player player) {
        Inventory inv = player.getInventory();
        for (int i = 0; i < GameConfig.INVENTORY_SLOTS; i++) {
            if (inv.getObjectAt(i) == null) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Checks whether the player's inventory has any available slots left.
     *
     * @param player The player to check.
     * @return true if no free slots are available, false otherwise.
     */
    public static boolean isInventoryFull(Player player) {
        return firstFreeSlot(player) == -1;
    }

    /**
     * Safety check to verify if the given index falls within legitimate array bounds.
     *
     * @param index The array index to test.
     * @return true if the index is valid, false otherwise.
     */
    public static boolean isValidIndex(int index) {
        return index >= 0 && index < GameConfig.INVENTORY_SLOTS;
    }

    // =================================================================================
    // SLOTS MANAGEMENT
    // =================================================================================

    /**
     * Adds an object to the first available inventory slot.
     *
     * @param player The player receiving the object.
     * @param object The object to add.
     * @return true if the object was successfully stored, false otherwise.
     */
    public static boolean addObjectToSlot(Player player, GenericObject object) {
        // Enforce type restrictions and null safety
        if (object == null || object instanceof LuckyObject) {
            return false;
        }

        int slot = firstFreeSlot(player);
        if (slot != -1) {
            player.getInventory().setObjectAt(slot, object);
            return true;
        }
        return false;    }

    /**
     * Clears an inventory slot by index if it contains an active object.
     *
     * @param player    The target player.
     * @param slotIndex The index of the slot to clear.
     * @return true if the slot was successfully cleared, false otherwise.
     */
    public static boolean removeObjectByIndex(Player player, int slotIndex) {
        Inventory inv = player.getInventory();
        if (isValidIndex(slotIndex) && inv.getObjectAt(slotIndex) != null) {
            inv.setObjectAt(slotIndex, null);
            return true;
        }
        return false;    }


    // =================================================================================
    // LUCKY OBJECT MANAGEMENT
    // =================================================================================

    /**
     * Attempts to equip a lucky charm and updates the player's luck attribute.
     *
     * @param player      The target player.
     * @param luckyObject The charm to equip.
     * @return true if successfully equipped, false if a charm is already present.
     */
    public static boolean addLuckCharm(Player player, LuckyObject luckyObject) {
        Inventory inv = player.getInventory();
        if (luckyObject == null || inv.getEquippedLuckyObject() != null) {
            return false;
        }

        // 1. Equip the object in the inventory
        inv.setEquippedLuckyObject(luckyObject);

        // 2. Update the player's luck attribute
        int newLuck = player.getLuck() + luckyObject.getLuckPoints();
        player.setLuck(newLuck);

        return true;
    }

    /**
     * Removes the currently equipped lucky charm and restores the player's baseline luck.
     * * @param player The target player.
     * @return true if the charm was removed, false if the slot was already empty.
     */
    public static boolean removeLuckCharm(Player player) {
        Inventory inv = player.getInventory();
        if (inv.getEquippedLuckyObject() == null) {
            return false;
        }

        // 1. Deduct the charm's points from the current total luck BEFORE clearing the object
        player.setLuck(player.getLuck() - inv.getEquippedLuckyObject().getLuckPoints());

        // 2. Clear the object from the inventory
        inv.setEquippedLuckyObject(null);

        return true;
    }

    /**
     * Checks if the player currently has a lucky charm equipped.
     *
     * @param player The target player.
     * @return true if equippedLuckyObject is not null, false otherwise.
     */
    public static boolean hasLuckyCharm(Player player) {
        return player.getInventory().getEquippedLuckyObject() != null;
    }
}
