package it.unicam.cs.mpgc.rpg129547.Items;

import it.unicam.cs.mpgc.rpg129547.CoreItems.EdibleObject;

/**
 * Represents a consumable item.
 * When used, it reduces the player's hunger by increasing their satiety points.
 */
public class Food extends EdibleObject
{

    /**
     * @param name The name of the Food.
     * @param description The description of the item.
     * @param price The price of the Food.
     * @param hungerPoints The numerical value for hunger restoration.
     */
    public Food(String name, String description, int price, int hungerPoints) {
        super(name, description, price, hungerPoints);
    }
}