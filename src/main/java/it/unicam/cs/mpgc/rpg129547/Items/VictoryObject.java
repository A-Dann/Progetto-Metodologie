package it.unicam.cs.mpgc.rpg129547.Items;

import Services.CoreManager; // Usiamo il base se non serve un manager specifico
import it.unicam.cs.mpgc.rpg129547.CoreItems.GenericObject;
import it.unicam.cs.mpgc.rpg129547.Models.Gambler;
import java.util.Objects;

/**
 * L'oggetto che, una volta usato, attiva le condizioni di vittoria.
 */
public class VictoryObject extends GenericObject<CoreManager>
{
    public VictoryObject(String nome, String descrizione)
    {
        super(nome, descrizione);
    }

    @Override
    public void use(Gambler target, CoreManager manager) {
        Objects.requireNonNull(target, "Impossibile usare l'oggetto senza un giocatore");
        Objects.requireNonNull(manager, "Impossibile usare l'oggetto senza un gestore");

        //implementare
    }
}