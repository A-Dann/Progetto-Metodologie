package it.unicam.cs.mpgc.rpg129547.casinoservices.core;

/**
 * Defines the game appearance and betting limits.
 */
public enum Tier
{
    ROOKIE("Rookie", 10L, "rookie_skin"),
    PRO("Professional", 100L, "pro_skin"),
    HIGH_ROLLER("High Roller", 1000L, "high_roller_skin"),
    VIP("VIP Club", 10000L, "vip_skin"),
    ROYAL("Royal Club", 100000L, "royal_skin"); // The final No-Limit table

    private final String tierName;
    private final long baseBet;
    private final String skinFolder;

    Tier(String tierName, long baseBet, String skinFolder) {
        this.tierName = tierName;
        this.baseBet = baseBet;
        this.skinFolder = skinFolder;
    }

    public String getTierName() {
        return tierName;
    }

    public String getSkinFolder() {
        return skinFolder;
    }

    public long getMinBet() {
        return baseBet;
    }

    /**
     * Middle bet, 5x the base bet.
     */
    public long getMidBet() {
        return baseBet * 5;
    }

    /**
     * Maximum bet, regular tiers cap at 10x the base bet.
     * The ROYAL Tier has an infinite ceiling.
     */
    public long getMaxBet() {
        if (this == ROYAL) {
            return Long.MAX_VALUE;
        }
        return baseBet * 10;
    }

    /**
     * Tells if a player has the money to play in a Tier or not
     *
     * @param playerChips The amount of chips the player currently has.
     * @return true if the player has enough money to play in the Tier, false otherwise.
     */
    public boolean isAccessible(long playerChips) {
        if (this == ROOKIE) {
            return true;
        }
        return playerChips >= this.baseBet;
    }

    /**
     * Scans all available tiers starting from the highest (ROYAL) down to the lowest (ROOKIE).
     *
     * @param playerChips The amount of chips the player currently has.
     * @return The highest unlocked Tier.
     */
    public static Tier getMaxAvailableTier(long playerChips) {
        Tier[] tiers = Tier.values();

        // Loop backwards from ROYAL down to ROOKIE to pick the richest option first
        for (int i = tiers.length - 1; i >= 0; i--) {
            if (tiers[i].isAccessible(playerChips)) {
                return tiers[i];
            }
        }

        return ROOKIE; // fallback
    }
}