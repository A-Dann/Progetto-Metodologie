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
public class Roulette extends MultiBetCasinoGame {

    // ====================================================================================
    // 1. GAME CONFIGURATION & STATE
    // ====================================================================================

    private final Random random = new Random();
    private final RoulettePayTable payTable;
    private final CasinoLuckEngine luckEngine; // Injected Engine
    
    // Container for active bets placed on the table
    private final List<Bet<RouletteBetOption>> activeBets = new ArrayList<>();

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
     * Registers a validated bet on the active board, automatically handling table limit restrictions.
     * This method wraps the raw bet info into standard RouletteBetOption records,
     * checks if an identical bet already exists, and adds the chip bet to it.
     * If the new total exceeds the maximum table limit allowed, the bet is clamped to the limit.
     *
     * @param rawBetData the raw data of the bet.
     * @param chipsBet      the amount of chips of this bet.
     * @return the exact amount of chips successfully registered and accepted on the board (0 if rejected).
     */
    @Override
    protected long registerBetOnBoard(Object rawBetData, long chipsBet) {
        // 1. Wrap the data in the official RouletteBetOption
        RouletteBetOption currentBetOption = wrapBetOption(rawBetData);

        // Reject the bet if it couldn't bet wrapped (raw data was wrong)
        if(currentBetOption == null)
            return 0L;

        // 2. Check if this specific bet option already exists on the board
        Bet<RouletteBetOption> matchingBet = searchBet(currentBetOption);
        long chipsAlreadyBet = (matchingBet != null) ? matchingBet.getChipsPlaced() : 0L;

        // 3. If it's a new bet placement, it MUST meet the minimum Tier bet
        if (matchingBet == null && chipsBet < currentTier.getMinBet()) {
            System.out.println("[" + getGameName() + "] Bet rejected: New placement on this option must be at least " + currentTier.getMinBet());
            return 0L; // Complete rejection, MultiBetCasinoGame will handle the refund
        }

        // 4. Calculate accepted chips via helper and reject if limit is hit
        long acceptedChips = calculateAcceptedChips(matchingBet, chipsBet);
        if (acceptedChips <= 0) {
            return 0L;
        }

        // 5. Register or update the bet on the board
        if (matchingBet == null) {
            matchingBet = createActiveBet(currentBetOption, acceptedChips);
        }else
        {
            applyChipsToBet(matchingBet, acceptedChips);
        }

        return acceptedChips;
    }

    // ====================================================================================
    // PRIVATE HELPER METHODS
    // ====================================================================================

    /**
     * Validates and converts the raw data into a structured RouletteBetOption record.
     * @return the BetOption type or Null in case of errors.
     */
    private RouletteBetOption wrapBetOption(Object rawBetData) {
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

    /**
     * Searches for an active bet matching the BetOption
     * @return the matching bet or null if there isn't one.
     */
    private Bet<RouletteBetOption> searchBet(RouletteBetOption betOption) {
        for (Bet<RouletteBetOption> bet : this.activeBets)
        {
            if (bet.getGameType().equals(betOption))
            {
                return bet;
            }
        }
        return null;
    }

    /**
     * Creates and returns a new empty bet.
     */
    private Bet<RouletteBetOption> createActiveBet(RouletteBetOption betOption, long chips) {
        Bet<RouletteBetOption> newBet = new Bet<>(betOption, chips);
        this.activeBets.add(newBet);
        return newBet;
    }

    /**
     * Calculates how many of the chips bet can be accepted based on the table's max limit.
     *
     * @param activeBet the bet to update.
     * @param chips     the amount of chips the player is trying to add.
     * @return the exact amount of chips successfully accepted.
     */
    private long calculateAcceptedChips(Bet<RouletteBetOption> activeBet, long chips) {
        long oldBetChips = (activeBet != null) ? activeBet.getChipsPlaced() : 0L;
        long currentChips = oldBetChips + chips;

        // If the current total of chips surpasses the limit, clamp it and calculate the accepted amount of chips
        if (currentChips > currentTier.getMaxBet()) {
            return currentTier.getMaxBet() - oldBetChips;
        }

        // If it doesn't exceed the limit, we accept all the chips
        return chips;
    }

    /**
     * Updates the bet data structure, forcing a clamp if the limit is hit.
     */
    private void applyChipsToBet(Bet<RouletteBetOption> betSelected, long amount){
        betSelected.addChips(amount);
    }

    //------------------------------------------------------------------------------//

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
        for (Bet<RouletteBetOption> bet : activeBets) {
            RouletteBetOption betType = bet.getGameType();

            // Payout and win evaluation is entirely delegated to the Paytable
            boolean isWin = (payTable != null) && payTable.evaluateBet(bet, winningNumber);

            String betDetails = (betType.type() == RouletteBetOption.BetType.SINGLE_NUMBER)
                    ? "Single Number #" + betType.chosenNumber()
                    : betType.type().getDescription();

            if (isWin) {
                // Calculate the specific winning amount of this bet
                long winAmount = bet.getChipsPlaced() * payTable.getMultiplier(bet);

                // Update the cumulative payout
                totalPayout = addPayoutToTotal(bet, totalPayout);

                summary.append("   -> WIN: ").append(bet.getChipsPlaced()).append(" chips on [")
                        .append(betDetails).append("] paid ").append(winAmount).append(" chips!\n");
            } else {
                summary.append("   -> LOSS: ").append(bet.getChipsPlaced()).append(" chips on [")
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
    private long addPayoutToTotal(Bet<RouletteBetOption> bet, long totalPayout) {
        if (payTable == null) return totalPayout;
        int multiplier = payTable.getMultiplier(bet);
        long winAmount = bet.getChipsPlaced() * multiplier;
        return totalPayout + winAmount;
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
                    if (payTable.evaluateBet(targetBet, num)) {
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