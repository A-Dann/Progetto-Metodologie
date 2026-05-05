package Services;

import it.unicam.cs.mpgc.rpg129547.Interfaces.Gambling;
import it.unicam.cs.mpgc.rpg129547.Interfaces.Survival;
import it.unicam.cs.mpgc.rpg129547.Models.Player;

/**
 * Handles currency (Chips) and luck modifications.
 */
public class GamblingManager extends CoreManager
{
    private static final int MIN_CHIPS = 0;
    private static final int MAX_CHIPS = 1000000;

    /* ---------------------------------------------------------
     * CHIPS LOGIC
     * --------------------------------------------------------- */

    /**
     * Adds the specified positive amount of chips to the entity.
     * Prevents overflow by capping the total chips at the maximum limit.
     * @param player The gambling entity receiving the chips.
     * @param amount The number of chips to add. Must be positive.
     * @return true if the transaction was successful, false otherwise.
     */
    public static boolean addChips(Player player, int amount) {
        if (amount <= 0) {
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
        if (player == null || amount <= 0) {
            return false;
        }

        int newAmount = player.getChips() - amount;

        if (notEnoughMoney(newAmount)) {
            return false;
        }

        player.setChips(newAmount);
        return true;
    }

    private static boolean exceedsMaxChips(int amount) {
        return isOverMax(amount, MAX_CHIPS);
    }

    public static boolean notEnoughMoney(int amount) {
        return isUnderMin(amount, MIN_CHIPS);
    }


    /* ---------------------------------------------------------
     * LUCK LOGIC
     * --------------------------------------------------------- */

    /**
     * Gets the total luck bonus of the entity.
     * @param player The gambling entity. Must be Not Null
     * @return The luck bonus value from the equipped lucky object, or 0 if none.
     */
    public static int getLuckBonus(Player player) {
        if(player == null) {
            return 0;
        }

        if (player.getInventory().hasLuckyObject()) {
            return player.getInventory().getEquippedLuckyObject().getLuckPoints();
        }
        return 0; // Fortuna base
    }
}