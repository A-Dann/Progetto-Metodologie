package it.unicam.cs.mpgc.rpg129547.coreItems;

import it.unicam.cs.mpgc.rpg129547.services.GamblingManager;
import it.unicam.cs.mpgc.rpg129547.models.Player;

/**
 * Special item that increases the player's luck.
 * Useful for improving the success rate during games.
 */
public abstract class LuckyObject extends GenericObject<GamblingManager>
{
    private final int luckPoints;

    public LuckyObject(String name, String description, int price, int luckPoints) {
        super(name, description, price);

        if (luckPoints <= 0)
        {
            throw new IllegalArgumentException("Luck points must be positive.");
        }
        this.luckPoints = luckPoints;
    }

    public int getLuckPoints() {
        return luckPoints;
    }

    @Override
    public void use(Player target, GamblingManager gamblingManager) {
        //da implementare
        GamblingManager.activateDoubleLuck(this.luckPoints);
    }
}