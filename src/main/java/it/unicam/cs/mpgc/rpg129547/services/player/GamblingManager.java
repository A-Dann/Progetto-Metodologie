package it.unicam.cs.mpgc.rpg129547.services.player;

import it.unicam.cs.mpgc.rpg129547.models.Player;
import static it.unicam.cs.mpgc.rpg129547.config.PlayerConfig.*;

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
    public static void setChips(Player player, long amount) {
        if(amount >= MAX_VALUE) {
            player.setChips(MAX_VALUE);
        }
        else if (notEnoughMoney(amount)) {
            player.setChips(MIN_CHIPS);
        } else {
            player.setChips(amount);
        }

        if(player.getChips() >= RICH_AMOUNT_NEEDED) {
            player.addState("ULTRA_RICH");
        }
        else
            player.removeState("ULTRA_RICH");
    }

    /**
     * Adds the specified positive amount of chips to the entity.
     * Prevents overflow by capping the total chips at the maximum limit.
     * @param player      The gambling entity receiving the chips.
     * @param amountToAdd The number of chips to add. Must be positive.
     * @return true if the transaction was successful, false otherwise.
     */
    public static boolean addChips(Player player, long amountToAdd) {
        if (player == null || amountToAdd <= 0) {
            return false;
        }

        long playerChips = player.getChips();
        long newAmount;

        // Overflow check: if PlayerChips + amountToAdd > MAX_VALUE.
        if (MAX_VALUE - amountToAdd < playerChips) {
            newAmount = MAX_VALUE;
        } else {
            newAmount = playerChips + amountToAdd;
        }

        setChips(player, newAmount);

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
    public static boolean removeChips(Player player, long amount) {
        if (player == null || amount <= 0 || player.getChips() < amount) {
            return false;
        }

        setChips(player, player.getChips() - amount);

        return true;
    }

    public static boolean notEnoughMoney(long amount) {
        return amount <= MIN_CHIPS;
    }
}