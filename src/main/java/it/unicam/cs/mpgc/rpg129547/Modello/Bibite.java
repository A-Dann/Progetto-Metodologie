package it.unicam.cs.mpgc.rpg129547.Modello;

import Servizi.GestoreStatistiche;
import it.unicam.cs.mpgc.rpg129547.Interfacce.Giocatore;

import java.util.Objects;

public class Bibite extends OggettoGenerico
{
    private final int puntiIdratazione;

    public Bibite(String nome, String descrizione, int puntiIdratazione)
    {
        super(nome, descrizione);

        // Controllo che i punti idratazione siano positivi
        if (puntiIdratazione <= 0) {
            throw new IllegalArgumentException("I punti idratazione devono essere positivi");
        }
        this.puntiIdratazione = puntiIdratazione;
    }

    public int getPuntiIdratazione(){
        return this.puntiIdratazione;
    }

    @Override
    public void usa(Giocatore giocatore, GestoreStatistiche gestoreStatistiche) {
        Objects.requireNonNull(giocatore, "Impossibile usare l'oggetto senza un giocatore");
        Objects.requireNonNull(gestoreStatistiche, "Impossibile usare l'oggetto senza un gestore");

        // Chiamiamo il metodo specifico del gestore per l'idratazione
        gestoreStatistiche.aumentaIdratazioneGiocatore(giocatore,  puntiIdratazione);
    }
}