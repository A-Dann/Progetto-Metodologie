package it.unicam.cs.mpgc.rpg129547.Modello;

import Servizi.GestoreStatistiche;
import it.unicam.cs.mpgc.rpg129547.Interfacce.Giocatore;

import java.util.Objects;

/**
 * Oggetto speciale che aumenta la fortuna del giocatore.
 * Utile per avere più successo nelle scommesse.
 */
public class Portafortuna extends OggettoGenerico {
    private final int bonusFortuna;

    public Portafortuna(String nome, String descrizione, int bonusFortuna)
    {
        super(nome, descrizione);

        // Controllo che il bonus fortuna siano positivi
        if (bonusFortuna <= 0) {
            throw new IllegalArgumentException("Il bonus fortuna dev'essere positivo");
        }
        this.bonusFortuna = bonusFortuna;
    }

    public int getBonusFortuna() { return bonusFortuna; }

    @Override
    public void usa(Giocatore giocatore, GestoreStatistiche gestoreStatistiche) {
        Objects.requireNonNull(giocatore, "Impossibile usare l'oggetto senza un giocatore");
        Objects.requireNonNull(gestoreStatistiche, "Impossibile usare l'oggetto senza un gestore");

        // Chiamiamo il metodo specifico del gestore per la fortuna
        gestoreStatistiche.aumentaFortuna(giocatore, bonusFortuna);
    }
}