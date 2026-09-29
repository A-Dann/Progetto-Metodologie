package it.unicam.cs.mpgc.rpg129547.services.inventory;

import it.unicam.cs.mpgc.rpg129547.config.PlayerConfig;
import it.unicam.cs.mpgc.rpg129547.models.items.GenericObject;
import it.unicam.cs.mpgc.rpg129547.models.items.LuckyCharm;
import it.unicam.cs.mpgc.rpg129547.models.Inventory;
import it.unicam.cs.mpgc.rpg129547.models.Player;

/**
 * This class handles the player's inventory.
 * Adds and removes Objects.
 */
public final class InventoryManager
{
    /**
     * Checks whether the player's inventory has any available slots left.
     *
     * @param player The player to check.
     * @return true if no free slots are available, false otherwise.
     */
    public static boolean isInventoryFull(Player player) {
        if(player == null)
            return true;

        return firstFreeSlot(player) == -1;
    }

    /**
     * Safety check to verify if the given index falls within legitimate array bounds.
     *
     * @param index The array index to test.
     * @return true if the index is valid, false otherwise.
     */
    public static boolean isValidIndex(int index) {
        return index >= 0 && index < PlayerConfig.INVENTORY_SLOTS;
    }

    public static boolean hasItem(Player player, GenericObject item) {
        if(player == null || item == null) {
            return false;
        }

        boolean isItemLucky = InventoryManager.isLuckyCharm(item);

        if(isItemLucky){
            return item.equals(player.getInventory().getEquippedLuckyCharm());
        }
        else{
            return getItemIndex(player, item) != -1;
        }
    }

    // =================================================================================
    // SLOTS MANAGEMENT
    // =================================================================================

    /**
     * Adds an object to the first available inventory slot.
     *
     * @param player The player receiving the object.
     * @param item The object to add.
     * @return true if the object was successfully stored, false otherwise.
     */
    public static boolean addObjectToSlot(Player player, GenericObject item) {
        // Enforce type restrictions and null safety
        if (player == null || item == null || item instanceof LuckyCharm) {
            return false;
        }

        int slot = firstFreeSlot(player);
        if (slot != -1) {
            player.getInventory().setObjectAt(slot, item);
            return true;
        }
        return false;
    }

    /**
     * Scans the inventory to find the first empty index.
     *
     * @param player The player whose inventory is scanned.
     * @return The first free index found, or -1 if the inventory is full.
     */
    public static int firstFreeSlot(Player player) {
        if (player == null) {
            return -1;
        }

        GenericObject[] inv = player.getInventory().getSlotsSnapshot();
        for (int i = 0; i < PlayerConfig.INVENTORY_SLOTS; i++) {
            if (inv[i] == null) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Removes and Item by its slot index.
     *
     * @param player    The target player.
     * @param slotIndex The index of the item to remove.
     * @return true if the item was successfully removed, false otherwise.
     */
    public static boolean removeObject(Player player, int slotIndex) {
        if (player == null || !(isValidIndex(slotIndex))) {
            return false;
        }

        Inventory inv = player.getInventory();

        if (inv.getObjectAt(slotIndex) != null) {
            inv.setObjectAt(slotIndex, null);
            return true;
        }
        return false;
    }

    /**
     * Removes an object by its instance
     *
     * @param player    The target player.
     * @param item      The item to remove.
     * @return true if the slot was successfully cleared, false otherwise.
     */
    public static boolean removeObject(Player player, GenericObject item) {
        if (player == null || item == null) {
            return false;
        }

        Inventory inv = player.getInventory();
        boolean isItemLucky = isLuckyCharm(item);

        if(isItemLucky){
            if(item.equals(player.getInventory().getEquippedLuckyCharm())) {
                removeLuckCharm(player);
                return true;
            }
        }
        else{
            int itemIndex = getItemIndex(player, item);
            if (itemIndex != -1) {
                inv.setObjectAt(itemIndex, null);
                return true;
            }
        }

        return false;
    }

    private static int getItemIndex(Player player, GenericObject item) {
        if (player == null || item == null) {
            return -1;
        }

        GenericObject[] slots = player.getInventory().getSlotsSnapshot();
        for(int i = 0; i < PlayerConfig.INVENTORY_SLOTS; i++){
            if(slots[i] != null && item.equals(slots[i])){
                return i;
            }
        }
        return -1;
    }


    // =================================================================================
    // LUCKY OBJECT MANAGEMENT
    // =================================================================================

    /**
     * Attempts to equip a lucky charm and updates the player's luck attribute.
     *
     * @param player      The target player.
     * @param luckyCharm The charm to equip.
     * @return true if successfully equipped, false if a charm is already present.
     */
    public static boolean addLuckCharm(Player player, LuckyCharm luckyCharm) {
        if(player == null || luckyCharm == null) {
            return false;
        }

        Inventory inv = player.getInventory();
        if (inv.getEquippedLuckyCharm() != null) {
            return false;
        }

        // 1. Equip the object in the inventory
        inv.setEquippedLuckyObject(luckyCharm);

        // 2. Update the player's luck attribute
        int newLuck = player.getLuck() + luckyCharm.getLuckPoints();
        player.setLuck(newLuck);

        return true;
    }

    /**
     * Removes the currently equipped lucky charm and restores the player's baseline luck.
     * * @param player The target player.
     * @return true if the charm was removed, false if the slot was already empty.
     */
    public static boolean removeLuckCharm(Player player) {
        if(player == null)
            return false;

        Inventory inv = player.getInventory();
        if (inv.getEquippedLuckyCharm() == null) {
            return false;
        }

        // 1. Deduct the charm's points from the current total luck BEFORE clearing the object
        player.setLuck(player.getLuck() - inv.getEquippedLuckyCharm().getLuckPoints());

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
        if (player == null) {
            return false;
        }

        return player.getInventory().getEquippedLuckyCharm() != null;
    }

    public static boolean isLuckyCharm(GenericObject item){
        if(item == null){
            return false;
        }

        return item instanceof LuckyCharm;
    }
}
