package Services;

import it.unicam.cs.mpgc.rpg129547.Interfaces.Player;
import it.unicam.cs.mpgc.rpg129547.Interfaces.Survival;


/**
 * This class handles updating player survival statistics (Hunger and Thirst).
 * It applies potential side effects if the limits set by the game rules are exceeded.
 */
public class SurvivalManager
{
    private static final int OVEREATING_DAMAGE = 20;
    private static final int OVERDRINKING_DAMAGE = 15;
    private static final int STARVATION_DAMAGE = 40;
    private static final int DEHYDRATION_DAMAGE = 50;

    HealthManager healthManager = new HealthManager();

    /**
     * Increases an entity's satiety. If the maximum tolerance is exceeded,
     * the entity takes indigestion damage.
     * @param entity The entity consuming the food.
     * @param amount The amount of satiety to add.
     */
    public void increaseEntityHunger(Survival entity, int amount) {
        int newHunger = entity.getHunger() + amount;

        if (exceedsMaxHunger(entity, newHunger)) {
            applyOverEatingDamage(entity);
        } else {
            entity.setHunger(newHunger);
        }
    }

    /**
     * Reduces the entity's satiety. If it falls below the minimum,
     * the entity takes starvation damage.
     * @param entity The entity losing satiety.
     * @param amount The amount of satiety to subtract.
     */
    public void decreaseEntityHunger(Survival entity, int amount) {
        int newHunger = entity.getHunger() - amount;

        if (isStarving(entity, newHunger)) {
            applyStarvationDamage(entity);
        } else {
            entity.setHunger(newHunger);
        }
    }

    /**
     * Increases the entity's hydration. If the maximum tolerance is exceeded,
     * the entity takes overdrinking damage.
     * @param entity The entity that is drinking.
     * @param amount The amount of hydration to add.
     */
    public void increaseEntityThirst(Survival entity, int amount) {
        int newHydration = entity.getThirst() + amount;

        if (exceedsMaxThirst(entity, newHydration)) {
            applyOverDrinkingDamage(entity);
        } else {
            entity.setThirst(newHydration);
        }
    }

    /**
     * Reduces the entity's hydration. If it falls below the minimum,
     * the entity takes dehydration damage.
     * @param entity The entity losing hydration.
     * @param amount The amount of hydration to subtract.
     */
    public void decreaseEntityThirst(Survival entity, int amount) {
        int newThirst = entity.getThirst() - amount;

        if (isdehydrated(entity, newThirst)) {
            applyDehydrationDamage(entity);
        } else {
            entity.setThirst(newThirst);
        }
    }


    /* ---------------------------------------------------------------------------------
     * PRIVATE CONTROL METHODS
     * These methods isolate the decision-making logic.
     * ---------------------------------------------------------------------------------- */


    private boolean exceedsMaxHunger(Survival entity, int hunger) {
        return hunger > entity.getMaxTolleranceValue();
    }

    private boolean isStarving(Survival entity, int hunger) {
        return hunger < entity.getMinStatValue();
    }

    private boolean exceedsMaxThirst(Survival entity, int idratazione) {
        return idratazione > entity.getMaxTolleranceValue();
    }

    private boolean isdehydrated(Survival entity, int idratazione) {
        return idratazione < entity.getMinStatValue();
    }

    /* ------------------------------------------------------------------------------------
     * METODI PRIVATI DI APPLICAZIONE SALUTE, DANNO E MORTE
     * Questi metodi applicano l'effetto specificato ed evitano che le stat superino i limiti imposti.
     * ------------------------------------------------------------------------------------- */


    private void applyOverEatingDamage(Survival entity) {
        entity.setHunger(entity.getMaxStatValue());
        healthManager.decreaseMaxHealth(entity, OVEREATING_DAMAGE);
    }

    private void applyStarvationDamage(Survival entity) {
        entity.setHunger(entity.getMinStatValue());
        healthManager.decreaseMaxHealth(entity, STARVATION_DAMAGE);
    }

    private void applyOverDrinkingDamage(Survival entity) {
        entity.setThirst(entity.getMaxStatValue());
        healthManager.decreaseMaxHealth(entity, OVERDRINKING_DAMAGE);
    }

    private void applyDehydrationDamage(Survival entity) {
        entity.setThirst(entity.getMinStatValue());
        healthManager.decreaseMaxHealth(entity, DEHYDRATION_DAMAGE);
    }

}