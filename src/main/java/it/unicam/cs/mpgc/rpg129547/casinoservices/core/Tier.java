package it.unicam.cs.mpgc.rpg129547.casinoservices.core;

public enum Tier
{
    ROOKIE("Rookie", 10, "rookie_skin"),
    INTERMEDIATE("Intermediate", 100, "intermediate_skin"),
    PRO("Professional", 1000, "pro_skin"),
    HIGH_ROLLER("High Roller", 10000, "high_roller_skin"),
    VIP("VIP Club", 100000, "vip_skin"),
    ROYAL("Royal Club", 1000000, "royal_skin");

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

    public long getMaxBet() {
        return baseBet * 3;
    }

    /**
     * Renamed to match the SingleBetCasinoGame constructor expectation (midBet)
     */
    public long getMidBet() {
        return baseBet * 2;
    }
}