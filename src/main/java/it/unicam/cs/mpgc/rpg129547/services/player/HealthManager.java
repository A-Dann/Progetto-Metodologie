package it.unicam.cs.mpgc.rpg129547.services.player;

import it.unicam.cs.mpgc.rpg129547.interfaces.Health;
import it.unicam.cs.mpgc.rpg129547.services.core.CoreManager;

import static it.unicam.cs.mpgc.rpg129547.config.GameConfig.*;

/**
 * This class handles updating the health of any entity.
 * It applies potential side effects if the limits set by the game rules are exceeded.
 */
public class HealthManager
{

    /**
     * Safely sets an entity's health, validating it and checking for death states.
     * @param entity The entity whose health is being set.
     * @param value The health value to apply.
     */
    public static void setHealth(Health entity, int value) {
        if (CoreManager.isOverMax(value, MAX_STAT)) {
            applyMaxHealth(entity);
        } else if (isDead(entity, value)) {
            entity.setHealth(MIN_STAT);
            // TODO: Implement death logic here (e.g., game over if save file is corrupted at 0 HP)
        } else {
            entity.setHealth(value);
        }
    }

    /**
     * Increases an entity's health, ensuring it does not exceed the maximum allowed value.
     * @param entity The entity receiving the health boost.
     * @param value The amount of health to add.
     */
    public static void increaseHealth(Health entity, int value) {
        int newHealth = entity.getHealth() + value;

        if (CoreManager.isOverMax(newHealth, MAX_STAT))
        {
            applyMaxHealth(entity);
        } else
        {
            entity.setHealth(newHealth);
        }
    }

    /**
     * Reduces an entity's health. If health falls below the minimum value,
     * the method handling the entity's death is triggered.
     * @param entity The entity taking damage.
     * @param value The amount of health to subtract.
     */
    public static void decreaseHealth(Health entity, int value) {
        int newHealth = entity.getHealth() - value;

        if (isDead(entity, newHealth))
        {
            // TODO: Implement death logic here (e.g., game over or trigger defeat state)
        } else
        {
            entity.setHealth(newHealth);
        }
    }

    private static void applyMaxHealth(Health entity) {
        entity.setHealth(MAX_STAT);
    }

    private static boolean isDead(Health entity, int health) {
        return CoreManager.isUnderMin(health, MIN_STAT);
    }
}