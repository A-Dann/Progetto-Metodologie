package Services;

import it.unicam.cs.mpgc.rpg129547.Interfaces.Survival;

/**
 * This class handles updating player survival statistics (Hunger and Thirst).
 * It applies potential side effects if the limits set by the game rules are exceeded.
 */
public class SurvivalManager extends CoreManager
{
    private static final int OVEREATING_DAMAGE = 20;
    private static final int OVERDRINKING_DAMAGE = 15;
    private static final int STARVATION_DAMAGE = 40;
    private static final int DEHYDRATION_DAMAGE = 50;


    /**
     * Increases an entity's satiety. If the maximum tolerance is exceeded,
     * sets the value to the maximum and the entity takes indigestion damage.
     * @param entity The entity that gains hunger points.
     * @param amount The amount of hunger points to add.
     */
    public void increaseEntityHunger(Survival entity, int amount) {
        int newHunger = entity.getHunger() + amount;

        if (exceedsMaxHunger(entity, newHunger)) {
            setHungerToMaxValue(entity);
            applyOverEatingDamage(entity);
        } else {
            entity.setHunger(newHunger);
        }
    }

    /**
     * Reduces the entity's satiety. If it falls below the minimum,
     * sets the value to the minimum and the entity takes starvation damage.
     * @param entity The entity that loses hunger points.
     * @param amount The amount of hunger points to subtract.
     */
    public void decreaseEntityHunger(Survival entity, int amount) {
        int newHunger = entity.getHunger() - amount;

        if (isStarving(entity, newHunger)) {
            setHungerToMinValue(entity);
            applyStarvationDamage(entity);
        } else {
            entity.setHunger(newHunger);
        }
    }

    /**
     * Increases the entity's hydration. If the maximum tolerance is exceeded,
     * sets the value to the maximum and the entity takes overdrinking damage.
     * @param entity The entity that gains thirst points.
     * @param amount The amount of thirst points to add.
     */
    public void increaseEntityThirst(Survival entity, int amount) {
        int newHydration = entity.getThirst() + amount;

        if (exceedsMaxThirst(entity, newHydration)) {
            setThirstToMaxValue(entity);
            applyOverDrinkingDamage(entity);
        } else {
            entity.setThirst(newHydration);
        }
    }

    /**
     * Reduces the entity's hydration. If it falls below the minimum,
     * sets the value to the minimum and the entity takes dehydration damage.
     * @param entity The entity that loses thirst points.
     * @param amount The amount of thirst points to subtract.
     */
    public void decreaseEntityThirst(Survival entity, int amount) {
        int newThirst = entity.getThirst() - amount;

        if (isDehydrated(entity, newThirst)) {
            setThirstToMinValue(entity);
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
        return isOverMax(hunger, entity.getMaxTolleranceValue());
    }

    private boolean isStarving(Survival entity, int hunger) {
        return isUnderMin(hunger, entity.getMinStatValue());
    }

    private boolean exceedsMaxThirst(Survival entity, int thirst) {
        return isOverMax(thirst, entity.getMaxTolleranceValue());
    }

    private boolean isDehydrated(Survival entity, int thirst) {
        return isUnderMin(thirst, entity.getMinStatValue());
    }


    /* ------------------------------------------------------------------------------------
     * PRIVATE METHODS THAT APPLY: HEALTH, DAMAGE, AND DEATH
     * These methods apply specific damage types.
     * ------------------------------------------------------------------------------------- */

    private void applyOverEatingDamage(Survival entity) {
        decreaseMaxHealth(entity, OVEREATING_DAMAGE);
    }

    private void applyStarvationDamage(Survival entity) {
        decreaseMaxHealth(entity, STARVATION_DAMAGE);
    }

    private void applyOverDrinkingDamage(Survival entity) {
        decreaseMaxHealth(entity, OVERDRINKING_DAMAGE);
    }

    private void applyDehydrationDamage(Survival entity) {
        decreaseMaxHealth(entity, DEHYDRATION_DAMAGE);
    }


    /* ------------------------------------------------------------------------------------
     * PRIVATE METHODS THAT RESET: HUNGER AND THIRST
     * These methods ensure stats stay within defined limits.
     * ------------------------------------------------------------------------------------- */

    private void setHungerToMaxValue(Survival entity) {
        entity.setHunger(entity.getMaxStatValue());
    }

    private void setHungerToMinValue(Survival entity) {
        entity.setHunger(entity.getMinStatValue());
    }

    private void setThirstToMaxValue(Survival entity) {
        entity.setThirst(entity.getMaxStatValue());
    }

    private void setThirstToMinValue(Survival entity) {
        entity.setThirst(entity.getMinStatValue());
    }
}