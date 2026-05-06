package it.unicam.cs.mpgc.rpg129547.casinoservices.core;

import it.unicam.cs.mpgc.rpg129547.models.Player;
import it.unicam.cs.mpgc.rpg129547.services.GamblingManager;
import it.unicam.cs.mpgc.rpg129547.services.LuckManager;
import it.unicam.cs.mpgc.rpg129547.services.SurvivalManager;

/**
 * Abstract class representing a playable casino game in the RPG.
 * Coordinates bet validation, chip transaction, hunger/thirst modifications, luck evaluation, and payout distribution.
 */
public abstract class CasinoGame implements PlayableGame
{

    private final String gameName;
    private final int minBet;

    /**
     * Initializes the casino game with its name and base minimum bet.
     *
     * @param gameName the name of the game.
     * @param minBet   the base minimum bet allowed.
     */
    public CasinoGame(String gameName, int minBet) {
        this.gameName = gameName;
        this.minBet = minBet;
    }

    public String getGameName() {
        return gameName;
    }

    /**
     * Executes a complete round of the game.
     * Coordinates the game lifecycle:
     * 1. Validates the bet (Must be the minimum, medium or max amount specified by the Tier of the game).
     * 2. Deducts the bet amount from the player's chip balance.
     * 3. Evaluates the player's active luck influence.
     * 4. Runs the specific game using the evaluated luck.
     * 5. Consumes player's vital stats (hunger/thirst) post-game.
     * 6. Awards any final winnings.
     *
     * @param player    the playing character.
     * @param betAmount the amount of chips bet.
     * @return true if the game round was successfully played, false otherwise.
     */
    @Override
    public final boolean play(Player player, int betAmount) {
        int minBet = this.minBet;
        int mediumBet = this.minBet * 2;
        int maxBet = this.minBet * 3;

        // 1. Validate the bet tier
        if (betAmount != minBet && betAmount != mediumBet && betAmount != maxBet) {
            System.out.println("[" + gameName + "] Invalid bet! Allowed bets: "
                    + minBet + ", " + mediumBet + ", or " + maxBet + ".");
            return false;
        }

        // 2. Try to withdraw the chips from the player's wallet
        if (!GamblingManager.removeChips(player, betAmount)) {
            System.out.println("[" + gameName + "] Transaction failed: Insufficient chips.");
            return false;
        }

        // 3. Dynamically evaluate player's luck before playing
        LuckManager.LuckOutcome luck = LuckManager.evaluateLuck(player);

        // 4. Run the Core Game Logic using the calculated luck modifier
        PlayableGame.GameResult result = runGameLogic(player, betAmount, luck);

        // 5. Apply physical strain (hunger & thirst consumption) after the game round is over.
        //    If vital stats drop to 0, HP loss is handled by the SurvivalManager.
        SurvivalManager.decreaseEntityHunger(player, getHungerCost());
        SurvivalManager.decreaseEntityThirst(player, getThirstCost());

        // 6. Deposit payout if the player won
        int payout = result.payoutAmount();
        if (payout > 0) {
            GamblingManager.addChips(player, payout);
        }

        // 7. Output result description
        System.out.println("[" + gameName + "] " + result.outcomeDescription());
        return true;
    }

    /**
     * Game classes must implement this method to handle their specific rules,
     * using the injected luck modifier to alter probabilities.
     *
     * @param player    the playing character.
     * @param betAmount the validated bet amount.
     * @param luck      the active luck modification for this round.
     * @return a {@link PlayableGame.GameResult} containing the payout and description.
     */
    protected abstract PlayableGame.GameResult runGameLogic(Player player, int betAmount, LuckManager.LuckOutcome luck);

    /**
     * Theese methods specifie the amount of hunger/thirst lost after playing a round of this game.
     * Actual games should override this to customize the physical strain (longer games should cost more).
     *
     * @return the hunger/thirst cost of a single round. Default is 2 for both.
     */
    protected int getHungerCost() {
        return 2;
    }
    protected int getThirstCost() {
        return 2;
    }
}