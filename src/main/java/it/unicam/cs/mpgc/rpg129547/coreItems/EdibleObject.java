package it.unicam.cs.mpgc.rpg129547.coreItems;

import it.unicam.cs.mpgc.rpg129547.interfaces.UsableItem;
import it.unicam.cs.mpgc.rpg129547.services.SurvivalManager;
import it.unicam.cs.mpgc.rpg129547.models.Player;

public abstract class EdibleObject extends GenericObject implements UsableItem
{
    protected final int hungerPoints;

    public EdibleObject(String name, String description, int price, int hungerPoints) {
        super(name, description, price);

        if(hungerPoints <= 0)
            throw new IllegalArgumentException("Hunger points must be positive.");
        this.hungerPoints =  hungerPoints;
    }

    @Override
    public void use(Player target) {
        SurvivalManager.increaseEntityHunger(target, hungerPoints);
    }
}