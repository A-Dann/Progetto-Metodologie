package it.unicam.cs.mpgc.rpg129547.coreItems;

import it.unicam.cs.mpgc.rpg129547.services.HealthManager;
import it.unicam.cs.mpgc.rpg129547.models.Player;

public abstract class HealingObject extends GenericObject<HealthManager> {
    protected final int healthPoints;

    public HealingObject(String name, String description, int price, int healthPoints) {
        super(name, description, price);

        if(healthPoints <= 0)
            throw new IllegalArgumentException("healthPoints must be positive");
        this.healthPoints = healthPoints;
    }

    @Override
    public void use(Player target, HealthManager manager) {
        HealthManager.increaseHealth(target, healthPoints);
    }
}
