package it.unicam.cs.mpgc.rpg129547.Models;

import Services.SurvivalManager;
import it.unicam.cs.mpgc.rpg129547.Interfaces.Player;

import java.util.Objects;

/**
 * Special item that increases the player's luck.
 * Useful for improving the success rate during games.
 */
public class LuckyCharms extends GenericObject
{
    private final int bonusLuck;

    public LuckyCharms(String name, String description, int bonusLuck)
    {
        super(name, description);

        // Checks that the luck bonus is positive
        if (bonusLuck <= 0) {
            throw new IllegalArgumentException("Bonus luck must be positive.");
        }
        this.bonusLuck = bonusLuck;
    }

    public int getBonusLuck() { return bonusLuck; }

    @Override
    public void use(Player player, SurvivalManager survivalManager) {
        Objects.requireNonNull(player, "Impossibile usare l'oggetto senza un giocatore");
        Objects.requireNonNull(survivalManager, "Impossibile usare l'oggetto senza un gestore");

        // Chiamiamo il metodo specifico del gestore per la fortuna
        survivalManager.aumentaFortuna(player, bonusLuck);
    }
}