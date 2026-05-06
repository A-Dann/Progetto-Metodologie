package it.unicam.cs.mpgc.rpg129547.items;

import it.unicam.cs.mpgc.rpg129547.services.CoreManager; // Usiamo il base se non serve un manager specifico
import it.unicam.cs.mpgc.rpg129547.coreItems.GenericObject;
import it.unicam.cs.mpgc.rpg129547.models.Player;
import java.util.Objects;

/**
 * L'oggetto che, una volta usato, attiva le condizioni di vittoria.
 */
public class VictoryObject extends GenericObject<CoreManager>
{
    public VictoryObject(String nome, String descrizione, int price)
    {
        super(nome, descrizione, price);
    }

    @Override
    public void use(Player target, CoreManager manager) {
        Objects.requireNonNull(target, "Impossibile usare l'oggetto senza un giocatore");
        Objects.requireNonNull(manager, "Impossibile usare l'oggetto senza un gestore");

        //implementare
    }
}