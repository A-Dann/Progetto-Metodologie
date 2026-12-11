package it.unicam.cs.mpgc.rpg129547.casinoservices.roulette;

import it.unicam.cs.mpgc.rpg129547.casinoservices.core.*;
import it.unicam.cs.mpgc.rpg129547.models.Player;
import it.unicam.cs.mpgc.rpg129547.services.player.LuckManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * European Roulette (0-36) supporting multiple simultaneous bets.
 * Acts solely as the core game engine, coordinating bets, spins, and payouts.
 * It is completely decoupled from concrete betting categories and delegates luck to CasinoLuckEngine.
 */
public class Roulette extends MultiBetCasinoGame<RouletteBetOption> {

    // ====================================================================================
    // 1. GAME CONFIGURATION & STATE
    // ====================================================================================

    private final Random random = new Random();
    private final RoulettePayTable payTable;
    private final CasinoLuckEngine luckEngine; // Injected Engine

    /**
     * Constructor initializing the Roulette engine with its tier configuration,
     * its dedicated external payTable, and the centralized luck engine.
     *
     * @param initialTier the tier in which the game opens on.
     * @param payTable    the external payTable containing the game rules and multipliers.
     * @param luckEngine  the centralized engine managing casino luck configurations.
     */
    public Roulette(Tier initialTier, RoulettePayTable payTable, CasinoLuckEngine luckEngine) {
        super(initialTier.getTierName() + " Roulette", initialTier);

        this.payTable = payTable;
        this.luckEngine = luckEngine;
    }

    // ====================================================================================
    // 2. BETTING MANAGEMENT
    // ====================================================================================

    /**
     * Validates and converts the raw data into a structured RouletteBetOption record.
     * @return the BetOption type or Null in case of errors.
     */
    @Override
    protected RouletteBetOption parseBetOption(Object rawBetData) {
        // Validate if the data is a valid Roulette number
        if (rawBetData instanceof Integer chosenNumber) {
            try {
                return new RouletteBetOption(chosenNumber);
            } catch (IllegalArgumentException e) {
                return null;
            }
        }
        // Validate if the data is a valid Roulette group
        if (rawBetData instanceof RouletteBetOption.BetType betType) {
            try {
                return new RouletteBetOption(betType);
            } catch (IllegalArgumentException e) {
                return null;
            }
        }
        return null;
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
        if (getActiveBets().isEmpty()) {
            return new GameResult(0L, "Error: No bets were placed on the table!");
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

        long totalPayout = 0L;

        // Process every individual bet on the table
        for (Bet<RouletteBetOption> bet : getActiveBets()) {
            RouletteBetOption betType = bet.getGameType();

            // Payout and win evaluation is entirely delegated to the Paytable
            long payout = payTable.getPayout(new RoulettePayTable.Outcome(betType, winningNumber), bet.getChipsPlaced());

            String betDetails = (betType.type() == RouletteBetOption.BetType.SINGLE_NUMBER)
                    ? "Single Number #" + betType.chosenNumber()
                    : betType.type().getDescription();

            if (payout > 0) {
                // Update the cumulative payout
                totalPayout += payout;

                summary.append("   -> WIN: ").append(bet.getChipsPlaced()).append(" chips on [")
                        .append(betDetails).append("] paid ").append(payout).append(" chips!\n");
            } else {
                summary.append("   -> LOSS: ").append(bet.getChipsPlaced()).append(" chips on [")
                        .append(betDetails).append("]\n");
            }
        }

        return new GameResult(totalPayout, summary.toString().trim());
    }

    /**
     * Spins the wheel using a double-filter luck system loaded from {@link CasinoLuckEngine}.
     * The luck mechanic is applied through two sequential filters:
     * Croupier Intervention: Determines if the croupier attempts to nudge the ball.
     * Precision:             Determines if the nudge succeeds based on the bet type
     * (single numbers are harder to hit than group bets like Red/Black).
     * If the intervention succeeds, the croupier randomly targets one of the player's active bets.
     * This self-balancing mechanic ensures that players cannot guarantee massive wins by spamming
     * multiple different bets on the table.
     * If no bets are placed, or if any filter fails, a 100% fair random spin is executed.
     *
     * @param luck the player's luck outcome from {@link LuckManager}.
     * @return the winning {@link RouletteNumber}.
     */
    public RouletteNumber spin(LuckManager.LuckOutcome luck) {
        RouletteNumber[] numbers = RouletteNumber.values();

        // If there are no active bets on the table, perform a 100% fair spin
        List<Bet<RouletteBetOption>> activeBets = getActiveBets();
        if (activeBets.isEmpty()) {
            return numbers[random.nextInt(numbers.length)];
        }

        // Safety check, if something didn't load spins normally
        if (payTable == null || luckEngine == null) {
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
                    if (payTable.isWin(targetBet.getGameType(), num)) {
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
}