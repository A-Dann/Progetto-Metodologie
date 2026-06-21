package it.unicam.cs.mpgc.rpg129547.items;

import it.unicam.cs.mpgc.rpg129547.coreItems.GenericObject;
import it.unicam.cs.mpgc.rpg129547.interfaces.UsableItem;
import it.unicam.cs.mpgc.rpg129547.models.Player;
import it.unicam.cs.mpgc.rpg129547.services.SurvivalManager;

import java.util.Objects;

/**
 * Represents a consumable item.
 * When used, it reduces the player's hunger by increasing their hunger points.
 */
public class Food extends GenericObject implements UsableItem
{
    protected final int hungerPoints;

    /**
     * @param id           The id of the Food
     * @param name         The name of the Food.
     * @param description  The description of the item.
     * @param price        The price of the Food.
     * @param hungerPoints The numerical value for hunger restoration.
     */
    public Food(String id, String name, String description, int price, int hungerPoints) {
        super(id, name, description, price);

        if (hungerPoints <= 0) throw new IllegalArgumentException("Hunger points must be positive.");
        this.hungerPoints = hungerPoints;
    }

    @Override
    public void applyEffect(Player player) {
        Objects.requireNonNull(player, "Cannot use the object with a null player");

        SurvivalManager.increaseEntityHunger(player, hungerPoints);
    }
}