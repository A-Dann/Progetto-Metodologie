package Services;

import it.unicam.cs.mpgc.rpg129547.Interfaces.Player;

public class GamblingManager
{

    public void increasePlayerLuck(Player player, int amount) {
        player.setLuck(amount);
    }

    public void decreasePlayerLuck(Player player, int amount) {}
}
