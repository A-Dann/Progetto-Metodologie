package it.unicam.cs.mpgc.rpg129547.items;

import it.unicam.cs.mpgc.rpg129547.coreItems.GenericObject;
import it.unicam.cs.mpgc.rpg129547.interfaces.UsableItem;
import it.unicam.cs.mpgc.rpg129547.services.SurvivalManager;
import it.unicam.cs.mpgc.rpg129547.models.Player;

public class Drink extends GenericObject implements UsableItem
{
    protected final int thirstPoints;

    /**
     * @param id The unique identifier for the Drink.
     * @param name The name of the Drink.
     * @param description The description of the item.
     * @param price The price of the Drink.
     * @param thirstPoints The numerical value for thirst restoration.
     */
    public Drink(String id, String name, String description, int price, int thirstPoints) {
        super(id, name, description, price);
        if (thirstPoints <= 0)
            throw new IllegalArgumentException("Thirst points must be positive.");
        this.thirstPoints = thirstPoints;
    }

    @Override
    public void applyEffect(Player target) {
        SurvivalManager.increaseEntityThirst(target, thirstPoints);
    }
}