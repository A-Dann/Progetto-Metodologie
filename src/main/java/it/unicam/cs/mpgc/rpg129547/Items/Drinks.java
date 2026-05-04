package it.unicam.cs.mpgc.rpg129547.Items;

import it.unicam.cs.mpgc.rpg129547.CoreItems.DrinkableObject;

public class Drinks extends DrinkableObject
{

    /**
     * @param name The name of the Drink.
     * @param description The description of the item.
     * @param price The price of the Drink.
     * @param thirstPoints The numerical value for hunger restoration.
     */
    public Drinks(String name, String description, int price,int thirstPoints) {
        super(name, description, price, thirstPoints);
    }
}