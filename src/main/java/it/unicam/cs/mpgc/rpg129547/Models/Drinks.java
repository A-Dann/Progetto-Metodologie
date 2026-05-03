package it.unicam.cs.mpgc.rpg129547.Models;

import Services.SurvivalManager;
import it.unicam.cs.mpgc.rpg129547.Interfaces.Player;

import java.util.Objects;

public class Drinks extends GenericObject
{
    private final int thirstPoints;

    public Drinks(String nome, String descrizione, int thirstPoints)
    {
        super(nome, descrizione);

        // Controllo che i punti idratazione siano positivi
        if (thirstPoints <= 0) {
            throw new IllegalArgumentException("I punti idratazione devono essere positivi");
        }
        this.thirstPoints = thirstPoints;
    }

    public int getThirstPoints(){
        return this.thirstPoints;
    }

    @Override
    public void use(Player player, SurvivalManager survivalManager) {
        Objects.requireNonNull(player, "Impossibile usare l'oggetto senza un giocatore");
        Objects.requireNonNull(survivalManager, "Impossibile usare l'oggetto senza un gestore");

        // Chiamiamo il metodo specifico del gestore per l'idratazione
        survivalManager.increaseEntityThirst(player, thirstPoints);
    }
}