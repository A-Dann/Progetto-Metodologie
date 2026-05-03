package Servizi;

import it.unicam.cs.mpgc.rpg129547.Interfacce.Salute;

/**
 * Questa classe si occupa di aggiornare la salute di una qualsiasi entità.
 * Applicando eventuali peffetti secondari in caso di superamento dei limiti imposti dalle regole di gioco.
 */
public class GestoreSalute
{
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



    private boolean controlloSaluteMassima(Salute entita, int salute) {
        return salute > entita.getValoreMassimo();
    }

    private boolean controlloMorte(Salute entita, int salute) {
        return salute <= entita.getValoreMinimo();
    }


    private void applicaSaluteMassima(Salute entita) {
        entita.setSalute(entita.getValoreMassimo());
    }
}
