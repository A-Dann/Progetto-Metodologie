package it.unicam.cs.mpgc.rpg129547.Items;

import Services.SurvivalManager;
import it.unicam.cs.mpgc.rpg129547.Models.Gambler; // Usa Gambler come target come abbiamo deciso nella classe base
import it.unicam.cs.mpgc.rpg129547.CoreItems.GenericObject;

import java.util.Objects;

/**
 * Represents a consumable item.
 * When used, it reduces the player's hunger by increasing their satiety points.
 */
public class Food extends GenericObject<SurvivalManager>
{
    private final int hungerPoints;

    /**
     * @param name The name of the item.
     * @param description The description of the item.
     * @param hungerPoints The numerical value for hunger restoration.
     */
    public Food(String name, String description, int hungerPoints)
    {
        super(name, description);

        // Ensures that hunger points are positive.
        if (hungerPoints <= 0) {
            throw new IllegalArgumentException("Hunger points must be positive.");
        }
        this.hungerPoints = hungerPoints;
    }

    public int getHungerPoints(){
        return this.hungerPoints;
    }

    @Override
    public void use(Gambler target, SurvivalManager survivalManager) {
        Objects.requireNonNull(target, "Impossibile usare l'oggetto senza un giocatore");
        Objects.requireNonNull(survivalManager, "Impossibile usare l'oggetto senza un gestore");

        // Chiamiamo il metodo specifico del gestore per la sazietà
        // Nota: Assicurati che Gambler implementi l'interfaccia necessaria per la fame
        survivalManager.increaseEntityHunger(target, hungerPoints);
    }
}