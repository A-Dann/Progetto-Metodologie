package it.unicam.cs.mpgc.rpg129547.Items;

import Services.GamblingManager; // Cambiato: la fortuna non è sopravvivenza!
import it.unicam.cs.mpgc.rpg129547.CoreItems.GenericObject;
import it.unicam.cs.mpgc.rpg129547.Models.Gambler;

import java.util.Objects;

/**
 * Special item that increases the player's luck.
 * Useful for improving the success rate during games.
 */
// Specifichiamo GamblingManager come gestore di riferimento
public class LuckyCharms extends GenericObject<GamblingManager>
{
    private final int luckPoints;

    public LuckyCharms(String name, String description, int luckPoints)
    {
        super(name, description);

        if (luckPoints <= 0) {
            throw new IllegalArgumentException("Luck points must be positive.");
        }
        this.luckPoints = luckPoints;
    }

    public int getLuckPoints() { return luckPoints; }

    @Override
    public void use(Gambler target, GamblingManager gamblingManager) {
        Objects.requireNonNull(target, "Impossibile usare l'oggetto senza un giocatore");
        Objects.requireNonNull(gamblingManager, "Impossibile usare l'oggetto senza un gestore");

        //implementa
    }
}