package it.unicam.cs.mpgc.rpg129547.Modello;

import it.unicam.cs.mpgc.rpg129547.Interfacce.Economia;
import it.unicam.cs.mpgc.rpg129547.Interfacce.Salute;
import it.unicam.cs.mpgc.rpg129547.Interfacce.Sostentamento;

/**
 * Rappresenta il personaggio controllabile
 * La classe contiene i parametri del personaggio.
 */

public class Gambler implements Salute, Sostentamento, Economia
{
    //Indicano il massimo e minimo delle variabili di stato.
    private static final int MAX_STAT = 100;
    private static final int MIN_STAT = 0;
    private static final int MAX_TOLLERANCE = 125;

    private int salute;
    private int sazieta;
    private int idratazione;
    private int chips;

    public Gambler() {
        this.salute = MAX_STAT;
        this.sazieta = MAX_STAT;
        this.idratazione = MAX_STAT;
        this.chips = 50;
    }

    public int getMaxStat() {
        return MAX_STAT;
    }

    public int getMinStat() {
        return MIN_STAT;
    }

    public int getMaxTollerance() {
        return MAX_TOLLERANCE;
    }

    public int getSalute() {
        return this.salute;
    }

    public void setSalute(int salute) {
        this.salute = salute;
    }

    public int getSazieta() {
        return this.sazieta;
    }

    public void setSazieta(int sazieta) {
        this.sazieta = sazieta;
    }

    public int getIdratazione() {
        return this.idratazione;
    }

    public void setIdratazione(int idratazione) {
        this.idratazione = idratazione;
    }

    public int getChips() {
        return this.chips;
    }

    public void setChips(int chips) {
        this.chips = chips;
    }
}
