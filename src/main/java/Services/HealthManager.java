package Services;

import it.unicam.cs.mpgc.rpg129547.Interfaces.Health;

/**
 * This class handles updating the health of any entity.
 * It applies potential side effects if the limits set by the game rules are exceeded.
 */
public class HealthManager
{
    /**
     * Increases an entity's health, ensuring it does not exceed the maximum allowed value.
     * @param entity The entity receiving the health boost.
     * @param value The amount of health to add.
     */
    public void increaseHealth(Health entity, int value) {
        int newHealth = entity.getHealth() + value;

        if (exceedsMaxHealth(entity, newHealth))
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
    public void decreaseMaxHealth(Health entity, int value) {
        int newHealth = entity.getHealth() - value;

        if (isDead(entity, newHealth))
        {
            //implementa il metodo di morte
        } else
        {
            entity.setHealth(newHealth);
        }
    }



    private boolean exceedsMaxHealth(Health entity, int health) {
        return health > entity.getMaxStatValue();
    }

    private void applyMaxHealth(Health entity) {
        entity.setHealth(entity.getMaxStatValue());
    }

    private boolean isDead(Health entity, int health) {
        return health <= entity.getMinStatValue();
    }


}
