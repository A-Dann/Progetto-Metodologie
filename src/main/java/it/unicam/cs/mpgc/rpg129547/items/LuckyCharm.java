package it.unicam.cs.mpgc.rpg129547.items;

import it.unicam.cs.mpgc.rpg129547.coreItems.LuckyObject;

public class LuckyCharm extends LuckyObject
{

    /**
     * @param name The name of the LuckyCharm.
     * @param description The description of the item.
     * @param price The price of the LuckyCharm.
     * @param luckPoints The numerical value for hunger restoration.
     */
    public LuckyCharm(String name, String description, int price, int luckPoints) {
        super(name, description, price, luckPoints);
    }
}
