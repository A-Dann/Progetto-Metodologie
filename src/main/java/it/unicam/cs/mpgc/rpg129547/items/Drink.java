package it.unicam.cs.mpgc.rpg129547.items;

import it.unicam.cs.mpgc.rpg129547.coreItems.DrinkableObject;

public class Drink extends DrinkableObject
{

    /**
     * @param name The name of the Drink.
     * @param description The description of the item.
     * @param price The price of the Drink.
     * @param thirstPoints The numerical value for hunger restoration.
     */
    public Drink(String name, String description, int price, int thirstPoints) {
        super(name, description, price, thirstPoints);
    }
}