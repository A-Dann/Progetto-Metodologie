package it.unicam.cs.mpgc.rpg129547.Modello;

import it.unicam.cs.mpgc.rpg129547.Interfacce.Salute;
import it.unicam.cs.mpgc.rpg129547.Interfacce.Sostentamento;

/**
 * Rappresenta il personaggio controllabile
 * La classe gestisce la salute, la fame, la sete e i soldi.
 */

public class Gambler implements Salute, Sostentamento
{
    //Indicano il massimo e minimo delle variabili di stato.
    private static final int MAX_STAT = 100;
    private static final int MIN_STAT = 0;
    private static final int MAX_TOLLERANCE = 125;

    private int salute;
    private int fame;
    private int sete;
    private int chips;

    public Gambler(){
        this.salute = MAX_STAT;
        this.fame = MAX_STAT;
        this.sete = MAX_STAT;
        this.chips = 50;
    }
    public int getSalute(){
        return this.salute;
    }

    public int getFame(){
        return this.fame;
    }

    public int getSete(){
        return this.sete;
    }

    public void siCura(int quantita){
        salute +=  quantita;
        if(salute > MAX_STAT){
            salute = MAX_STAT;
        }
    }

    public void prendeDanno(int quantita){
        salute -= quantita;
        if(salute < MIN_STAT){
            salute = MIN_STAT;
            //implementa morto
        }
    }

    public void mangia(int quantita) {
        fame += quantita;
        if(fame > MAX_TOLLERANCE){
            fame = MAX_STAT;
            this.prendeDanno(50);
        }
    }

    public void perdiFame(int quantita) {
        fame -= quantita;
        if(fame < MIN_STAT){
            fame = MIN_STAT;
            this.prendeDanno(10);
        }
    }

    public void beve(int quantita) {
        sete += quantita;
        if(sete > MAX_TOLLERANCE){
            sete = MAX_STAT;
            this.prendeDanno(20);
        }
    }

    public void disidrata(int quantita) {
        sete -= quantita;
        if(sete < MIN_STAT){
            sete = MIN_STAT;
            this.prendeDanno(20);
        }
    }
}
