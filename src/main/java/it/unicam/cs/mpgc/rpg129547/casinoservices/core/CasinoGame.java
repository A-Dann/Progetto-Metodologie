package it.unicam.cs.mpgc.rpg129547.casinoservices.core;

import it.unicam.cs.mpgc.rpg129547.models.Player;
import it.unicam.cs.mpgc.rpg129547.services.player.LuckManager;
import it.unicam.cs.mpgc.rpg129547.services.player.SurvivalManager;
import it.unicam.cs.mpgc.rpg129547.services.player.GamblingManager;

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
    public record GameResult(long payoutAmount, String outcomeDescription) {}

    private final String gameName;
    protected Tier currentTier;

    public CasinoGame(String gameName, Tier currentTier) {
        this.gameName = gameName;
        this.currentTier = currentTier;
    }

    public final String getGameName() {
        return gameName;
    }

    public String getTierName(){
        return this.currentTier.getTierName();
    }

    /**
     * Core execution of a single game round.
     *
     * @param player        The active playing entity executing the round.
     * @param totalRoundBet The finalized aggregate value of chips risked during this round.
     * @return true if the lifecycle completed successfully; false otherwise.
     */
    protected final boolean executeGameRound(Player player, long totalRoundBet) {
        // 1. Evaluate the player's luck for the round
        LuckManager.LuckOutcome luck = LuckManager.evaluateLuck(player);

        // 2. Lets the game return the result of the round
        GameResult result = runGameLogic(player, luck);

        // 3. Survival Strain: Apply physical degradation for time spent playing
        SurvivalManager.decreaseEntityHunger(player, getHungerCost());
        SurvivalManager.decreaseEntityThirst(player, getThirstCost());

        // 4. Adds chips to the player's wallet if the round results in a win
        long payout = result.payoutAmount();
        if (payout > 0) {
            GamblingManager.addChips(player, payout);
        }

        // 5. Post-round metrics: Calculate the earnings and trace confirmation
        long earnings = payout - totalRoundBet;
        System.out.println("[" + gameName + "] Total Wagered: " + totalRoundBet + " | Net Outcome: " + earnings);
        System.out.println("[" + gameName + "] " + result.outcomeDescription());
        return true;
    }

    /**
     * UI ACTION: Changes the current table tier when triggered.
     * Updates the game limits dynamically and resets any active bets on the layout to prevent exploits.
     *
     * @param player     The active playing entity requesting the tier change.
     * @param targetTier The specific tier selected by the user.
     * @return true always, as tier access validation is handled strictly by the UI layer.
     */
    public final boolean changeTableTier(Player player, Tier targetTier) {
        // 1. Safety reset: Refund and clear active layout bets if it's a multi-bet game
        if (this instanceof MultiBetCasinoGame multiGame) {
            multiGame.clearMultiBetsAndRefund(player);
        }

        // 2. Dynamic limit synchronization using the concrete setters
        this.currentTier = targetTier;

        // 3. Default selection adjustment if it's a quick-button single bet game
        if (this instanceof SingleBetCasinoGame singleGame) {
            singleGame.setCurrentBet(targetTier.getMinBet());
        }

        System.out.println("[" + gameName + "] Table switched successfully! Welcome to the " + targetTier.getTierName() + ".");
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