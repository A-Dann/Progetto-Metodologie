package it.unicam.cs.mpgc.rpg129547.Modello;

import it.unicam.cs.mpgc.rpg129547.Interfacce.Oggetto;
import java.util.Objects;

/**
 * Classe base che raggruppa le caratteristiche comuni a tutti gli oggetti.
 */
public abstract class OggettoGenerico implements Oggetto
{
    protected final String nome;
    protected final String descrizione;

    public OggettoGenerico(String nome, String descrizione) {
        this.nome = Objects.requireNonNull(nome, "Il nome dell'oggetto non può essere null");
        this.descrizione = Objects.requireNonNull(descrizione, "La descrizione non può essere null");
    }

    public String getNome() {
        return nome;
    }

    public String getDescrizione() {
        return descrizione;
    }
}