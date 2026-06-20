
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
    public static final int STARTING_CHIPS = 50;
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
    public static final int MIN_CHIPS = 0;
    public static final int MAX_CHIPS = 10000000;

    // ============================================================
    // SHOP DEFAULT VALUES
    // ============================================================
    public static final float SELL_PRICE_MULTIPLIER = 0.8F;
}