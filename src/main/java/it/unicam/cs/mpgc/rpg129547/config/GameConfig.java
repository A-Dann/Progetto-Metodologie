
package it.unicam.cs.mpgc.rpg129547.config;

/**
 * Global game configuration and balancing constants.
 * Centralizing these values prevents hardcoded duplicates across the project.
 */
public final class GameConfig
{
    private GameConfig() {} // Prevent instantiation

    // ============================================================
    // FOLDER PATHS
    // ============================================================

    public static final String PLAYER_PROFILES_FOLDER_PATH =
            java.nio.file.Paths.get("saves", "player_profiles").toString();

    public static final String ITEMS_DATABASE_PATH = "/items_database.xml";

    // ============================================================
    // WIN CONDITION PARARMETERS
    // ============================================================
    public static final long RICH_AMOUNT_NEEDED = 10_000_000_000L;

    // ============================================================
    // INVENTORY CONFIGURATIONS
    // ============================================================
    public static final int INVENTORY_SLOTS = 3;

    // ============================================================
    // PLAYER STARTING VALUES & STATS LIMITS
    // ============================================================
    public static final int MAX_STAT = 100;
    public static final int MIN_STAT = 0;
    public static final int MAX_TOLERANCE = 125;

    public static final int STARTING_HEALTH = 100;
    public static final int STARTING_HUNGER = 100;
    public static final int STARTING_THIRST = 100;
    public static final long STARTING_CHIPS = 50L;
    public static final int STARTING_LUCK = 0;

    // ============================================================
    // SURVIVAL DAMAGE VALUES
    // ============================================================
    public static final int OVEREATING_DAMAGE = 20;
    public static final int OVERDRINKING_DAMAGE = 15;
    public static final int STARVATION_DAMAGE = 40;
    public static final int DEHYDRATION_DAMAGE = 50;

    // ============================================================
    // CHIPS MIN AND MAX VALUES
    // ============================================================
    public static final long MAX_VALUE = 999_999_999_999_999_999L;
    public static final long MIN_CHIPS = 0L;

    // ============================================================
    // SHOP DEFAULT VALUES
    // ============================================================
    public static final float SELL_PRICE_MULTIPLIER = 0.8F;

    /* ---------------------------------------------------------
     * CASINO BALANCING SYSTEM (LUCK PARAMETERS)
     * --------------------------------------------------------- */

    // SLOT MACHINE: SYMBOLS WEIGHT SHIFTS AND REEL BOOSTS
    // SYMBOLS SHIFT SHOULD ALWAYS ADD UP TO 0.
    public static final int SLOT_LOW_CHERRY        = -2;    public static final int SLOT_LOW_BAR    = 2;
    public static final int SLOT_LOW_LEMON         = -2;    public static final int SLOT_LOW_SEVEN  = 2;
    public static final int SLOT_LOW_REEL2_BOOST   = 6;
    public static final int SLOT_LOW_REEL3_BOOST   = 6;

    public static final int SLOT_MED_CHERRY        = -4;    public static final int SLOT_MED_BAR    = 3;
    public static final int SLOT_MED_LEMON         = -4;    public static final int SLOT_MED_SEVEN  = 5;
    public static final int SLOT_MED_REEL2_BOOST   = 14;
    public static final int SLOT_MED_REEL3_BOOST   = 14;

    public static final int SLOT_HIGH_CHERRY       = -8;    public static final int SLOT_HIGH_BAR   = 6;
    public static final int SLOT_HIGH_LEMON        = -8;    public static final int SLOT_HIGH_SEVEN = 10;
    public static final int SLOT_HIGH_REEL2_BOOST  = 24;
    public static final int SLOT_HIGH_REEL3_BOOST  = 24;

    // ROULETTE: CROUPIER VIRTUAL INTENTION AND LAUNCH PRECISION
    // Format: (CroupierIntention, SingleNumberPrecision, GroupBetPrecision)
    public static final int ROULETTE_LOW_INTENTION_CHANCE   = 40;
    public static final int ROULETTE_LOW_SINGLE_BET_CHANCE  = 10;
    public static final int ROULETTE_LOW_GROUP_BET_CHANCE   = 40;

    public static final int ROULETTE_MED_INTENTION_CHANCE   = 45;
    public static final int ROULETTE_MED_SINGLE_BET_CHANCE  = 15;
    public static final int ROULETTE_MED_GROUP_BET_CHANCE   = 45;

    public static final int ROULETTE_HIGH_INTENTION_CHANCE  = 50;
    public static final int ROULETTE_HIGH_SINGLE_BET_CHANCE = 20;
    public static final int ROULETTE_HIGH_GROUP_BET_CHANCE  = 50;

    // BLACKJACK: DEACTIVATION GAPS AND DEALER TRIGGER CHANCES
    public static final int BJ_LOW_DEACTIVATE_GAP    = 2;
    public static final int BJ_MED_DEACTIVATE_GAP    = 1;
    public static final int BJ_HIGH_DEACTIVATE_GAP   = 0;

    public static final int BJ_LOW_CHANCE            = 75;
    public static final int BJ_MED_CHANCE            = 65;
    public static final int BJ_HIGH_CHANCE           = 60;
}