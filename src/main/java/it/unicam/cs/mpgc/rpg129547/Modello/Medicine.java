package it.unicam.cs.mpgc.rpg129547.Modello;

import Servizi.GestoreSalute;
import Servizi.GestoreStatistiche;
import it.unicam.cs.mpgc.rpg129547.Interfacce.Giocatore;

import java.util.Objects;

public class Medicine extends OggettoGenerico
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
    public void usa(Giocatore giocatore, GestoreSalute gestoreSalute) {
        Objects.requireNonNull(giocatore, "Impossibile usare l'oggetto senza un giocatore");
        Objects.requireNonNull(gestoreStatistiche, "Impossibile usare l'oggetto senza un gestore");

        // Chiamiamo il metodo specifico del gestore per la salute
        gestoreStatistiche.aumentaSalute(giocatore, puntiSalute);
    }
}