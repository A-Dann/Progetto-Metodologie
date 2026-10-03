package it.unicam.cs.mpgc.rpg129547.config;

public class PlayerConfig
{

    // ============================================================
    // INVENTORY CONFIGURATIONS
    // ============================================================
    public static final int INVENTORY_SLOTS = 3;

    // ============================================================
    // PLAYER STARTING VALUES & STATS LIMITS
    // ============================================================
    public static final String DEFAULT_NAME = "Leonardo";
    public static final Gender DEFAULT_GENDER = Gender.MALE;
    public static final int MAX_STAT = 100;
    public static final int MIN_STAT = 0;
    public static final int MAX_TOLERANCE = 125;

    public static final int STARTING_HEALTH = 100;
    public static final int STARTING_HUNGER = 100;
    public static final int STARTING_THIRST = 100;
    public static final long STARTING_CHIPS = 50L;
    public static final int STARTING_LUCK = 0;

    // ============================================================
    // SURVIVAL DAMAGE VALUES & SURVIVAL CONSUMPTION
    // ============================================================
    public static final int BEATING_FROM_BOUNCERS = 25;
    public static final int OVEREATING_DAMAGE = 20;
    public static final int OVERDRINKING_DAMAGE = 15;
    public static final int STARVATION_DAMAGE = 40;
    public static final int DEHYDRATION_DAMAGE = 50;

    // Movement costs
    public static final int MOVEMENT_HUNGER_COST = 1;
    public static final int MOVEMENT_THIRST_COST = 2;

    // Casino games costs (different amounts for each game)
    public static final int SLOTS_HUNGER_COST = 2;
    public static final int SLOTS_THIRST_COST = 3;

    public static final int ROULETTE_HUNGER_COST = 3;
    public static final int ROULETTE_THIRST_COST = 4;

    public static final int BLACKJACK_HUNGER_COST = 4;
    public static final int BLACKJACK_THIRST_COST = 5;

    // ============================================================
    // CHIPS MIN AND MAX VALUES
    // ============================================================
    public static final long MAX_VALUE = 36_000_000_000_000L;
    public static final long MIN_CHIPS = 0L;

    // ============================================================
    // SHOP DEFAULT VALUES
    // ============================================================
    public static final float SELL_PRICE_MULTIPLIER = 0.8F;

    // ============================================================
    // WIN CONDITION PARAMETERS
    // ============================================================
    public static final long RICH_AMOUNT_NEEDED = 10_000_000_000L;

}
