package it.unicam.cs.mpgc.rpg129547.Interfacce;

import Servizi.GestoreStatistiche;

/**
 * Rappresenta un oggetto generico utilizzabile nel gioco.
 * Qualsiasi cosa possa stare nell'inventario deve implementare questa interfaccia.
 */
public interface Oggetto
{
    String getNome();
    String getDescrizione();

    /**
     * Esegue l'effetto dell'oggetto sul giocatore.
     * @param giocatore Il giocatore che usa l'oggetto.
     * @param gestoreStatistiche Il servizio che applica le modifiche alle statistiche.
     */
    void usa(Giocatore giocatore, GestoreStatistiche gestoreStatistiche);
}
