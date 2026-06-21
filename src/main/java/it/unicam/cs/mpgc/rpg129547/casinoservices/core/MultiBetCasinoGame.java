package it.unicam.cs.mpgc.rpg129547.casinoservices.core;

import it.unicam.cs.mpgc.rpg129547.models.Player;
import it.unicam.cs.mpgc.rpg129547.services.player.GamblingManager;

/**
 * Base class for games with multiple bets (Roulette, Blackjack, etc).
 * Manages chip accumulation on the layout, instant wallet charge, and refunds.
 */
public abstract class MultiBetCasinoGame extends CasinoGame {

    // Total value of all chips currently sitting on the table board
    private long totalAccumulatedChipsOnTable = 0;

    public MultiBetCasinoGame(String gameName, long minBet, long maxBet) {
        super(gameName, minBet, maxBet);
    }

    /**
     * UI ACTION: Player clicks/drags a chip onto a table option (e.g., "Red" or a number).
     * Deducts chips from wallet. If the layout rejects the placement, refunds the player instantly.
     */
    public final boolean placeMultiBet(Player player, Object betOption, long chips) {
        // Stop if the player is broke.
        if (!GamblingManager.removeChips(player, chips)) {
            return false;
        }

        // Tells the game to register the bet.
        long chipsAccepted = this.registerBetOnBoard(betOption, chips);

        // ROLLBACK: If the game can't register the bet, refunds the player immediately.
        if (chipsAccepted <= 0) {
            GamblingManager.addChips(player, chips);
            return false;
        } else if (chipsAccepted != chips)
        {
            long chipsNotAccepted = chips - chipsAccepted;
            GamblingManager.addChips(player, chipsNotAccepted);
        }

        this.totalAccumulatedChipsOnTable += chipsAccepted;
        return true;
    }

    /**
     * UI ACTION: Player clicks "CLEAR BETS".
     * Refunds the player's wallet and resets the in-Game bets.
     */
    public final void clearMultiBetsAndRefund(Player player) {
        // Refund only if there are actual chips on the board
        if (this.totalAccumulatedChipsOnTable > 0) {
            refundPlayer(player,  this.totalAccumulatedChipsOnTable);
            this.totalAccumulatedChipsOnTable = 0;
        }
        // Clears the in-Game bets.
        this.clearRegisteredBets();
    }

    public void refundPlayer(Player player, long amount) {
        GamblingManager.addChips(player, amount);
    }

    /**
     * UI ACTION: The player clicks "START".
     * Locks the bets on the table and launches the game engine to start the round.
     */
    @Override
    public final boolean play(Player player) {
        // Block execution if the player hasn't placed any chips on the board
        if (this.totalAccumulatedChipsOnTable == 0) {
            System.out.println("[" + getGameName() + "] Cannot play: No chips on the table!");
            return false;
        }

        // Saves the total chips bet (to calculate the earnings) and resets the counter.
        long finalRoundBet = this.totalAccumulatedChipsOnTable;
        this.totalAccumulatedChipsOnTable = 0;

        // Starts the game round.
        return executeGameRound(player, finalRoundBet);
    }

    // ====================================================================================
    // ABSTRACT METHODS FOR THE ACTUAL GAME
    // ====================================================================================

    /**
     * Tell the actual game to save this bet.
     */
    protected abstract long registerBetOnBoard(Object betOption, long chips);

    /**
     * Tell the actual game to clear its bets.
     */
    protected abstract void clearRegisteredBets();
}