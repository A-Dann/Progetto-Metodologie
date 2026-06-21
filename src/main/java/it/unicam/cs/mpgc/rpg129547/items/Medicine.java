package it.unicam.cs.mpgc.rpg129547.items;

import it.unicam.cs.mpgc.rpg129547.coreItems.GenericObject;
import it.unicam.cs.mpgc.rpg129547.interfaces.UsableItem;
import it.unicam.cs.mpgc.rpg129547.models.Player;
import it.unicam.cs.mpgc.rpg129547.services.HealthManager;

import java.util.Objects;

/**
 * Represents a consumable item.
 * When used, it increases the player's health.
 */
public class Medicine extends GenericObject implements UsableItem
{
    protected final int healthPoints;

    /**
     * @param id           The id of the Medicine.
     * @param name         The name of the Medicine.
     * @param description  The description of the item.
     * @param price        The price of the Medicine.
     * @param healthPoints The numerical value for health restoration.
     */
    public Medicine(String id, String name, String description, int price, int healthPoints) {
        super(id, name, description, price);

        if (healthPoints <= 0) throw new IllegalArgumentException("Health points must be positive.");
        this.healthPoints = healthPoints;
    }

    @Override
    public void applyEffect(Player player) {
        Objects.requireNonNull(player, "Cannot use the object with a null player");

        HealthManager.increaseHealth(player, healthPoints);
    }
}