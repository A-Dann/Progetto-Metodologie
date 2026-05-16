package it.unicam.cs.mpgc.rpg129547.casinoservices.roulette;

import it.unicam.cs.mpgc.rpg129547.casinoservices.core.*;
import it.unicam.cs.mpgc.rpg129547.models.Player;
import it.unicam.cs.mpgc.rpg129547.services.LuckManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * European Roulette (0-36) supporting multiple simultaneous bets.
 * Acts solely as the core game engine, coordinating bets, spins, and payouts.
 * It is completely decoupled from concrete betting categories and delegates luck to CasinoLuckEngine.
 */
public class Roulette extends MultiBetCasinoGame {

    // ====================================================================================
    // 1. GAME CONFIGURATION & STATE
    // ====================================================================================

    private final Random random = new Random();
    private final SlotTier tier;
    private final RoulettePaytable paytable;
    private final CasinoLuckEngine luckEngine; // Injected Engine

    // Container for active bets placed on the table
    private final List<Bet<RouletteBetOption>> activeBets = new ArrayList<>();

    /**
     * Constructor initializing the Roulette engine with its tier configuration,
     * its dedicated external paytable, and the centralized luck engine.
     *
     * @param tier       the slot tier defining betting limits.
     * @param paytable   the external paytable containing the game rules and multipliers.
     * @param luckEngine the centralized engine managing casino luck configurations.
     */
    public Roulette(SlotTier tier, RoulettePaytable paytable, CasinoLuckEngine luckEngine) {
        super(
                tier.name() + " Roulette",
                tier.getMinBet(),
                tier.getMaxBet() );
        this.tier = tier;
        this.paytable = paytable;
        this.luckEngine = luckEngine;
    }

    // ====================================================================================
    // 2. BETTING MANAGEMENT
    // ====================================================================================

    /**
     * Registers a validated a bet on the active bets.
     *
     * @param betOption the betting option (must be an instance of RouletteBetOption).
     * @param chips     the amount of chips allocated to this specific bet.
     * @return true if the bet was successfully registered on the board, false otherwise.
     */
    @Override
    protected boolean registerBetOnBoard(Object betOption, int chips) {
        if (betOption instanceof RouletteBetOption bet) {
            this.activeBets.add(new Bet<>(bet, chips));
            return true;
        }
        return false;
    }

    /**
     * Adds a straight-up single number bet to the active round.
     * Uses the specialized constructor of RouletteBetOption (accepting only the chosen number).
     *
     * @param chosenNumber the specific number targeted (0-36).
     * @param chips        the amount of chips allocated to this bet.
     */
    public boolean createSingleNumberBet(Player player, int chosenNumber, int chips) {
        RouletteBetOption betOption = new RouletteBetOption(chosenNumber);
        return this.placeMultiBet(player, betOption, chips); // Passa dalla madre per scalare i soldi!
    }

    /**
     * Adds a basic group bet to the active round (Colors, High/Low, Even/Odd, etc).
     * Uses the specialized constructor of RouletteBetOption (accepting only the BetType).
     *
     * @param betType the category of the group bet.
     * @param chips   the amount of chips allocated to this bet.
     */
    public boolean createGroupBet(Player player, RouletteBetOption.BetType betType, int chips) {
        RouletteBetOption betOption = new RouletteBetOption(betType);
        return this.placeMultiBet(player, betOption, chips);
    }

    /**
     * Clears all currently placed bets from the table.
     */
    @Override
    public void clearRegisteredBets() {
        this.activeBets.clear();
    }

    // ====================================================================================
    // 3. CORE GAME LOOP (THE SPIN)
    // ====================================================================================

    /**
     * Executes the wheel spin, processes all active bets through the Paytable,
     * and outputs the final combined result to the parent class.
     */
    @Override
    protected GameResult runGameLogic(Player player, LuckManager.LuckOutcome luck) {
        // Check to ensure that bets are placed
        if (activeBets.isEmpty()) {
            return new GameResult(0, "Error: No bets were placed on the table!");
        }

        // Spin the wheel using the luck modifier
        RouletteNumber winningNumber = this.spin(luck);

        // Prepare the detailed summary report of the round
        StringBuilder summary = new StringBuilder();
        summary.append("The ball landed on: [")
                .append(winningNumber.getValue())
                .append(" ")
                .append(winningNumber.getColor())
                .append("]\n");

        int totalPayout = 0;

        // Process every individual bet on the table
        for (Bet<RouletteBetOption> bet : activeBets) {
            RouletteBetOption betType = bet.getGameType();

            // Payout and win evaluation is entirely delegated to the Paytable
            boolean isWin = paytable.evaluateBet(bet, winningNumber);

            String betDetails = (betType.type() == RouletteBetOption.BetType.SINGLE_NUMBER)
                    ? "Single Number #" + betType.chosenNumber()
                    : betType.type().getDescription();

            if (isWin) {
                // Calculate the specific winning amount of this bet
                int winAmount = bet.chipsPlaced() * paytable.getMultiplier(bet);

                // Update the cumulative payout
                totalPayout = addPayoutToTotal(bet, totalPayout);

                summary.append("   -> WIN: ").append(bet.chipsPlaced()).append(" chips on [")
                        .append(betDetails).append("] paid ").append(winAmount).append(" chips!\n");
            } else {
                summary.append("   -> LOSS: ").append(bet.chipsPlaced()).append(" chips on [")
                        .append(betDetails).append("]\n");
            }
        }

        clearRegisteredBets();

        return new GameResult(totalPayout, summary.toString().trim());
    }

    /**
     * Calculates the payout for a winning bet and adds it to the running total.
     *
     * @param bet         the bet placed by the player.
     * @param totalPayout the current accumulated payout.
     * @return the updated total payout.
     */
    private int addPayoutToTotal(Bet<RouletteBetOption> bet, int totalPayout) {
        int multiplier = paytable.getMultiplier(bet);
        int winAmount = bet.chipsPlaced() * multiplier;
        return totalPayout + winAmount;
    }

    /**
     * Spins the wheel using a double-filter luck system loaded from {@link CasinoLuckEngine}.
     * The luck mechanic is applied through two sequential filters:
     * Croupier Intervention: Determines if the croupier attempts to nudge the ball.
     * Precision:             Determines if the nudge succeeds based on the bet type
     * (single numbers are harder to hit than group bets like Red/Black).
     *
     * If the intervention succeeds, the croupier randomly targets one of the player's active bets.
     * This self-balancing mechanic ensures that players cannot guarantee massive wins by spamming
     * multiple different bets on the table.
     *
     * If no bets are placed, or if any filter fails, a 100% fair random spin is executed.
     *
     * @param luck the player's luck outcome from {@link LuckManager}.
     * @return the winning {@link RouletteNumber}.
     */
    public RouletteNumber spin(LuckManager.LuckOutcome luck) {
        RouletteNumber[] numbers = RouletteNumber.values();

        // If there are no active bets on the table, perform a 100% fair spin
        if (activeBets.isEmpty()) {
            return numbers[random.nextInt(numbers.length)];
        }

        // 1. Fetch the specific luck configuration for Roulette
        RouletteLuckConfig config = luckEngine.getRouletteConfig(luck);
        int interventionChance = config.interventionChance();

        // ==========================================
        // FILTER 1: Croupier Intervention Decision
        // ==========================================
        if (interventionChance > 0 && random.nextInt(100) <= interventionChance) {

            // Randomly selects one of the active bets to manipulate
            Bet<RouletteBetOption> targetBet = activeBets.get(random.nextInt(activeBets.size()));
            RouletteBetOption betOption = targetBet.getGameType();

            // ==========================================
            // FILTER 2: Precision (Nudge Chance)
            // ==========================================
            int nudgeChance = (betOption.type() == RouletteBetOption.BetType.SINGLE_NUMBER) ?
                    config.singleNumberPrecision() : config.otherBetsPrecision();

            // The Croupier attempts the precision nudge; if successful, forces a win on the target bet
            if (random.nextInt(100) < nudgeChance) {
                List<RouletteNumber> winningOptions = new ArrayList<>();
                for (RouletteNumber num : numbers) {
                    if (paytable.evaluateBet(targetBet, num)) {
                        winningOptions.add(num);
                    }
                }

                // Selects one of the winning numbers associated with the targeted bet
                if (!winningOptions.isEmpty()) {
                    return winningOptions.get(random.nextInt(winningOptions.size()));
                }
            }
        }

        // ==========================================
        // DEFAULT CASE: 100% Fair Spin
        // ==========================================
        return numbers[random.nextInt(numbers.length)];
    }

    // ====================================================================================
    // 4. OVERRIDES (PHYSICAL STRAIN)
    // ====================================================================================

    @Override
    public int getHungerCost() {
        return 3;
    }

    @Override
    public int getThirstCost() {
        return 2;
    }
}