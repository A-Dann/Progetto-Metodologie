package it.unicam.cs.mpgc.rpg129547.Items;

import it.unicam.cs.mpgc.rpg129547.CoreItems.GenericObject;
import Services.SurvivalManager;
import it.unicam.cs.mpgc.rpg129547.Models.Gambler;

public class Drinks extends GenericObject<SurvivalManager> {
    private final int thirstPoints;

    public Drinks(String name, String description, int thirstPoints) {
        super(name, description);

        if (thirstPoints <= 0) {
            throw new IllegalArgumentException("Thirst points must be positive.");
        }
        this.thirstPoints = thirstPoints;
    }

    @Override
    public void use(Gambler target, SurvivalManager manager) {
        // Funziona perfettamente perché Gambler implementerà Survival
        // e SurvivalManager sa come gestire un oggetto Survival.
        manager.increaseEntityThirst(target, thirstPoints);
    }

    public int getThirstPoints() {
        return thirstPoints;
    }
}