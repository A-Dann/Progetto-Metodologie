package it.unicam.cs.mpgc.rpg129547.Modello;

import java.util.*;

public class Mazzo_di_Carte
{
    private final List<Carta> mazzo;
    private final int numeroDiMazzi;

    public Mazzo_di_Carte(int NumeroDiMazzi){
        this.mazzo = new ArrayList<Carta>();
        this.numeroDiMazzi = NumeroDiMazzi;
        generaMazzo();
        mischiaMazzo();

    }

    /**
     * Crea tanti mazzi completi quanti il numero di mazzi
     * specificati dal @Param NumeroDiMazzi.
     */
    private void generaMazzo() {
        mazzo.clear();
        // Ciclo per creare più mazzi
        for (int i = 0; i < numeroDiMazzi; i++) {
            // Ciclo dei Semi
            for (Suits s : Suits.values()) {
                // Ciclo dei Ranghi
                for (Ranks r : Ranks.values()) {
                    mazzo.add(new Carta(s, r));
                }
            }
        }
    }

    /**
     * Mischia il mazzo
     */
    private void mischiaMazzo(){
        Collections.shuffle(mazzo);
    }

    /**
     * Controlla che il mazzo abbia almeno una carta.
     * Se non ne ha nessuna rigenera e mischia il mazzo.
     * @return la carta in cima al mazzo.
     */
    public Carta estraiCarta(){

        if(mazzo.isEmpty()) {
            //Se il mazzo è vuoto, lo rigenera e rimischia
            generaMazzo();
            mischiaMazzo();
        }

        return mazzo.removeFirst(); //rimuove la carta in cima
    }
}








