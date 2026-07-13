package it.unicam.cs.mpgc.rpg129547.winconditions;

import it.unicam.cs.mpgc.rpg129547.interfaces.WinCondition;
import it.unicam.cs.mpgc.rpg129547.models.Player;

/**
 * This win condition is satisfied when the player is disguised
 */
public class DisguisedWinCondition implements WinCondition {
    @Override
    public boolean isSatisfied(Player player) {
        if(player == null)
            return false;

        return player.hasState("DISGUISED");
    }

    @Override
    public String getFailureMessage() {
        return "Security caught you! Maybe you need some kind of disguise to deceive them.";
    }
}