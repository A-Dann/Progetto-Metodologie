package it.unicam.cs.mpgc.rpg129547.Models;

import Services.SurvivalManager;
import it.unicam.cs.mpgc.rpg129547.Interfaces.Player;

import java.util.Objects;

public class VictoryObject extends GenericObject
{
    public VictoryObject(String nome, String descrizione)
    {
        super(nome, descrizione);
    }


    @Override
    public void use(Player player, SurvivalManager survivalManager) {
        Objects.requireNonNull(player, "Impossibile usare l'oggetto senza un giocatore");
        Objects.requireNonNull(survivalManager, "Impossibile usare l'oggetto senza un gestore");
    }
}