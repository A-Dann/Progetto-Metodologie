package Servizi;

import it.unicam.cs.mpgc.rpg129547.Interfacce.Giocatore;


/**
 * Questa classe si occupa di aggiornare le statistiche del giocatore (Sazietà, Idratazione, Chips e Fortuna).
 * Applicando eventuali peffetti secondari in caso di superamento dei limiti imposti dalle regole di gioco.
 */
public class GestoreStatistiche
{
    private static final int DANNO_INDIGESTIONE = 20;
    private static final int DANNO_AVVELENAMENTO_ACQUA = 15;
    private static final int DANNO_FAME = 40;
    private static final int DANNO_DISIDRATAZIONE = 50;

    GestoreSalute gestoreSalute = new GestoreSalute();

    /**
     * Aumenta la sazietà del giocatore. Se viene superata la tolleranzamassima,
     * il giocatore prende danno per indigestione.
     * @param giocatore Il giocatore che consuma il cibo.
     * @param quantita La quantità di sazietà da aggiungere.
     */
    public void aumentaSazietaGiocatore(Giocatore giocatore, int quantita) {
        int nuovaSazieta = giocatore.getSazieta() + quantita;

        if (controlloMangiatoTroppo(giocatore, nuovaSazieta)) {
            applicaDannoIndigestione(giocatore);
        } else {
            giocatore.setSazieta(nuovaSazieta);
        }
    }

    /**
     * Riduce la sazietà del giocatore. Se scende sotto il minimo,
     * il giocatore subisce danni dall'inedia.
     * @param giocatore Il giocatore a cui viene sottratta la sazietà.
     * @param quantita La quantità di sazietà da sottrarre.
     */
    public void diminuisciSazietaGiocatore(Giocatore giocatore, int quantita) {
        int nuovaSazieta = giocatore.getSazieta() - quantita;

        if (controlloFame(giocatore, nuovaSazieta)) {
            applicaDannoFame(giocatore);
        } else {
            giocatore.setSazieta(nuovaSazieta);
        }
    }

    /**
     * Aumenta l'idratazione del giocatore. Se viene superata la tolleranza massima,
     * il giocatore subisce danno per "avvelenamento da acqua".
     * @param giocatore Il giocatore che beve.
     * @param quantita La quantità di idratazione da aggiungere.
     */
    public void aumentaIdratazioneGiocatore(Giocatore giocatore, int quantita) {
        int nuovaIdratazione = giocatore.getIdratazione() + quantita;

        if (controlloBevutoTroppo(giocatore, nuovaIdratazione)) {
            applicaDannoAvvelenamentoAcqua(giocatore);
        } else {
            giocatore.setIdratazione(nuovaIdratazione);
        }
    }

    /**
     * Riduce l'idratazione del giocatore. Se scende sotto il minimo,
     * il giocatore subisce danni da disidratazione.
     * @param giocatore Il giocatore a cui sottrarre idratazione.
     * @param quantita La quantità di idratazione da sottrarre.
     */
    public void diminuisciIdratazioneGiocatore(Giocatore giocatore, int quantita) {
        int nuovaIdratazione = giocatore.getIdratazione() - quantita;

        if (controlloDisidratazione(giocatore, nuovaIdratazione)) {
            applicaDannoDisidratazione(giocatore);
        } else {
            giocatore.setIdratazione(nuovaIdratazione);
        }
    }

    public void aumentaFortunaGiocatore(Giocatore giocatore, int quantita) {
        giocatore.setFortuna(quantita);
    }

    public void diminuisciFortunaGiocatore(Giocatore giocatore, int quantita) {}

    /* ---------------------------------------------------------------------------------
     * METODI PRIVATI DI CONTROLLO
     * Questi metodi isolano la logica decisionale.
     * ---------------------------------------------------------------------------------- */


    private boolean controlloMangiatoTroppo(Giocatore giocatore, int sazieta) {
        return sazieta > giocatore.getTolleranzaMassima();
    }

    private boolean controlloFame(Giocatore giocatore, int sazieta) {
        return sazieta < giocatore.getValoreMinimo();
    }

    private boolean controlloBevutoTroppo(Giocatore giocatore, int idratazione) {
        return idratazione > giocatore.getTolleranzaMassima();
    }

    private boolean controlloDisidratazione(Giocatore giocatore, int idratazione) {
        return idratazione < giocatore.getValoreMinimo();
    }

    /* ------------------------------------------------------------------------------------
     * METODI PRIVATI DI APPLICAZIONE SALUTE, DANNO E MORTE
     * Questi metodi applicano l'effetto specificato ed evitano che le stat superino i limiti imposti.
     * ------------------------------------------------------------------------------------- */


    private void applicaDannoIndigestione(Giocatore giocatore) {
        giocatore.setSazieta(giocatore.getValoreMassimo());
        gestoreSalute.diminuisciSalute(giocatore, DANNO_INDIGESTIONE);
    }

    private void applicaDannoFame(Giocatore giocatore) {
        giocatore.setSazieta(giocatore.getValoreMinimo());
        gestoreSalute.diminuisciSalute(giocatore, DANNO_FAME);
    }

    private void applicaDannoAvvelenamentoAcqua(Giocatore giocatore) {
        giocatore.setIdratazione(giocatore.getValoreMassimo());
        gestoreSalute.diminuisciSalute(giocatore, DANNO_AVVELENAMENTO_ACQUA);
    }

    private void applicaDannoDisidratazione(Giocatore giocatore) {
        giocatore.setIdratazione(giocatore.getValoreMinimo());
        gestoreSalute.diminuisciSalute(giocatore, DANNO_DISIDRATAZIONE);
    }

}