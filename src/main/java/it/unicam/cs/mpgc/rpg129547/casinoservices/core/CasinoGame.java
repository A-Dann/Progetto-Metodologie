package it.unicam.cs.mpgc.rpg129547.casinoservices.core;

import it.unicam.cs.mpgc.rpg129547.models.Player;
import it.unicam.cs.mpgc.rpg129547.services.LuckManager;
import it.unicam.cs.mpgc.rpg129547.services.SurvivalManager;
import it.unicam.cs.mpgc.rpg129547.services.GamblingManager;

/**
 * Base lifecycle controller for all casino games.
 * Core abstract layer that unifies the common gaming sequences including luck evaluation,
 * custom mathematical game logic execution, survival vital costs, and financial payout routing.
 */
public abstract class CasinoGame
{
    /**
     * Represents the generic outcome of any playable casino game.
     */
    public record GameResult(int payoutAmount, String outcomeDescription) {}

    private final String gameName;
    private final int minBet;
    private final int maxBet;

    public CasinoGame(String gameName, int minBet, int maxBet) {
        this.gameName = gameName;
        this.minBet = minBet;
        this.maxBet = maxBet;
    }

    public final String getGameName() {
        return gameName;
    }

    public int getMinBet() {
        return minBet;
    }

    public int getMaxBet() {
        return maxBet;
    }

    /**
     * Enforces safety boundaries by ensuring the bet falls within the legal table limits.
     * Prevents exploits such as negative bets or balance overflows.
     */
    protected final boolean isValidBetTier(int amount) {
        if (amount >= minBet && amount <= maxBet) {
            return true;
        }
        System.out.println("[" + gameName + "] Bet Rejection: Wager (" + amount + ") must be between " + minBet + " and " + maxBet);
        return false;
    }

    /**
     * Core execution of a single game round.
     *
     * @param player        The active playing entity executing the round.
     * @param totalRoundBet The finalized aggregate value of chips risked during this round.
     * @return true if the lifecycle completed successfully; false otherwise.
     */
    protected final boolean executeGameRound(Player player, int totalRoundBet) {
        // 1. Evaluate the player's luck for the round
        LuckManager.LuckOutcome luck = LuckManager.evaluateLuck(player);

        // 2. Lets the game return the result of the round
        GameResult result = runGameLogic(player, luck);

        // 3. Survival Strain: Apply physical degradation for time spent playing
        SurvivalManager.decreaseEntityHunger(player, getHungerCost());
        SurvivalManager.decreaseEntityThirst(player, getThirstCost());

        // 4. Adds chips to the player's wallet if the round results in a win
        int payout = result.payoutAmount();
        if (payout > 0) {
            GamblingManager.addChips(player, payout);
        }

        // 5. Post-round metrics: Calculate the earnings and trace confirmation
        int earnings = payout - totalRoundBet;
        System.out.println("[" + gameName + "] Total Wagered: " + totalRoundBet + " | Net Outcome: " + earnings);
        System.out.println("[" + gameName + "] " + result.outcomeDescription());
        return true;
    }

    // ====================================================================================
    // ABSTRACT METHODS FOR CONCRETE-CLASSES
    // ====================================================================================

    /**
     * Action to trigger a round of this game.
     */
    public abstract boolean play(Player player);

    /**
     * Runs the game's unique core logic and rules.
     * This inner game logic runs completely independently of the bet,
     * evaluating rounds using only the player's context and environmental luck factors.
     *
     * @param player The active playing entity executing the game logic.
     * @param luck   The environmental luck outcome and statistical multipliers calculated for this round.
     * @return A GameResult object containing the finalized payout amount and the descriptive log trace.
     */
    protected abstract GameResult runGameLogic(Player player, LuckManager.LuckOutcome luck);

    public abstract int getHungerCost();
    public abstract int getThirstCost();
}