package it.unicam.cs.mpgc.rpg129547.items;

import it.unicam.cs.mpgc.rpg129547.interfaces.UsableItem;
import it.unicam.cs.mpgc.rpg129547.coreItems.GenericObject;
import it.unicam.cs.mpgc.rpg129547.models.Player;
import java.util.Objects;

/**
 * Represents a consumable item.
 * When used, gives the player the ability to win the game.
 */
public class VictoryItem extends GenericObject implements UsableItem
{
    public VictoryItem(String id, String nome, String descrizione, int price) {
        super(id, nome, descrizione, price);
    }

    @Override
    public void applyEffect(Player player) {
        Objects.requireNonNull(player, "Cannot use the object with a null player");
        //implementare
    }
}