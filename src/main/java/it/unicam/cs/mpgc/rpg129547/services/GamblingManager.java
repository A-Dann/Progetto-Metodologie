package it.unicam.cs.mpgc.rpg129547.services;

import it.unicam.cs.mpgc.rpg129547.models.Player;
import static it.unicam.cs.mpgc.rpg129547.config.GameConfig.*;

/**
 * Handles currency (Chips) and luck modifications.
 */
public class GamblingManager
{
    /* ---------------------------------------------------------
     * CHIPS LOGIC
     * --------------------------------------------------------- */

    /**
     * Safely sets the player's chips, enforcing game boundaries.
     * @param player The player whose chips are being set.
     * @param amount The chips amount to apply.
     */
    public static void setChips(Player player, int amount) {
        if (exceedsMaxChips(amount)) {
            player.setChips(MAX_CHIPS);
        } else if (notEnoughMoney(amount)) {
            player.setChips(MIN_CHIPS);
        } else {
            player.setChips(amount);
        }
    }

    /**
     * Adds the specified positive amount of chips to the entity.
     * Prevents overflow by capping the total chips at the maximum limit.
     * @param player The gambling entity receiving the chips.
     * @param amount The number of chips to add. Must be positive.
     * @return true if the transaction was successful, false otherwise.
     */
    public static boolean addChips(Player player, int amount) {
        if (player == null || amount <= 0) {
            return false;
        }

        int newAmount = player.getChips() + amount;

        if(exceedsMaxChips(newAmount)) {
            player.setChips(MAX_CHIPS);
        } else {
            player.setChips(newAmount);
        }

        return true;
    }

    /**
     * Removes a specified positive amount of chips from the entity.
     * Verifies that the amount is positive and that the entity has
     * sufficient chips before performing the subtraction.
     * @param player The gambling entity losing the chips.
     * @param amount The number of chips to remove. Must be positive.
     * @return true if the chips were successfully removed, false otherwise.
     */
    public static boolean removeChips(Player player, int amount) {
        if (player == null || amount <= 0 || player.getChips() < amount) {
            return false;
        }

        player.setChips(player.getChips() - amount);
        return true;
    }

    private static boolean exceedsMaxChips(int amount) {
        return CoreManager.isOverMax(amount, MAX_CHIPS);
    }

    public static boolean notEnoughMoney(int amount) {
        return CoreManager.isUnderMin(amount, MIN_CHIPS);
    }
}