package it.unicam.cs.mpgc.rpg129547.Items;

import Services.HealthManager;
import it.unicam.cs.mpgc.rpg129547.Models.Gambler; // Coerenza con GenericObject
import it.unicam.cs.mpgc.rpg129547.CoreItems.GenericObject;

import java.util.Objects;

public class Medicine extends GenericObject<HealthManager> // 1. Specifica il manager qui!
{
    private final int healthPoints;

    public Medicine(String name, String description, int healthPoints)
    {
        super(name, description);

        if (healthPoints <= 0) {
            throw new IllegalArgumentException("Health points must be positive.");
        }
        this.healthPoints = healthPoints;
    }

    public int getHealthPoints(){
        return this.healthPoints;
    }

    @Override
    // 2. Il primo parametro deve essere Gambler (come nella tua classe base)
    // 3. Il secondo deve essere HealthManager
    public void use(Gambler target, HealthManager healthManager) {
        Objects.requireNonNull(target, "Impossibile usare l'oggetto senza un giocatore");
        Objects.requireNonNull(healthManager, "Impossibile usare l'oggetto senza un gestore");

        healthManager.increaseHealth(target, healthPoints);
    }
}