package it.unicam.cs.mpgc.rpg129547.casinoservices.blackjack;

/**
 * Manages the payout rules and configurations for Blackjack.
 * Provides separate methods to calculate Net Profit (for UI text messages)
 * and Total Return (for updating the player's chip balance).
 */
public class BlackjackPaytable {

    private final double blackjackMultiplier;  // 1.5 for standard 3:2 profit
    private final double standardWinMultiplier; // 1.0 for standard 1:1 profit

    /**
     * Constructs a default Paytable with standard casino rules.
     */
    public BlackjackPaytable() {
        this.blackjackMultiplier = 1.5;
        this.standardWinMultiplier = 1.0;
    }
}