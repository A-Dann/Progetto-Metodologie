package it.unicam.cs.mpgc.rpg129547.Modello;

import Servizi.GestoreStatistiche;
import it.unicam.cs.mpgc.rpg129547.Interfacce.Giocatore;

import java.util.Objects;

public class OggettoVittoria extends OggettoGenerico
{
    public OggettoVittoria(String nome, String descrizione)
    {
        super(nome, descrizione);
    }


    @Override
    public void usa(Giocatore giocatore, GestoreStatistiche gestoreStatistiche) {
        Objects.requireNonNull(giocatore, "Impossibile usare l'oggetto senza un giocatore");
        Objects.requireNonNull(gestoreStatistiche, "Impossibile usare l'oggetto senza un gestore");
    }
}