package it.unicam.cs.mpgc.rpg129547.casinoservices;

import it.unicam.cs.mpgc.rpg129547.models.Player;
import it.unicam.cs.mpgc.rpg129547.services.LuckManager;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

/**
 * 3-Reeled Slot Machine with weighted probabilities and progressive reels boost.
 * Implements CasinoGame with an injected Paytable.
 */
public class SlotMachine extends CasinoGame
{
    public enum Symbols {
        CHERRY("🍒"),
        LEMON("🍋"),
        ORANGE("🍊"),
        GRAPE("🍇"),
        BELL("🔔"),
        BAR("➖"),
        SEVEN("7️");

        private final String symbol;

        Symbols(String symbol) {
            this.symbol = symbol;
        }

        public String getSymbol() {
            return symbol;
        }
    }

    // ====================================================================================
    // 1. GAME CONFIGURATION
    // ====================================================================================

    // Costante che definisce il range totale della scala di probabilità (100%)
    private static final int TOTAL_PROBABILITY_RANGE = 100;

    private static final Map<Symbols, Integer> BASE_PROBABILITY = new EnumMap<>(Symbols.class);
    static {
        BASE_PROBABILITY.put(Symbols.CHERRY, 22);
        BASE_PROBABILITY.put(Symbols.LEMON,  21);
        BASE_PROBABILITY.put(Symbols.ORANGE, 17);
        BASE_PROBABILITY.put(Symbols.GRAPE,  15);
        BASE_PROBABILITY.put(Symbols.BELL,   11);
        BASE_PROBABILITY.put(Symbols.BAR,    9);
        BASE_PROBABILITY.put(Symbols.SEVEN,  5);
    }

    /**
     * They represent the percentage boost a symbol gets when it appears
     * on the precedent reel.
     * These numbers are calibrated for a 60/40 balance.
     */
    private static final int REEL_2_BOOST = 46; // +46% chance to match Reel 1
    private static final int REEL_3_BOOST = 46; // +46% chance to match Reel 1 & Reel 2

    private final Random random = new Random();

    private final SlotTier tier;
    private final Paytable<SpinResult> paytable;

    /**
     * Represents the outcome of a single slot machine spin.
     * This record acts as a read-only data container that captures a
     * snapshot of the game state after a spin is completed.
     * @param reelSnapshot  the final symbols displayed on the reels.
     * @param isWin         true if the spin resulted in a win, false otherwise.
     * @param winningSymbol the symbol that triggered the win, or null if lost.
     */
    public record SpinResult(Symbols[] reelSnapshot, boolean isWin, Symbols winningSymbol){}

    /**
     * Constructor initializing the Slot Machine with its dynamic tier configuration
     * and its dedicated external paytable.
     */
    public SlotMachine(SlotTier tier, Paytable<SpinResult> paytable) {
        super(
                tier.name() + " Slot Machine",
                tier.getMinBet());
        this.tier = tier;
        this.paytable = paytable;
    }

    /**
     * Executes the reel spin, matches outcomes with the Paytable,
     * and returns the final payout and description to the parent class.
     */
    @Override
    protected PlayableGame.GameResult runGameLogic(Player player, int betAmount, LuckManager.LuckOutcome luck) {
        SpinResult spinResult = this.spin(luck);

        // Let the Paytable evaluate the spin result to get the multiplier
        int multiplier = paytable.getMultiplier(spinResult);

        // Calculates the payout
        int payoutAmount = betAmount * multiplier;

        // Declare the description with a default "loss" message
        String description = "Reels: [" + spinResult.reelSnapshot()[0].getSymbol() + "]"
                + "[" + spinResult.reelSnapshot()[1].getSymbol() + "]"
                + "[" + spinResult.reelSnapshot()[2].getSymbol() + "] - Better luck next time!";

        // If the spinResult is a win, updates the description
        if (spinResult.isWin()) {
            Symbols winner = spinResult.winningSymbol();
            description = "Reels: [" + spinResult.reelSnapshot()[0].getSymbol() + "]"
                    + "[" + spinResult.reelSnapshot()[1].getSymbol() + "]"
                    + "[" + spinResult.reelSnapshot()[2].getSymbol() + "] - YOU WIN! " + winner.name() + " (" + multiplier + "x)";
        }

        return new PlayableGame.GameResult(payoutAmount, description);
    }

    @Override
    protected int getHungerCost() {
        return 1;
    }

    @Override
    protected int getThirstCost() {
        return 1;
    }

    // ====================================================================================
    // 2. HELPER FUNCTIONS (INTEGER SPIN ENGINE)
    // ====================================================================================

    /**
     * Selects a single symbol from a probability map using a weighted random distribution.
     * The Symbols weight are aligned on a scale form 1 to TOTAL_PROBABILITY_RANGE.
     * A random number is then generated and mapped to its corresponding symbol on the scale.
     *
     * @param probabilityMap a map containing the symbols and their respective integer weights
     * @return the randomly selected {@link Symbols}.
     */
    private Symbols getSymbolFromSpin(Map<Symbols, Integer> probabilityMap) {
        // Generates an integer between 1 and TOTAL_PROBABILITY_RANGE
        int randomValue = random.nextInt(TOTAL_PROBABILITY_RANGE) + 1;
        int weightSum = 0;

        for (Map.Entry<Symbols, Integer> entry : probabilityMap.entrySet()) {
            weightSum += entry.getValue();
            if (randomValue <= weightSum) {
                return entry.getKey();
            }
        }

        return Symbols.values()[0];
    }

    /**
     * Dynamically alters the base symbol probabilities depending on the player's luck.
     * Shift weight away from low-tier symbols and injects it directly into high-tier symbols.
     */
    private Map<Symbols, Integer> generateLuckAlteredBaseProbability(LuckManager.LuckOutcome luck) {
        Map<Symbols, Integer> alteredMap = new EnumMap<>(BASE_PROBABILITY);

        switch (luck) {
            case HIGH:
                alteredMap.put(Symbols.CHERRY, BASE_PROBABILITY.get(Symbols.CHERRY) - 8);
                alteredMap.put(Symbols.LEMON,  BASE_PROBABILITY.get(Symbols.LEMON) - 8);
                alteredMap.put(Symbols.BAR,    BASE_PROBABILITY.get(Symbols.BAR) + 6);
                alteredMap.put(Symbols.SEVEN,  BASE_PROBABILITY.get(Symbols.SEVEN) + 10);
                break;
            case MEDIUM:
                alteredMap.put(Symbols.CHERRY, BASE_PROBABILITY.get(Symbols.CHERRY) - 4);
                alteredMap.put(Symbols.LEMON,  BASE_PROBABILITY.get(Symbols.LEMON) - 4);
                alteredMap.put(Symbols.BAR,    BASE_PROBABILITY.get(Symbols.BAR) + 3);
                alteredMap.put(Symbols.SEVEN,  BASE_PROBABILITY.get(Symbols.SEVEN) + 5);
                break;
            case LOW:
                alteredMap.put(Symbols.CHERRY, BASE_PROBABILITY.get(Symbols.CHERRY) - 2);
                alteredMap.put(Symbols.LEMON,  BASE_PROBABILITY.get(Symbols.LEMON) - 2);
                alteredMap.put(Symbols.BAR,    BASE_PROBABILITY.get(Symbols.BAR) + 2);
                alteredMap.put(Symbols.SEVEN,  BASE_PROBABILITY.get(Symbols.SEVEN) + 2);
                break;
            case NONE:
            default:
                break;
        }

        return alteredMap;
    }

    /**
     * Dynamically scales the probability distribution of the slot machine's symbols by applying
     * a temporary boost to a target symbol and proportionally shrinking the rest.
     * @param sourceMap     the base probability map altered by luck.
     * @param boostedSymbol the {@link Symbols} receiving the probability boost.
     * @param boostValue    the integer value representing the percentage boost.
     * @return a complete probability map guaranteed to sum up to exactly TOTAL_PROBABILITY_RANGE.
     */
    private Map<Symbols, Integer> generateBoostedMap(Map<Symbols, Integer> sourceMap, Symbols boostedSymbol, int boostValue) {
        Map<Symbols, Integer> boostedMap = new EnumMap<>(Symbols.class);

        // Assigns the Boosted Weight to the Boosted Symbol
        int newBoostedWeight = Math.min(sourceMap.get(boostedSymbol) + boostValue, TOTAL_PROBABILITY_RANGE - 1);
        boostedMap.put(boostedSymbol, newBoostedWeight);

        // Distributes the remaining space proportionally among the non-boosted symbols
        int totalWeight = distributeRemainingProbability(boostedMap, sourceMap, boostedSymbol, newBoostedWeight);

        // Phase 3: Force-adjust any discrepancy to ensure the sum is EXACTLY TOTAL_PROBABILITY_RANGE
        adjustRoundingDiscrepancies(boostedMap, boostedSymbol, totalWeight);

        return boostedMap;
    }

    // ====================================================================================
    // 2.1. BOOSTED MAP HELPER METHODS
    // ====================================================================================

    /**
     * Scales and distributes the remaining probability space proportionally among non-boosted symbols.
     * @return the total weight sum of all symbols.
     */
    private int distributeRemainingProbability(Map<Symbols, Integer> map, Map<Symbols, Integer> sourceMap, Symbols boostedSymbol, int newBoostedWeight) {
        // The combined original weight of all non-boosted symbols
        int weightSumOfNonBoostedSymbols = TOTAL_PROBABILITY_RANGE - sourceMap.get(boostedSymbol);

        // The new total capacity available for all non-boosted symbols
        int remainingSpace = TOTAL_PROBABILITY_RANGE - newBoostedWeight;

        int totalWeight = newBoostedWeight;

        for (Map.Entry<Symbols, Integer> symbolProbability : sourceMap.entrySet()) {
            Symbols symbol = symbolProbability.getKey();

            // Skip the boosted symbol as its weight has already been set
            if (symbol == boostedSymbol) {
                continue;
            }

            int originalWeight = symbolProbability.getValue();

            // Determines the symbol's original ratio, then scales it to fit the remaining space
            float ratio = (float) originalWeight / weightSumOfNonBoostedSymbols;
            int newWeight = Math.round(ratio * remainingSpace);

            // Store the newly calculated weight and update the running total sum
            map.put(symbol, newWeight);
            totalWeight += newWeight;
        }

        return totalWeight;
    }

    /**
     * Fixes minor discrepancies caused by integer rounding.
     * The difference is absorbed by the first available non-boosted symbol.
     */
    private void adjustRoundingDiscrepancies(Map<Symbols, Integer> map, Symbols boostedSymbol, int totalWeight) {
        int difference = TOTAL_PROBABILITY_RANGE - totalWeight;
        if (difference != 0) {
            for (Symbols symbol : Symbols.values()) {
                if (symbol != boostedSymbol && map.containsKey(symbol)) {
                    int currentValue = map.get(symbol);
                    map.put(symbol, Math.max(0, currentValue + difference));
                    break;
                }
            }
        }
    }

    // ====================================================================================
    // 3. CORE GAME LOOP (THE SPIN)
    // ====================================================================================

    public SpinResult spin(LuckManager.LuckOutcome luck) {
        // Adjust dynamic probabilities and boosts based on luck
        Map<Symbols, Integer> activeBaseProbability = generateLuckAlteredBaseProbability(luck);
        int activeReel2Boost = REEL_2_BOOST;
        int activeReel3Boost = REEL_3_BOOST;

        switch (luck) {
            case HIGH:
                activeReel2Boost += 24;
                activeReel3Boost += 24;
                break;
            case MEDIUM:
                activeReel2Boost += 14;
                activeReel3Boost += 14;
                break;
            case LOW:
                activeReel2Boost += 6;
                activeReel3Boost += 6;
                break;
            case NONE:
            default:
                break;
        }

        // Spin Reel 1 (random selection from the base pool)
        Symbols reel1 = getSymbolFromSpin(activeBaseProbability);

        // Spin Reel 2 (apply boost to the same symbol that appeared on Reel 1 spin)
        Map<Symbols, Integer> reel2Map = generateBoostedMap(activeBaseProbability, reel1, activeReel2Boost);
        Symbols reel2 = getSymbolFromSpin(reel2Map);

        // Spin Reel 3
        Symbols reel3;
        if (reel1 == reel2) {
            // If Reel 1 and Reel 2 match, applies a boost to the same symbol in Reel 3.
            Map<Symbols, Integer> reel3Map = generateBoostedMap(activeBaseProbability, reel1, activeReel3Boost);
            reel3 = getSymbolFromSpin(reel3Map);
        } else {
            // If they don't match, Reel 3 spins normally without any boost
            reel3 = getSymbolFromSpin(activeBaseProbability);
        }

        // Check if the player won (all three reels must display the same symbol)
        boolean isWin = (reel1 == reel2 && reel2 == reel3);

        return new SpinResult(
                new Symbols[]{reel1, reel2, reel3},
                isWin,
                isWin ? reel1 : null
        );
    }
}