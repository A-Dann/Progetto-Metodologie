package Servizi;

import it.unicam.cs.mpgc.rpg129547.Interfacce.Salute;

public class GestoreStatistiche
{
    /**
     *
     * @param entita
     * @param valore
     */
    public void aumentaSalute(Salute entita, int valore){
        int nuovaSalute = entita.getSalute() + valore;

        if(nuovaSalute > MAX_STAT){
            nuovaSalute = MAX_STAT;
        }

    }

    public void diminuisciSalute(Salute giocatore, int valore){
        salute -= quantita;
        if(salute < MIN_STAT){
            salute = MIN_STAT;
            //implementa morto
        }
    }

    public void aumentaSazietà(int quantita) {
        sazietà += quantita;
        if(sazietà > MAX_TOLLERANCE){
            sazietà = MAX_STAT;
            this.diminuisciSalute(50);
        }
    }

    public void diminuisciSazietà(int quantita) {
        sazietà -= quantita;
        if(sazietà < MIN_STAT){
            sazietà = MIN_STAT;
            this.diminuisciSalute(10);
        }
    }

    public void aumentaIdratazione(int quantita) {
        idratazione += quantita;
        if(idratazione > MAX_TOLLERANCE){
            idratazione = MAX_STAT;
            this.diminuisciSalute(20);
        }
    }

    public void diminuisciIdratazione(int quantita) {
        idratazione -= quantita;
        if(idratazione < MIN_STAT){
            idratazione = MIN_STAT;
            this.diminuisciSalute(20);
        }
    }
}
