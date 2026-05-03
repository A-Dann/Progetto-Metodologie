package it.unicam.cs.mpgc.rpg129547.Modello;

import Servizi.GestoreStatistiche;
import it.unicam.cs.mpgc.rpg129547.Interfacce.Giocatore;

import java.util.Objects;

/**
 * Rappresenta un oggetto consumabile.
 * Quando utilizzato, riduce la fame del giocatore aumentando i suoi punti sazietà.
 */
public class Cibo extends OggettoGenerico
{
    private final int puntiSazieta;

    /**
     * @param nome Nome dell'oggetto.
     * @param descrizione Descrizione dell'oggetto.
     * @param puntiSazieta Valore numerico del ripristino fame.
     */
    public Cibo(String nome, String descrizione, int puntiSazieta)
    {
        super(nome, descrizione);

        // Controllo che i punti sazieta siano positivi
        if (puntiSazieta <= 0) {
            throw new IllegalArgumentException("I punti sazieta devono essere positivi");
        }
        this.puntiSazieta = puntiSazieta;
    }

    public int getPuntiSazieta(){
        return this.puntiSazieta;
    }


    @Override
    public void usa(Giocatore giocatore,  GestoreStatistiche gestoreStatistiche) {
        Objects.requireNonNull(giocatore, "Impossibile usare l'oggetto senza un giocatore");
        Objects.requireNonNull(gestoreStatistiche, "Impossibile usare l'oggetto senza un gestore");

        // Chiamiamo il metodo specifico del gestore per la sazieta
        gestoreStatistiche.aumentaSazietaGiocatore(giocatore,  puntiSazieta);
    }
}
