package it.unicam.cs.mpgc.rpg129547.items;

import it.unicam.cs.mpgc.rpg129547.interfaces.UsableItem;
import it.unicam.cs.mpgc.rpg129547.coreItems.GenericObject;
import it.unicam.cs.mpgc.rpg129547.models.Player;
import java.util.Objects;

/**
 * L'oggetto che, una volta usato, attiva le condizioni di vittoria.
 */
public class VictoryObject extends GenericObject implements UsableItem
{
    public VictoryObject(String nome, String descrizione, int price) {
        super(nome, descrizione, price);
    }

    @Override
    public void use(Player target) {
        Objects.requireNonNull(target, "Impossibile usare l'oggetto senza un giocatore");
        //implementare
    }
}