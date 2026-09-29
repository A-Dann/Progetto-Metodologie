package it.unicam.cs.mpgc.rpg129547.services.player;

import it.unicam.cs.mpgc.rpg129547.interfaces.Survival;
import it.unicam.cs.mpgc.rpg129547.services.core.CoreManager;

import static it.unicam.cs.mpgc.rpg129547.config.PlayerConfig.*;

/**
 * This class handles updating player survival statistics (Hunger and Thirst).
 * It applies potential side effects if the limits set by the game rules are exceeded.
 */
public class SurvivalManager
{
    /**
     * Safely sets an entity's hunger level, enforcing game boundaries.
     * @param entity The entity whose hunger is being set.
     * @param value The hunger value to apply.
     */
    public static void setHunger(Survival entity, int value) {
        if (CoreManager.isOverMax(value, MAX_STAT)) {
            entity.setHunger(MAX_STAT);
        } else if (CoreManager.isUnderMin(value, MIN_STAT)) {
            entity.setHunger(MIN_STAT);
        } else {
            entity.setHunger(value);
        }
    }

    /**
     * Safely sets an entity's thirst level, enforcing game boundaries.
     * @param entity The entity whose thirst is being set.
     * @param value The thirst value to apply.
     */
    public static void setThirst(Survival entity, int value) {
        if (CoreManager.isOverMax(value, MAX_STAT)) {
            entity.setThirst(MAX_STAT);
        } else if (CoreManager.isUnderMin(value, MIN_STAT)) {
            entity.setThirst(MIN_STAT);
        } else {
            entity.setThirst(value);
        }
    }

    /**
     * Increases an entity's satiety. If the maximum tolerance is exceeded,
     * sets the value to the maximum and the entity takes indigestion damage.
     * @param entity The entity that gains hunger points.
     * @param amount The amount of hunger points to add.
     */
    public static void increaseEntityHunger(Survival entity, int amount) {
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
    public static void decreaseEntityHunger(Survival entity, int amount) {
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
    public static void increaseEntityThirst(Survival entity, int amount) {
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
    public static void decreaseEntityThirst(Survival entity, int amount) {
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
     * These methods isolate the decision-making logic using GameConfig constants.
     * ---------------------------------------------------------------------------------- */

    private static boolean exceedsMaxHunger(Survival entity, int hunger) {
        return CoreManager.isOverMax(hunger, MAX_TOLERANCE);
    }

    private static boolean isStarving(Survival entity, int hunger) {
        return CoreManager.isUnderMin(hunger, MIN_STAT);
    }

    private static boolean exceedsMaxThirst(Survival entity, int thirst) {
        return CoreManager.isOverMax(thirst, MAX_TOLERANCE);
    }

    private static boolean isDehydrated(Survival entity, int thirst) {
        return CoreManager.isUnderMin(thirst, MIN_STAT);
    }


    /* ------------------------------------------------------------------------------------
     * PRIVATE METHODS THAT APPLY: HEALTH, DAMAGE, AND DEATH
     * These methods apply specific damage types.
     * ------------------------------------------------------------------------------------- */

    private static void applyOverEatingDamage(Survival entity) {
        HealthManager.decreaseHealth(entity, OVEREATING_DAMAGE);
    }

    private static void applyStarvationDamage(Survival entity) {
        HealthManager.decreaseHealth(entity, STARVATION_DAMAGE);
    }

    private static void applyOverDrinkingDamage(Survival entity) {
        HealthManager.decreaseHealth(entity, OVERDRINKING_DAMAGE);
    }

    private static void applyDehydrationDamage(Survival entity) {
        HealthManager.decreaseHealth(entity, DEHYDRATION_DAMAGE);
    }


    /* ------------------------------------------------------------------------------------
     * PRIVATE METHODS THAT RESET: HUNGER AND THIRST
     * These methods ensure stats stay within defined GameConfig limits.
     * ------------------------------------------------------------------------------------- */

    private static void setHungerToMaxValue(Survival entity) {
        entity.setHunger(MAX_STAT);
    }

    private static void setHungerToMinValue(Survival entity) {
        entity.setHunger(MIN_STAT);
    }

    private static void setThirstToMaxValue(Survival entity) {
        entity.setThirst(MAX_STAT);
    }

    private static void setThirstToMinValue(Survival entity) {
        entity.setThirst(MIN_STAT);
    }
}