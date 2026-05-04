package it.unicam.cs.mpgc.rpg129547.Items;

import it.unicam.cs.mpgc.rpg129547.CoreItems.HealingObject;

public class Medicine extends HealingObject
{

    /**
     * @param name The name of the Medicine.
     * @param description The description of the item.
     * @param price The price of the Medicine.
     * @param healthPoints The numerical value for hunger restoration.
     */
    public Medicine(String name, String description, int price, int healthPoints)
    {
        super(name, description, price, healthPoints);
    }
}