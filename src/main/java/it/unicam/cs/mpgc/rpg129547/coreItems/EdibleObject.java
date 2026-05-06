package it.unicam.cs.mpgc.rpg129547.coreItems;

import it.unicam.cs.mpgc.rpg129547.services.SurvivalManager;
import it.unicam.cs.mpgc.rpg129547.models.Player;

public abstract class EdibleObject extends GenericObject<SurvivalManager> {
    protected final int hungerPoints;

    public EdibleObject(String name, String description, int price, int amountOfPoints) {
        super(name, description, price);

        if(amountOfPoints <= 0)
            throw new IllegalArgumentException("Amount must be positive");
        this.hungerPoints =  amountOfPoints;
    }

    @Override
    public void use(Player target, SurvivalManager manager) {
        SurvivalManager.increaseEntityHunger(target, hungerPoints);
    }
}