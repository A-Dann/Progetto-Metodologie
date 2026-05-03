package it.unicam.cs.mpgc.rpg129547.Models;

import Services.SurvivalManager;
import it.unicam.cs.mpgc.rpg129547.Interfaces.Player;

import java.util.Objects;

/**
 * Represents a consumable item.
 * When used, it reduces the player's hunger by increasing their satiety points.
 */
public class Food extends GenericObject
{
    private final int hungerPoints;

    /**
     * @param name The name of the item.
     * @param description The description of the item.
     * @param hungerPoints The numerical value for hunger restoration.
     */
    public Food(String nome, String descrizione, int hungerPoints)
    {
        super(nome, descrizione);

        // Controllo che i punti sazieta siano positivi
        if (hungerPoints <= 0) {
            throw new IllegalArgumentException("I punti sazieta devono essere positivi");
        }
        this.hungerPoints = hungerPoints;
    }

    public int getHungerPoints(){
        return this.hungerPoints;
    }


    @Override
    public void use(Player player, SurvivalManager survivalManager) {
        Objects.requireNonNull(player, "Impossibile usare l'oggetto senza un giocatore");
        Objects.requireNonNull(survivalManager, "Impossibile usare l'oggetto senza un gestore");

        // Chiamiamo il metodo specifico del gestore per la sazieta
        survivalManager.increaseEntityHunger(player, hungerPoints);
    }
}
