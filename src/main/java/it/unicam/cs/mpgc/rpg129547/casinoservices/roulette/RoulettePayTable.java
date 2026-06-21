package it.unicam.cs.mpgc.rpg129547.casinoservices.roulette;

import it.unicam.cs.mpgc.rpg129547.casinoservices.core.Bet;
import it.unicam.cs.mpgc.rpg129547.casinoservices.casinointefaces.Paytable;

import java.util.EnumMap;
import java.util.Map;

/**
 * Handles the payout rules and multipliers for the Roulette game.
 * Implements the Paytable interface tailored for generic roulette Bets using RouletteBetOption.
 */
public class RoulettePayTable implements Paytable<Bet<RouletteBetOption>>
{

    /**
     * The single static instance of the paytable (Singleton Pattern).
     */
    private static final RoulettePayTable INSTANCE = new RoulettePayTable();

    /**
     * Map that stores the association between roulette bet types and their winning multipliers.
     * Uses the nested enum inside RouletteBetOption.
     */
    private static final Map<RouletteBetOption.BetType, Integer> PAYTABLE = new EnumMap<>(RouletteBetOption.BetType.class);

    static {
        // Inside Bets (36x Multiplier)
        PAYTABLE.put(RouletteBetOption.BetType.SINGLE_NUMBER, 36);

        // Outside Bets (2x Multipliers)
        PAYTABLE.put(RouletteBetOption.BetType.RED, 2);
        PAYTABLE.put(RouletteBetOption.BetType.BLACK, 2);
        PAYTABLE.put(RouletteBetOption.BetType.EVEN, 2);
        PAYTABLE.put(RouletteBetOption.BetType.ODD, 2);
        PAYTABLE.put(RouletteBetOption.BetType.LOW, 2);  // Numbers 1-18
        PAYTABLE.put(RouletteBetOption.BetType.HIGH, 2); // Numbers 19-36

        // Dozens & Columns (3x Multipliers)
        PAYTABLE.put(RouletteBetOption.BetType.DOZEN_1ST, 3); // 1-12
        PAYTABLE.put(RouletteBetOption.BetType.DOZEN_2ND, 3); // 13-24
        PAYTABLE.put(RouletteBetOption.BetType.DOZEN_3RD, 3); // 25-36
        PAYTABLE.put(RouletteBetOption.BetType.COLUMN_1ST, 3); // 1, 4, 7, 10, ...
        PAYTABLE.put(RouletteBetOption.BetType.COLUMN_2ND, 3); // 2, 5, 8, 11, ...
        PAYTABLE.put(RouletteBetOption.BetType.COLUMN_3RD, 3); // 3, 6, 9, 12, ...
    }

    /**
     * Private constructor to prevent external instantiation.
     */
    private RoulettePayTable() {
    }

    /**
     * Provides global access to the single instance of this class.
     *
     * @return the RoulettePayTable instance.
     */
    public static RoulettePayTable getInstance() {
        return INSTANCE;
    }

    /**
     * Calculates the multiplier based on the generic bet placed.
     *
     * @param bet the player's generic bet.
     * @return the winning multiplier.
     */
    @Override
    public int getMultiplier(Bet<RouletteBetOption> bet) {
        // Extract the bet type from our unified RouletteBetOption
        RouletteBetOption.BetType betType = bet.getGameType().type();
        return PAYTABLE.getOrDefault(betType, 0);
    }

    /**
     * Evaluates if a specific generic bet is a win based on the physical spin result.
     *
     * @param bet           the player's generic roulette bet.
     * @param winningNumber the winning RouletteNumber enum constant.
     * @return true if the bet won, false otherwise.
     */
    public boolean evaluateBet(Bet<RouletteBetOption> bet, RouletteNumber winningNumber) {
        if (bet == null || winningNumber == null || bet.getGameType() == null) {
            return false;
        }

        // Extract the bet option selected by the player.
        RouletteBetOption betOption = bet.getGameType();

        // Extract the category of the bet.
        RouletteBetOption.BetType betType = betOption.type();

        // Green 0 case: loses for all group/color bets.
        // Only wins if a straight-up single number bet was placed directly on 0.
        if (winningNumber.isGreen()) {
            return betType == RouletteBetOption.BetType.SINGLE_NUMBER
                    && betOption.chosenNumber() != null
                    && betOption.chosenNumber() == 0;
        }

        // Standard evaluation logic using the properties of the RouletteNumber enum
        return switch (betType) {
            case SINGLE_NUMBER -> betOption.chosenNumber() != null && winningNumber.getValue() == betOption.chosenNumber();
            case RED           -> winningNumber.isRed();
            case BLACK         -> winningNumber.isBlack();
            case EVEN          -> winningNumber.getValue() % 2 == 0;
            case ODD           -> winningNumber.getValue() % 2 != 0;
            case LOW           -> winningNumber.getValue() >= 1 && winningNumber.getValue() <= 18;
            case HIGH          -> winningNumber.getValue() >= 19 && winningNumber.getValue() <= 36;
            case DOZEN_1ST     -> winningNumber.getValue() >= 1 && winningNumber.getValue() <= 12;
            case DOZEN_2ND     -> winningNumber.getValue() >= 13 && winningNumber.getValue() <= 24;
            case DOZEN_3RD     -> winningNumber.getValue() >= 25 && winningNumber.getValue() <= 36;
            case COLUMN_1ST    -> winningNumber.getValue() % 3 == 1;
            case COLUMN_2ND    -> winningNumber.getValue() % 3 == 2;
            case COLUMN_3RD    -> winningNumber.getValue() % 3 == 0;
        };
    }
}