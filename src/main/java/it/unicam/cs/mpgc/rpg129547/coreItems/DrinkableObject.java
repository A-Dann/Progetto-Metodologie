package it.unicam.cs.mpgc.rpg129547.coreItems;

import it.unicam.cs.mpgc.rpg129547.interfaces.UsableItem;
import it.unicam.cs.mpgc.rpg129547.services.SurvivalManager;
import it.unicam.cs.mpgc.rpg129547.models.Player;

public abstract class DrinkableObject extends GenericObject implements UsableItem
{
    protected final int thirstPoints;

    public DrinkableObject(String name, String description, int price, int thirstPoints) {
        super(name, description, price);

        if (thirstPoints <= 0)
            throw new IllegalArgumentException("Thirst points must be positive.");
        this.thirstPoints = thirstPoints;
    }

    @Override
    public void use(Player target) {
        SurvivalManager.increaseEntityThirst(target, thirstPoints);
    }
}