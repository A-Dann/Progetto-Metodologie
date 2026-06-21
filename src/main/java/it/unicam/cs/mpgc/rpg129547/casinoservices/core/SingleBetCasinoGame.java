package it.unicam.cs.mpgc.rpg129547.casinoservices.core;

import it.unicam.cs.mpgc.rpg129547.models.Player;
import it.unicam.cs.mpgc.rpg129547.services.player.GamblingManager;

/**
 * Base class for games with single bets (Slots, etc).
 * Saves the bet amount and starts the round.
 */
public abstract class SingleBetCasinoGame extends CasinoGame {

    // Currently selected bet value from the UI
    private long currentSelectedBet;

    // Middle-tier bet value for quick UI button mapping
    private final long midBet;

    public SingleBetCasinoGame(String gameName, long minBet, long midBet, long maxBet) {
        super(gameName, minBet, maxBet);
        this.midBet = midBet;
        this.currentSelectedBet = getMinTierBet();
    }

    public final long getMidBet() {
        return this.midBet;
    }

    /**
     * UI ACTION: Player clicks a bet button (e.g., "Min Bet", "Mid Bet", "Max Bet").
     * Saves the bet if it matches one of the betting options.
     */
    public final void setCurrentBet(long amount) {
        if (amount == getMinTierBet() || amount == this.midBet || amount == getMaxTierBet()) {
            this.currentSelectedBet = amount;
        } else {
            System.out.println("[" + getGameName() + "] Selection Rejection: " + amount + " is not a valid tier.");
        }
    }

    protected long getCurrentSelectedBet() {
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