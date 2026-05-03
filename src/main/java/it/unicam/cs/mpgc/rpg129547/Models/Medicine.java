package it.unicam.cs.mpgc.rpg129547.Models;

import Services.HealthManager;
import it.unicam.cs.mpgc.rpg129547.Interfaces.Player;

import java.util.Objects;

public class Medicine extends GenericObject
{
    private final int puntiSalute;

    public Medicine(String nome, String descrizione, int puntiSalute)
    {
        super(nome, descrizione);

        // Controllo che i punti salute siano positivi
        if (puntiSalute <= 0) {
            throw new IllegalArgumentException("I punti salute devono essere positivi");
        }
        this.puntiSalute = puntiSalute;
    }

    public int getPuntiSalute(){
        return this.puntiSalute;
    }

    @Override
    public void use(Player player, HealthManager healthManager) {
        Objects.requireNonNull(player, "Impossibile usare l'oggetto senza un giocatore");
        Objects.requireNonNull(gestoreStatistiche, "Impossibile usare l'oggetto senza un gestore");

        // Chiamiamo il metodo specifico del gestore per la salute
        gestoreStatistiche.aumentaSalute(player, puntiSalute);
    }
}