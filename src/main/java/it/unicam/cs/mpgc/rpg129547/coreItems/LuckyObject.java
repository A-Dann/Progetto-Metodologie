package it.unicam.cs.mpgc.rpg129547.coreItems;

import it.unicam.cs.mpgc.rpg129547.models.Player;
import it.unicam.cs.mpgc.rpg129547.services.LuckManager;

/**
 * Special item that increases the player's luck.
 * Useful for improving the success rate during games.
 */
public abstract class LuckyObject extends GenericObject<LuckManager>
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
    public void use(Player target, LuckManager luckManager) {
        // TODO: Future implementation.
        // Currently, LuckyObjects are passive items equipped in the inventory
        // and do not have an active 'use' effect.
    }
}