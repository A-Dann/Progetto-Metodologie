package it.unicam.cs.mpgc.rpg129547.coreItems;

import it.unicam.cs.mpgc.rpg129547.services.SurvivalManager;
import it.unicam.cs.mpgc.rpg129547.models.Player;

public abstract class DrinkableObject extends GenericObject<SurvivalManager> {
    protected final int thirstPoints;

    public DrinkableObject(String name, String description, int price, int amountOfPoints) {
        super(name, description, price);

        if(amountOfPoints <= 0)
            throw new IllegalArgumentException("Amount must be positive");
        this.thirstPoints =  amountOfPoints;
    }

    @Override
    public void use(Player target, SurvivalManager manager) {
        SurvivalManager.increaseEntityThirst(target, thirstPoints);
    }
}