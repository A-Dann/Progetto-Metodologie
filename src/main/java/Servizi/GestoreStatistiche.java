package Servizi;

import it.unicam.cs.mpgc.rpg129547.Interfacce.Giocatore;
import it.unicam.cs.mpgc.rpg129547.Interfacce.Salute;


/**
 * Questa classe gestisce la logica di aggiornamento delle statistiche vitali.
 * Si occupa di validare le variazioni di salute, sazietà e idratazione,
 * applicando eventuali penalità o effetti secondari in caso di superamento dei limiti
 * imposti dalle regole di gioco.
 */
public class GestoreStatistiche
{
    private static final int DANNO_INDIGESTIONE = 20;
    private static final int DANNO_AVVELENAMENTO_ACQUA = 15;
    private static final int DANNO_FAME = 40;
    private static final int DANNO_DISIDRATAZIONE = 50;


    /**
     * Aumenta la salute di un'entità, garantendo che non superi il valore massimo consentito.
     * @param entita L'entità alla quale viene aumentata la salute.
     * @param valore La quantità di salute da aggiungere.
     */
    public void aumentaSalute(Salute entita, int valore) {
        int nuovaSalute = entita.getSalute() + valore;

        if (controlloSaluteMassima(entita, nuovaSalute))
        {
            applicaSaluteMassima(entita);
        } else
        {
            entita.setSalute(nuovaSalute);
        }
    }

    /**
     * Riduce la salute di un'entità. Se la salute scende sotto il minimo,
     * viene innescato il metodo che gestisce la morte dell'entità.
     * @param entita L'entità che subisce il danno.
     * @param valore La quantità di salute da sottrarre.
     */
    public void diminuisciSalute(Salute entita, int valore) {
        int nuovaSalute = entita.getSalute() - valore;

        if (controlloMorte(entita, nuovaSalute))
        {
            //implementa il metodo di morte
        } else
        {
            entita.setSalute(nuovaSalute);
        }
    }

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

    /* ---------------------------------------------------------------------------------
     * METODI PRIVATI DI CONTROLLO
     * Questi metodi isolano la logica decisionale.
     * ---------------------------------------------------------------------------------- */

    private boolean controlloSaluteMassima(Salute entita, int salute) {
        return salute > entita.getValoreMassimo();
    }

    private boolean controlloMorte(Salute entita, int salute) {
        return salute <= entita.getValoreMinimo();
    }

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

    private void applicaSaluteMassima(Salute entita) {
        entita.setSalute(entita.getValoreMassimo());
    }

    private void applicaDannoIndigestione(Giocatore giocatore) {
        giocatore.setSazieta(giocatore.getValoreMassimo());
        this.diminuisciSalute(giocatore, DANNO_INDIGESTIONE);
    }

    private void applicaDannoFame(Giocatore giocatore) {
        giocatore.setSazieta(giocatore.getValoreMinimo());
        this.diminuisciSalute(giocatore, DANNO_FAME);
    }

    private void applicaDannoAvvelenamentoAcqua(Giocatore giocatore) {
        giocatore.setIdratazione(giocatore.getValoreMassimo());
        this.diminuisciSalute(giocatore, DANNO_AVVELENAMENTO_ACQUA);
    }

    private void applicaDannoDisidratazione(Giocatore giocatore) {
        giocatore.setIdratazione(giocatore.getValoreMinimo());
        this.diminuisciSalute(giocatore, DANNO_DISIDRATAZIONE);
    }

}