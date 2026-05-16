package it.unicam.cs.mpgc.rpg129547.casinoservices.core;

import it.unicam.cs.mpgc.rpg129547.models.Player;
import it.unicam.cs.mpgc.rpg129547.services.GamblingManager;
import it.unicam.cs.mpgc.rpg129547.services.LuckManager;

/**
 * Base class for games with single bets (Slots, etc).
 * Saves the bet amount and starts the round.
 */
public abstract class SingleBetCasinoGame extends CasinoGame {

    // Currently selected bet value from the UI
    private int currentSelectedBet;

    // Middle-tier bet value for quick UI button mapping
    private final int midBet;

    public SingleBetCasinoGame(String gameName, int minBet, int midBet, int maxBet) {
        super(gameName, minBet, maxBet);
        this.midBet = midBet;
        this.currentSelectedBet = getMinBet();
    }

    public final int getMidBet() {
        return this.midBet;
    }

    /**
     * UI ACTION: Player clicks a bet button (e.g., "Min Bet", "Mid Bet", "Max Bet").
     * Saves the bet if it matches one of the betting options.
     */
    public final void setCurrentBet(int amount) {
        if (amount == getMinBet() || amount == this.midBet || amount == getMaxBet()) {
            this.currentSelectedBet = amount;
        } else {
            System.out.println("[" + getGameName() + "] Selection Rejection: " + amount + " is not a valid tier.");
        }
    }

    protected int getCurrentSelectedBet() {
        return this.currentSelectedBet;
    }

    /**
     * UI ACTION: Player clicks the main "SPIN" button.
     * Launches the round using the pre-selected betting tier.
     */
    @Override
    public final boolean play(Player player) {
        if (!GamblingManager.removeChips(player, currentSelectedBet)) {
            System.out.println("[" + getGameName() + "] Financial Rejection: Insufficient balance.");
            return false;
        }

        // Starts the game round.
        return executeGameRound(player, currentSelectedBet);
    }
}