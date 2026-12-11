package it.unicam.cs.mpgc.rpg129547.casinoservices.core;

import it.unicam.cs.mpgc.rpg129547.models.Player;
import it.unicam.cs.mpgc.rpg129547.services.player.GamblingManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Base class for games with multiple bets (Roulette, Blackjack, etc).
 * Manages the bets on the table, the instant wallet charge, and refunds.
 *
 * @param <T> the type of the betting options of the game.
 */
public abstract class MultiBetCasinoGame<T> extends CasinoGame {

    // Bets currently placed on the table
    private final List<Bet<T>> activeBets = new ArrayList<>();

    // Total value of all chips currently sitting on the table board
    private long totalAccumulatedChipsOnTable = 0;

    public MultiBetCasinoGame(String gameName, Tier initialTier) {
        super(gameName, initialTier);
    }

    /**
     * UI ACTION: Player clicks/drags a chip onto a table option (e.g., "Red" or a number).
     * Deducts chips from wallet. If the table rejects the placement, refunds the player instantly.
     */
    public final boolean placeMultiBet(Player player, Object rawBetData, long chips) {
        // 1. Convert the raw data into the betting option of the game.
        T betOption = parseBetOption(rawBetData);
        if (betOption == null || chips <= 0 || !canPlaceBets()) {
            return false;
        }

        // 2. Stop if the player is broke.
        if (!GamblingManager.removeChips(player, chips)) {
            return false;
        }

        // 3. Registers the bet on the table.
        long chipsAccepted = this.registerBet(betOption, chips);

        // ROLLBACK: If the table can't register the bet, refunds the player immediately.
        if (chipsAccepted <= 0) {
            GamblingManager.addChips(player, chips);
            return false;
        } else if (chipsAccepted != chips) {
            GamblingManager.addChips(player, chips - chipsAccepted);
        }

        this.totalAccumulatedChipsOnTable += chipsAccepted;
        return true;
    }

    /**
     * Registers the chips on the bet of the option, handling the table limits.
     * A new bet must reach the minimum of the tier, and the total of a bet is clamped to the maximum.
     *
     * @return the exact amount of chips accepted on the table (0 if rejected).
     */
    private long registerBet(T betOption, long chips) {
        // 1. Check if this specific bet option already exists on the table
        Bet<T> matchingBet = searchBet(betOption);
        long chipsAlreadyBet = (matchingBet != null) ? matchingBet.getChipsPlaced() : 0L;

        // 2. If it's a new bet placement, it MUST meet the minimum Tier bet
        if (matchingBet == null && chips < currentTier.getMinBet()) {
            System.out.println("[" + getGameName() + "] Bet rejected: New placement must be at least " + currentTier.getMinBet());
            return 0L;
        }

        // 3. Accept only the chips that fit under the table max limit
        long acceptedChips = Math.min(chips, currentTier.getMaxBet() - chipsAlreadyBet);
        if (acceptedChips <= 0) {
            return 0L;
        }

        // 4. Create the bet or update the existing one
        if (matchingBet == null) {
            activeBets.add(new Bet<>(betOption, acceptedChips));
        } else {
            matchingBet.addChips(acceptedChips);
        }
        return acceptedChips;
    }

    /**
     * Searches for an active bet matching the option.
     * @return the matching bet or null if there isn't one.
     */
    private Bet<T> searchBet(T betOption) {
        for (Bet<T> bet : activeBets) {
            if (bet.getGameType().equals(betOption)) {
                return bet;
            }
        }
        return null;
    }

    /**
     * UI ACTION: Player clicks "CLEAR BETS".
     * Refunds the player's wallet and removes the bets from the table.
     */
    public final void clearMultiBetsAndRefund(Player player) {
        // Games with a multi-step round can lock the bets once the round has started.
        if (!canClearBets()) {
            return;
        }

        // Refund only if there are actual chips on the table
        if (this.totalAccumulatedChipsOnTable > 0) {
            refundPlayer(player, this.totalAccumulatedChipsOnTable);
            this.totalAccumulatedChipsOnTable = 0;
        }
        this.activeBets.clear();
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
        // Block execution if the player hasn't placed any chips on the table
        if (this.totalAccumulatedChipsOnTable == 0) {
            System.out.println("[" + getGameName() + "] Cannot play: No chips on the table!");
            return false;
        }

        // Saves the total chips bet (to calculate the earnings) and resets the counter.
        long finalRoundBet = this.totalAccumulatedChipsOnTable;
        this.totalAccumulatedChipsOnTable = 0;

        // Starts the game round, then clears the table for the next one.
        boolean played = executeGameRound(player, finalRoundBet);
        this.activeBets.clear();
        return played;
    }

    /**
     * @return the bets currently on the table, for the game logic.
     */
    protected final List<Bet<T>> getActiveBets() {
        return Collections.unmodifiableList(activeBets);
    }

    // ====================================================================================
    // HOOKS FOR GAMES WITH A MULTI-STEP ROUND
    // ====================================================================================

    /**
     * Tells if new bets can still be placed. Always true by default.
     */
    protected boolean canPlaceBets() {
        return true;
    }

    /**
     * Tells if the bets can still be refunded and cleared. Always true by default.
     */
    protected boolean canClearBets() {
        return true;
    }

    /**
     * Adds chips wagered during the round (double down, split) to the round total,
     * so the net outcome is calculated on the real amount bet.
     */
    protected final void addToRoundBet(long extraChips) {
        this.totalAccumulatedChipsOnTable += extraChips;
    }

    // ====================================================================================
    // ABSTRACT METHOD FOR THE ACTUAL GAME
    // ====================================================================================

    /**
     * Converts the raw data of the UI into the betting option of the game.
     *
     * @return the betting option, or null if the data is not valid.
     */
    protected abstract T parseBetOption(Object rawBetData);
}