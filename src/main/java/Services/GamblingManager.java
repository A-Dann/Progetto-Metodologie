package Services;

import it.unicam.cs.mpgc.rpg129547.Interfaces.Gambling;
import it.unicam.cs.mpgc.rpg129547.Interfaces.Survival;

/**
 * Handles currency (Chips) and luck modifications.
 */
public class GamblingManager extends CoreManager
{
    private static final int MIN_CHIPS = 0;
    private static final int MAX_CHIPS = 9999;

    /* ---------------------------------------------------------
     * CHIPS LOGIC
     * --------------------------------------------------------- */

    /**
     * @return true if the transaction was successful.
     */
    public boolean addChips(Gambling entity, int amount) {
        if (amount <= 0) {
            return false;
        }

        int newAmount = entity.getChips() + amount;

        if(exceedsMaxChips(newAmount)) {
            entity.setChips(MAX_CHIPS);
        } else {
            entity.setChips(newAmount);
        }

        return true;
    }

    /**
     * @return true if the transaction was successful.
     */
    public static boolean removeChips(Gambling entity, int amount) {
        int newAmount = entity.getChips() - amount;

        if (notEnoughMoney(newAmount)) {
            return false;
        }

        entity.setChips(newAmount);
        return true;
    }

    private static boolean exceedsMaxChips(int amount) {
        return isOverMax(amount, MAX_CHIPS);
    }

    public static boolean notEnoughMoney(int amount) {
        return isUnderMin(amount, MIN_CHIPS);
    }


    /* ---------------------------------------------------------
     * LUCK LOGIC (Modifying odds)
     * --------------------------------------------------------- */

    public static boolean hasLuckCharm() {
        return true;
    }
}