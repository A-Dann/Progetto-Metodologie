package it.unicam.cs.mpgc.rpg129547.casinoservices;

import it.unicam.cs.mpgc.rpg129547.models.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * European Roulette (0-36) supporting multiple simultaneous bets.
 * Acts solely as the core game engine, coordinating bets, spins, and payouts.
 * It is completely decoupled from concrete betting categories and number/color mappings.
 */
public class Roulette extends CasinoGame {

    // ====================================================================================
    // 1. GAME CONFIGURATION & STATE
    // ====================================================================================

    private final Random random = new Random();
    private final SlotTier tier;
    private final RoulettePaytable paytable;

    // Container for active bets placed on the table
    private final List<Bet<RouletteBetOption>> activeBets = new ArrayList<>();

    /**
     * Constructor initializing the Roulette engine with its tier configuration
     * and its dedicated external paytable.
     *
     * @param tier     the slot tier defining betting limits.
     * @param paytable the external paytable containing the game rules and multipliers.
     */
    public Roulette(SlotTier tier, RoulettePaytable paytable) {
        super(
                tier.name() + " Roulette",
                tier.getMinBet(),
                tier.getMaxBet()
        );
        this.tier = tier;
        this.paytable = paytable;
    }

    // ====================================================================================
    // 2. BETTING MANAGEMENT
    // ====================================================================================

    /**
     * Adds a straight-up single number bet to the active round.
     * Uses the specialized constructor of RouletteBetOption (accepting only the chosen number).
     *
     * @param chips        the amount of chips allocated to this bet.
     * @param chosenNumber the specific number targeted (0-36).
     */
    public void addBet(int chips, int chosenNumber) {
        this.activeBets.add(new Bet<>(new RouletteBetOption(chosenNumber), chips));
    }

    /**
     * Overloaded helper to place basic group bets (Colors, High/Low, Even/Odd, etc).
     * Uses the overloaded constructor of RouletteBetOption (accepting only the BetType).
     *
     * @param betType the category of the group bet.
     * @param chips   the amount of chips allocated to this bet.
     */
    public void addBet(RouletteBetOption.BetType betType, int chips) {
        this.activeBets.add(new Bet<>(new RouletteBetOption(betType), chips));
    }

    /**
     * Clears all currently placed bets from the table.
     */
    public void clearBets() {
        this.activeBets.clear();
    }

    // ====================================================================================
    // 3. CORE GAME LOOP (THE SPIN)
    // ====================================================================================

    /**
     * Executes the wheel spin, processes all active bets through the Paytable,
     * and outputs the final combined result to the parent class.
     *
     * @param player         the player executing the game.
     * @param totalBetAmount the total amount of chips splayed across all active bets.
     * @return the combined result of the round including the total payout and description.
     */
    @Override
    protected PlayableGame.GameResult runGameLogic(Player player, int totalBetAmount) {
        // Check to ensure that bets are placed
        if (activeBets.isEmpty()) {
            return new PlayableGame.GameResult(0, "Error: No bets were placed on the table!");
        }

        // Spin the wheel
        RouletteNumber winningNumber = this.spin();

        // Prepare the detailed summary report of the round
        StringBuilder summary = new StringBuilder();
        summary.append("The ball landed on: [")
                .append(winningNumber.getValue())
                .append(" ")
                .append(winningNumber.getColor())
                .append("]\n");

        int totalPayout = 0;

        // Process every individual bet on the table
        for (Bet<RouletteBetOption> bet : activeBets)
        {
            RouletteBetOption betType = bet.getGameType();

            // Payout and win evaluation is entirely delegated to the Paytable
            boolean isWin = paytable.evaluateBet(bet, winningNumber);

            String betDetails = (betType.type() == RouletteBetOption.BetType.SINGLE_NUMBER)
                    ? "Single Number #" + betType.chosenNumber()
                    : betType.type().getDescription();

            if (isWin) {
                // Calculate the specific winning amount of this bet for logging/printing
                int winAmount = bet.chipsPlaced() * paytable.getMultiplier(bet);

                // Update the cumulative payout using the dedicated helper method
                totalPayout = addPayoutToTotal(bet, totalPayout);

                summary.append("   -> WIN: ").append(bet.chipsPlaced()).append(" chips on [")
                        .append(betDetails).append("] paid ").append(winAmount).append(" chips!\n");
            } else {
                summary.append("   -> LOSS: ").append(bet.chipsPlaced()).append(" chips on [")
                        .append(betDetails).append("]\n");
            }
        }

        clearBets();

        // Return the final payout in chips and the accumulated summary text
        return new PlayableGame.GameResult(totalPayout, summary.toString().trim());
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
     * Generates a random spin result on the European wheel.
     * Selects one of the pre-existing 37 enum constants.
     *
     * @return the winning {@link RouletteNumber}.
     */
    public RouletteNumber spin() {
        RouletteNumber[] numbers = RouletteNumber.values();
        int randomIndex = random.nextInt(numbers.length);
        return numbers[randomIndex];
    }
}