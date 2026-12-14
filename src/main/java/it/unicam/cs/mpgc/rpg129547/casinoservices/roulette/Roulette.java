package it.unicam.cs.mpgc.rpg129547.casinoservices.roulette;

import it.unicam.cs.mpgc.rpg129547.casinoservices.core.*;
import it.unicam.cs.mpgc.rpg129547.models.Player;
import it.unicam.cs.mpgc.rpg129547.services.player.LuckManager;

/**
 * European Roulette (0-36) supporting multiple simultaneous bets.
 * Coordinates bets and payouts, delegating the spin and the luck to RouletteLuck.
 */
public class Roulette extends MultiBetCasinoGame<RouletteBetOption> {

    // ====================================================================================
    // 1. GAME CONFIGURATION & STATE
    // ====================================================================================

    private final RoulettePayTable payTable;
    private final RouletteLuck croupier;

    /**
     * Constructor initializing the Roulette with its tier configuration,
     * its dedicated external payTable, and the centralized luck engine.
     *
     * @param initialTier the tier in which the game opens on.
     * @param payTable    the external payTable containing the game rules and multipliers.
     * @param luckEngine  the centralized engine managing casino luck configurations.
     */
    public Roulette(Tier initialTier, RoulettePayTable payTable, CasinoLuckEngine luckEngine) {
        super(initialTier.getTierName() + " Roulette", initialTier);

        this.payTable = payTable;
        this.croupier = new RouletteLuck(luckEngine, payTable);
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
     * Asks the croupier to spin the wheel.
     *
     * @param luck the player's luck outcome.
     * @return the winning RouletteNumber.
     */
    public RouletteNumber spin(LuckManager.LuckOutcome luck) {
        return croupier.spin(luck, getActiveBets());
    }
}