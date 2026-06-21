package it.unicam.cs.mpgc.rpg129547.items;

import it.unicam.cs.mpgc.rpg129547.coreItems.GenericObject;

/**
 * Represents a lucky charm.
 * When equipped, passively boosts the player's luck based on its luck points.
 */
public class LuckyCharm extends GenericObject
{
    private final int luckPoints;

    /**
     * @param id          The id of the LuckyCharm
     * @param name        The name of the LuckyCharm.
     * @param description The description of the item.
     * @param price       The price of the LuckyCharm.
     * @param luckPoints  The value of luckPoints.
     */
    public LuckyCharm(String id, String name, String description, int price, int luckPoints) {
        super(id, name, description, price);
        this.luckPoints = luckPoints;
    }

    public int getLuckPoints() {
        return luckPoints;
    }
}
