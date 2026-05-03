package it.unicam.cs.mpgc.rpg129547.Modello;

import it.unicam.cs.mpgc.rpg129547.Interfacce.Giocatore;

/**
 * Rappresenta il personaggio controllabile
 * La classe contiene i parametri del personaggio.
 */

public class Gambler implements Giocatore
{
    //Indicano il massimo e minimo delle variabili di stato.
    private static final int VALORE_MASSIMO = 100;
    private static final int VALORE_MINIMO = 0;
    private static final int TOLLERANZA_MASSIMA = 125;

    private int salute;
    private int sazieta;
    private int idratazione;
    private int chips;
    private int fortuna;

    public Gambler() {
        this.salute = VALORE_MASSIMO;
        this.sazieta = VALORE_MASSIMO;
        this.idratazione = VALORE_MASSIMO;
        this.chips = 50;
        this.fortuna = VALORE_MINIMO;
    }


    /* ---------------------------------------------------------------------------------
     * METODI GETTER
     * Questi metodi permettono di leggere i parametri del giocatore.
     * ---------------------------------------------------------------------------------- */

    public int getValoreMassimo() {
        return VALORE_MASSIMO;
    }

    public int getValoreMinimo() {
        return VALORE_MINIMO;
    }

    public int getTolleranzaMassima() {
        return TOLLERANZA_MASSIMA;
    }

    public int getSalute() {
        return this.salute;
    }


    public int getSazieta() {
        return this.sazieta;
    }

    public int getIdratazione() {
        return this.idratazione;
    }

    public int getChips() {
        return this.chips;
    }

    public int getFortuna() {
        return this.fortuna;
    }

    /* ---------------------------------------------------------------------------------
     * METODI SETTER
     * Questi metodi permettono di scrivere i parametri del giocatore.
     * ---------------------------------------------------------------------------------- */

    public void setSalute(int salute) {
        this.salute = salute;
    }

    public void setSazieta(int sazieta) {
        this.sazieta = sazieta;
    }

    public void setIdratazione(int idratazione) {
        this.idratazione = idratazione;
    }

    public void setChips(int chips) {
        this.chips = chips;
    }

    public void setFortuna(int fortuna) {
        this.fortuna = fortuna;
    }
}
