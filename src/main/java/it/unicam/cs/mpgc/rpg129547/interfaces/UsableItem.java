package it.unicam.cs.mpgc.rpg129547.interfaces;

import it.unicam.cs.mpgc.rpg129547.models.Player;

public interface UsableItem
{
    /**
     * Executes the object's primary function.
     * @param target The specific target of the object's effect.
     */
    void applyEffect(Player target);
}
